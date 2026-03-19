package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.CalculationResultDTO;
import citic.famc.evaluation.dto.ComparisonResultDTO;
import citic.famc.evaluation.dto.DataEntryDTO;
import citic.famc.evaluation.dto.SystemDTO;
import citic.famc.evaluation.entity.CalculationResult;
import citic.famc.evaluation.entity.Indicator;
import citic.famc.evaluation.entity.IndicatorData;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.CalculationResultRepository;
import citic.famc.evaluation.repository.IndicatorDataRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
import citic.famc.evaluation.repository.SystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportExportService {

    private final DataService dataService;
    private final SystemRepository systemRepository;
    private final IndicatorRepository indicatorRepository;
    private final IndicatorDataRepository indicatorDataRepository;
    private final CalculationResultRepository calculationResultRepository;

    private static final int BATCH_SIZE = 1000;
    private static final String[] TEMPLATE_HEADERS = {
            "系统名称", "指标名称", "周期(YYYY-MM)", "实际值", "备注", "数据来源"
    };
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void importFromExcel(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件不能为空");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "仅支持Excel文件格式");
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if (!rowIterator.hasNext()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "Excel文件为空");
            }

            Row headerRow = rowIterator.next();
            validateHeaders(headerRow);

            List<DataEntryDTO> batch = new ArrayList<>();
            int rowNumber = 1;
            int successCount = 0;
            int errorCount = 0;
            List<String> errors = new ArrayList<>();

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                rowNumber++;

                try {
                    DataEntryDTO dto = parseRow(row);
                    if (dto != null) {
                        batch.add(dto);
                        successCount++;

                        if (batch.size() >= BATCH_SIZE) {
                            dataService.batchCreateData(batch);
                            batch.clear();
                        }
                    }
                } catch (Exception e) {
                    errorCount++;
                    errors.add("第" + rowNumber + "行: " + e.getMessage());
                    log.error("解析Excel第{}行出错: {}", rowNumber, e.getMessage());
                }
            }

            if (!batch.isEmpty()) {
                dataService.batchCreateData(batch);
            }

            log.info("Excel导入完成: 成功{}条, 失败{}条", successCount, errorCount);

            if (!errors.isEmpty()) {
                String errorMessage = String.join("; ", errors.subList(0, Math.min(10, errors.size())));
                if (errors.size() > 10) {
                    errorMessage += "... 共" + errors.size() + "条错误";
                }
                throw new BusinessException(ErrorCode.IMPORT_PARTIAL_FAILURE, 
                        "导入完成，部分数据失败: " + errorMessage);
            }

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException(ErrorCode.FILE_READ_ERROR, "读取Excel文件失败: " + e.getMessage());
        }
    }

    public byte[] generateTemplate() throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             org.apache.xmlbeans.XmlOptions xmlOptions = new org.apache.xmlbeans.XmlOptions()) {

            Sheet sheet = workbook.createSheet("数据模板");
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(TEMPLATE_HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            sheet.setColumnWidth(4, 8000);
            sheet.setColumnWidth(5, 5000);

            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("示例: 核心交易系统");
            exampleRow.createCell(1).setCellValue("示例: 系统可用率");
            exampleRow.createCell(2).setCellValue("示例: 2024-01");
            exampleRow.createCell(3).setCellValue("示例: 99.95");
            exampleRow.createCell(4).setCellValue("示例: 月度统计数据");
            exampleRow.createCell(5).setCellValue("示例: 监控系统");

            CellStyle exampleStyle = workbook.createCellStyle();
            exampleStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            exampleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                exampleRow.getCell(i).setCellStyle(exampleStyle);
            }

            Row noteRow = sheet.createRow(3);
            noteRow.createCell(0).setCellValue("填写说明:");
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(3, 3, 0, 5));
            
            String[] notes = {
                    "1. 系统名称和指标名称必须与系统中已配置的名称完全一致",
                    "2. 周期格式必须为YYYY-MM（如2024-01）",
                    "3. 实际值为数字，支持小数",
                    "4. 备注和数据来源为可选字段",
                    "5. 请勿修改表头名称"
            };
            
            for (int i = 0; i < notes.length; i++) {
                Row row = sheet.createRow(4 + i);
                row.createCell(0).setCellValue(notes[i]);
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(4 + i, 4 + i, 0, 5));
            }

            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }

    private void validateHeaders(Row headerRow) {
        for (int i = 0; i < TEMPLATE_HEADERS.length && i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            String headerValue = getCellValue(cell);
            if (!TEMPLATE_HEADERS[i].equals(headerValue)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, 
                        "表头格式不匹配，第" + (i + 1) + "列应为:" + TEMPLATE_HEADERS[i]);
            }
        }
    }

    private DataEntryDTO parseRow(Row row) {
        if (row == null) {
            return null;
        }

        String systemName = getCellValue(row.getCell(0));
        String indicatorName = getCellValue(row.getCell(1));
        String period = getCellValue(row.getCell(2));
        String actualValueStr = getCellValue(row.getCell(3));
        String remarks = getCellValue(row.getCell(4));
        String dataSource = getCellValue(row.getCell(5));

        if (isEmpty(systemName) || isEmpty(indicatorName) || isEmpty(period) || isEmpty(actualValueStr)) {
            return null;
        }

        System system = systemRepository.findBySystemName(systemName)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, 
                        "系统不存在: " + systemName));

        Indicator indicator = indicatorRepository.findByIndicatorName(indicatorName)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, 
                        "指标不存在: " + indicatorName));

        BigDecimal actualValue;
        try {
            actualValue = new BigDecimal(actualValueStr);
            if (actualValue.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "实际值必须大于等于0");
            }
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "实际值格式错误: " + actualValueStr);
        }

        if (!period.matches("^\\d{4}-\\d{2}$")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "周期格式错误，应为YYYY-MM: " + period);
        }

        DataEntryDTO dto = new DataEntryDTO();
        dto.setSystemId(system.getId());
        dto.setIndicatorId(indicator.getId());
        dto.setPeriod(period);
        dto.setActualValue(actualValue);
        dto.setRemarks(remarks);
        dto.setDataSource(dataSource);
        dto.setAuditStatus("SUBMITTED");

        return dto;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public byte[] exportSystemData(List<Long> systemIds) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("系统数据");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"系统ID", "系统名称", "系统编码", "描述", "负责人", "创建时间", "更新时间"};
            createHeaderRow(sheet, headers, headerStyle);
            
            List<System> systems = systemIds == null || systemIds.isEmpty() ? 
                    systemRepository.findAll() : systemRepository.findAllById(systemIds);
            
            int rowNum = 1;
            for (System system : systems) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(system.getId());
                row.createCell(1).setCellValue(system.getName());
                row.createCell(2).setCellValue(system.getCode());
                row.createCell(3).setCellValue(system.getDescription() != null ? system.getDescription() : "");
                row.createCell(4).setCellValue(system.getOwner() != null ? system.getOwner() : "");
                row.createCell(5).setCellValue(system.getCreateTime() != null ? 
                        system.getCreateTime().format(DATE_FORMATTER) : "");
                row.createCell(6).setCellValue(system.getUpdateTime() != null ? 
                        system.getUpdateTime().format(DATE_FORMATTER) : "");
            }
            
            autoSizeColumns(sheet, headers.length);
            
            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportIndicatorData(List<Long> indicatorIds) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("指标数据");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"指标ID", "指标名称", "所属维度", "权重", "计算公式", "目标值", "单位", "创建时间"};
            createHeaderRow(sheet, headers, headerStyle);
            
            List<Indicator> indicators = indicatorIds == null || indicatorIds.isEmpty() ?
                    indicatorRepository.findAll() : indicatorRepository.findAllById(indicatorIds);
            
            int rowNum = 1;
            for (Indicator indicator : indicators) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(indicator.getId());
                row.createCell(1).setCellValue(indicator.getName());
                row.createCell(2).setCellValue(indicator.getDimension() != null ? indicator.getDimension() : "");
                row.createCell(3).setCellValue(indicator.getWeight() != null ? indicator.getWeight().doubleValue() : 0);
                row.createCell(4).setCellValue(indicator.getCalculationFormula() != null ? indicator.getCalculationFormula() : "");
                row.createCell(5).setCellValue(indicator.getTargetValue() != null ? indicator.getTargetValue().doubleValue() : 0);
                row.createCell(6).setCellValue(indicator.getUnit() != null ? indicator.getUnit() : "");
                row.createCell(7).setCellValue(indicator.getCreateTime() != null ?
                        indicator.getCreateTime().format(DATE_FORMATTER) : "");
            }
            
            autoSizeColumns(sheet, headers.length);
            
            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportCalculationResults(List<Long> systemIds, String period) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("计算结果");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"结果ID", "系统名称", "指标名称", "周期", "维度得分", "综合得分", "计算时间"};
            createHeaderRow(sheet, headers, headerStyle);
            
            Specification<CalculationResult> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                
                if (systemIds != null && !systemIds.isEmpty()) {
                    predicates.add(root.get("systemId").in(systemIds));
                }
                
                if (period != null && !period.isEmpty()) {
                    predicates.add(cb.equal(root.get("period"), period));
                }
                
                return cb.and(predicates.toArray(new Predicate[0]));
            };
            
            List<CalculationResult> results = calculationResultRepository.findAll(spec);
            Map<Long, String> systemNameCache = new HashMap<>();
            Map<Long, String> indicatorNameCache = new HashMap<>();
            
            int rowNum = 1;
            for (CalculationResult result : results) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(result.getId());
                
                String systemName = systemNameCache.computeIfAbsent(result.getSystemId(),
                        id -> systemRepository.findById(id).map(System::getName).orElse("未知系统"));
                row.createCell(1).setCellValue(systemName);
                
                String indicatorName = indicatorNameCache.computeIfAbsent(result.getIndicatorId(),
                        id -> indicatorRepository.findById(id).map(Indicator::getName).orElse("未知指标"));
                row.createCell(2).setCellValue(indicatorName);
                
                row.createCell(3).setCellValue(result.getPeriod() != null ? result.getPeriod() : "");
                row.createCell(4).setCellValue(result.getDimensionScore() != null ? result.getDimensionScore().doubleValue() : 0);
                row.createCell(5).setCellValue(result.getSystemScore() != null ? result.getSystemScore().doubleValue() : 0);
                row.createCell(6).setCellValue(result.getCreateTime() != null ?
                        result.getCreateTime().format(DATE_FORMATTER) : "");
            }
            
            autoSizeColumns(sheet, headers.length);
            
            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    public byte[] exportComparisonResult(ComparisonResultDTO comparisonResult) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("对比分析结果");
            
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            
            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("系统评价对比分析报告");
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));
            titleRow.getCell(0).setCellStyle(titleStyle);
            
            Row periodRow = sheet.createRow(1);
            periodRow.createCell(0).setCellValue("对比周期: " + (comparisonResult.getPeriod() != null ? comparisonResult.getPeriod() : "全部"));
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 5));
            
            Row emptyRow = sheet.createRow(2);
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"排名", "系统名称", "综合得分", "优势维度", "待改进维度"};
            createHeaderRow(sheet, 3, headers, headerStyle);
            
            List<ComparisonResultDTO.SystemComparison> rankings = comparisonResult.getRanking();
            int rowNum = 4;
            for (int i = 0; i < rankings.size(); i++) {
                ComparisonResultDTO.SystemComparison system = rankings.get(i);
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(system.getSystemName());
                row.createCell(2).setCellValue(system.getTotalScore());
                
                String strengths = system.getStrengths() != null ?
                        String.join(", ", system.getStrengths()) : "";
                row.createCell(3).setCellValue(strengths);
                
                String weaknesses = system.getWeaknesses() != null ?
                        String.join(", ", system.getWeaknesses()) : "";
                row.createCell(4).setCellValue(weaknesses);
            }
            
            Row avgRow = sheet.createRow(rowNum++);
            avgRow.createCell(0).setCellValue("平均值");
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowNum - 1, rowNum - 1, 0, 1));
            avgRow.createCell(2).setCellValue(comparisonResult.getAverageScore());
            
            autoSizeColumns(sheet, headers.length);
            
            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        return headerStyle;
    }
    
    private void createHeaderRow(Sheet sheet, String[] headers, CellStyle headerStyle) {
        createHeaderRow(sheet, 0, headers, headerStyle);
    }
    
    private void createHeaderRow(Sheet sheet, int rowNum, String[] headers, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(rowNum);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }
    
    private void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            int currentWidth = sheet.getColumnWidth(i);
            if (currentWidth < 4000) {
                sheet.setColumnWidth(i, 4000);
            }
        }
    }
}