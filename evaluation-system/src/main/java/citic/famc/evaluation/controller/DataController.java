package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.AutoCollectDTO;
import citic.famc.evaluation.dto.DataEntryDTO;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.service.CalculationService;
import citic.famc.evaluation.service.DataService;
import citic.famc.evaluation.service.ImportExportService;
import citic.famc.evaluation.service.SystemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
public class DataController {

    private final DataService dataService;
    private final ImportExportService importExportService;
    private final SystemService systemService;
    private final CalculationService calculationService;

    @GetMapping("/{id}")
    public ResponseResult<DataEntryDTO> getData(@PathVariable Long id) {
        try {
            DataEntryDTO data = dataService.getData(id);
            return ResponseResult.success(data);
        } catch (BusinessException e) {
            log.error("获取数据失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("获取数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "获取数据失败");
        }
    }

    @GetMapping("/list")
    public ResponseResult<Page<DataEntryDTO>> listData(
            @RequestParam(required = false) Long systemId,
            @RequestParam(required = false) Long indicatorId,
            @RequestParam(required = false) String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<DataEntryDTO> dataPage = dataService.listData(systemId, indicatorId, period, pageable);
            return ResponseResult.success(dataPage);
        } catch (Exception e) {
            log.error("查询数据列表异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "查询数据列表失败");
        }
    }

    @PostMapping("/create")
    public ResponseResult<DataEntryDTO> createData(@Valid @RequestBody DataEntryDTO dto) {
        try {
            DataEntryDTO data = dataService.createData(dto);
            return ResponseResult.success(data);
        } catch (BusinessException e) {
            log.error("创建数据失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("创建数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "创建数据失败");
        }
    }

    @PutMapping("/update/{id}")
    public ResponseResult<DataEntryDTO> updateData(@PathVariable Long id, @Valid @RequestBody DataEntryDTO dto) {
        try {
            DataEntryDTO data = dataService.updateData(id, dto);
            return ResponseResult.success(data);
        } catch (BusinessException e) {
            log.error("更新数据失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("更新数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "更新数据失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseResult<Void> deleteData(@PathVariable Long id) {
        try {
            dataService.deleteData(id);
            return ResponseResult.success(null);
        } catch (BusinessException e) {
            log.error("删除数据失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("删除数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "删除数据失败");
        }
    }

    @PostMapping("/batch")
    public ResponseResult<List<DataEntryDTO>> batchCreateData(@Valid @RequestBody List<DataEntryDTO> dtos) {
        try {
            List<DataEntryDTO> dataList = dataService.batchCreateData(dtos);
            return ResponseResult.success(dataList);
        } catch (BusinessException e) {
            log.error("批量创建数据失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("批量创建数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "批量创建数据失败");
        }
    }

    @PostMapping("/import")
    public ResponseResult<String> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            importExportService.importFromExcel(file);
            return ResponseResult.success("导入成功");
        } catch (BusinessException e) {
            log.error("Excel导入失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (IOException e) {
            log.error("Excel文件读取失败", e);
            return ResponseResult.error(ErrorCode.FILE_READ_ERROR.getCode(), "文件读取失败");
        } catch (Exception e) {
            log.error("Excel导入异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "导入失败");
        }
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            byte[] template = importExportService.generateTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "数据导入模板.xlsx");
            headers.setContentLength(template.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(template);
        } catch (IOException e) {
            log.error("生成模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/export/systems")
    public ResponseEntity<byte[]> exportSystems(@RequestParam(required = false) List<Long> ids) {
        try {
            byte[] data = importExportService.exportSystemData(ids);
            String filename = String.format("systems_%s.xlsx", 
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(data.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(data);
        } catch (IOException e) {
            log.error("导出系统数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/export/indicators")
    public ResponseEntity<byte[]> exportIndicators(@RequestParam(required = false) List<Long> ids) {
        try {
            byte[] data = importExportService.exportIndicatorData(ids);
            String filename = String.format("indicators_%s.xlsx", 
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(data.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(data);
        } catch (IOException e) {
            log.error("导出指标数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/export/calculation-results")
    public ResponseEntity<byte[]> exportCalculationResults(
            @RequestParam(required = false) List<Long> systemIds,
            @RequestParam(required = false) String period) {
        try {
            byte[] data = importExportService.exportCalculationResults(systemIds, period);
            String filename = String.format("calculation_results_%s.xlsx", 
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(data.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(data);
        } catch (IOException e) {
            log.error("导出计算结果失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/auto-collect")
    public ResponseResult<DataEntryDTO> autoCollectData(@Valid @RequestBody AutoCollectDTO dto) {
        try {
            // 验证系统是否存在且允许自动化采集
            System system = systemService.getSystemById(dto.getSystemId());
            if (system.getAllowAutoCollect() == null || !system.getAllowAutoCollect()) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "该系统不允许自动化采集");
            }
            
            // 验证指标是否支持自动化采集
            citic.famc.evaluation.entity.Indicator indicator = 
                indicatorService.getIndicator(dto.getIndicatorId());
            if (indicator.getExtractMethod() == null || 
                indicator.getExtractMethod() != citic.famc.evaluation.entity.Indicator.ExtractMethod.AUTO) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "该指标不支持自动化采集");
            }
            
            // 转换DTO并保存数据
            DataEntryDTO dataEntryDTO = new DataEntryDTO();
            dataEntryDTO.setSystemId(dto.getSystemId());
            dataEntryDTO.setIndicatorId(dto.getIndicatorId());
            dataEntryDTO.setActualValue(dto.getActualValue());
            dataEntryDTO.setPeriod(dto.getPeriod());
            dataEntryDTO.setDataSource(dto.getDataSource() != null ? dto.getDataSource() : "自动化采集");
            dataEntryDTO.setRemarks(dto.getRemarks());
            dataEntryDTO.setAuditStatus("APPROVED"); // 自动采集数据直接通过审核
            
            DataEntryDTO result = dataService.createData(dataEntryDTO);
            
            // 触发计算
            calculationService.calculateSystemScore(dto.getSystemId(), dto.getPeriod());
            
            log.info("自动化采集成功: systemId={}, indicatorId={}, period={}", 
                    dto.getSystemId(), dto.getIndicatorId(), dto.getPeriod());
            
            return ResponseResult.success(result);
        } catch (BusinessException e) {
            log.error("自动化采集失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("自动化采集异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "自动化采集失败");
        }
    }
}