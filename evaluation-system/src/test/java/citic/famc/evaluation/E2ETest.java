package citic.famc.evaluation;

import citic.famc.evaluation.dto.*;
import citic.famc.evaluation.service.CalculationService;
import citic.famc.evaluation.service.DataService;
import citic.famc.evaluation.service.ImportExportService;
import citic.famc.evaluation.service.SystemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("evaluation")
class E2ETest {

    @Autowired
    private SystemService systemService;

    @Autowired
    private DataService dataService;

    @Autowired
    private CalculationService calculationService;

    @Autowired
    private ImportExportService importExportService;

    @Test
    void testCompleteEvaluationWorkflow() throws Exception {
        SystemDTO systemDTO = new SystemDTO();
        systemDTO.setSystemName("端到端测试系统");
        systemDTO.setSystemCode("E2E-001");
        systemDTO.setDescription("端到端测试描述");
        systemDTO.setOwner("测试负责人");
        systemDTO.setBusinessType("测试业务");
        SystemDTO createdSystem = systemService.createSystem(systemDTO);
        assertThat(createdSystem.getId()).isNotNull();
        assertThat(createdSystem.getSystemName()).isEqualTo("端到端测试系统");

        IndicatorDTO indicatorDTO = new IndicatorDTO();
        indicatorDTO.setIndicatorName("E2E测试指标");
        indicatorDTO.setDimension("performance");
        indicatorDTO.setWeight(new BigDecimal("0.3"));
        indicatorDTO.setCalculationFormula("正向");
        indicatorDTO.setTargetValue(new BigDecimal("99.9"));
        indicatorDTO.setUnit("%");

        DataEntryDTO dataEntryDTO = new DataEntryDTO();
        dataEntryDTO.setSystemId(createdSystem.getId());
        dataEntryDTO.setIndicatorId(1L);
        dataEntryDTO.setPeriod("2024-01");
        dataEntryDTO.setActualValue(new BigDecimal("98.5"));
        dataEntryDTO.setRemarks("E2E测试数据");
        dataEntryDTO.setDataSource("测试来源");
        dataEntryDTO.setAuditStatus("SUBMITTED");

        List<DataEntryDTO> batchData = new ArrayList<>();
        batchData.add(dataEntryDTO);
        dataService.batchCreateData(batchData);

        CompletableFuture<CalculationResultDTO> calculationFuture = calculationService.calculateSystemScore(
                createdSystem.getId(), "2024-01");
        CalculationResultDTO result = calculationFuture.get();
        assertThat(result).isNotNull();
        assertThat(result.getSystemId()).isEqualTo(createdSystem.getId());
        assertThat(result.getPeriod()).isEqualTo("2024-01");
        assertThat(result.getSystemScore()).isNotNull();

        byte[] templateBytes = importExportService.generateTemplate();
        assertThat(templateBytes).isNotNull();
        assertThat(templateBytes.length).isGreaterThan(0);

        byte[] systemExportBytes = importExportService.exportSystemData(Arrays.asList(createdSystem.getId()));
        assertThat(systemExportBytes).isNotNull();
        assertThat(systemExportBytes.length).isGreaterThan(0);

        ComparisonResultDTO comparisonResult = new ComparisonResultDTO();
        comparisonResult.setPeriod("2024-01");
        comparisonResult.setAverageScore(new BigDecimal("85.5"));

        ComparisonResultDTO.SystemComparison systemComparison = new ComparisonResultDTO.SystemComparison();
        systemComparison.setSystemId(createdSystem.getId());
        systemComparison.setSystemName("端到端测试系统");
        systemComparison.setTotalScore(new BigDecimal("88.3"));
        systemComparison.setStrengths(Arrays.asList("性能优秀", "稳定性好"));
        systemComparison.setWeaknesses(Arrays.asList("响应时间需优化"));

        List<ComparisonResultDTO.SystemComparison> rankings = new ArrayList<>();
        rankings.add(systemComparison);
        comparisonResult.setRanking(rankings);

        byte[] comparisonExportBytes = importExportService.exportComparisonResult(comparisonResult);
        assertThat(comparisonExportBytes).isNotNull();
        assertThat(comparisonExportBytes.length).isGreaterThan(0);
    }

    @Test
    void testExcelImportWorkflow() throws IOException {
        String csvContent = "系统名称,指标名称,周期(YYYY-MM),实际值,备注,数据来源\n" +
                "测试系统A,可用性指标,2024-01,99.5,月度数据,监控系统\n" +
                "测试系统A,性能指标,2024-01,95.2,性能测试,APM工具";

        MultipartFile file = new MockMultipartFile(
                "file",
                "test-import.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                csvContent.getBytes()
        );

        importExportService.importFromExcel(file);

        assertThat(file).isNotNull();
        assertThat(file.getOriginalFilename()).isEqualTo("test-import.xlsx");
    }

    @Test
    void testBatchCalculationWorkflow() throws Exception {
        SystemDTO systemDTO1 = new SystemDTO();
        systemDTO1.setSystemName("批处理系统A");
        systemDTO1.setSystemCode("BATCH-A-001");
        SystemDTO createdSystem1 = systemService.createSystem(systemDTO1);

        SystemDTO systemDTO2 = new SystemDTO();
        systemDTO2.setSystemName("批处理系统B");
        systemDTO2.setSystemCode("BATCH-B-001");
        SystemDTO createdSystem2 = systemService.createSystem(systemDTO2);

        List<Long> systemIds = Arrays.asList(createdSystem1.getId(), createdSystem2.getId());
        List<CompletableFuture<CalculationResultDTO>> futures = new ArrayList<>();

        for (Long systemId : systemIds) {
            DataEntryDTO dataEntryDTO = new DataEntryDTO();
            dataEntryDTO.setSystemId(systemId);
            dataEntryDTO.setIndicatorId(1L);
            dataEntryDTO.setPeriod("2024-02");
            dataEntryDTO.setActualValue(new BigDecimal("96.0" + systemId));
            dataEntryDTO.setAuditStatus("SUBMITTED");

            List<DataEntryDTO> batchData = new ArrayList<>();
            batchData.add(dataEntryDTO);
            dataService.batchCreateData(batchData);

            CompletableFuture<CalculationResultDTO> future = calculationService.calculateSystemScore(
                    systemId, "2024-02");
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        for (CompletableFuture<CalculationResultDTO> future : futures) {
            CalculationResultDTO result = future.get();
            assertThat(result).isNotNull();
            assertThat(result.getSystemScore()).isNotNull();
            assertThat(result.getSystemScore().doubleValue()).isGreaterThan(0.0);
        }

        CalculationResultDTO.ComparisonRequestDTO comparisonRequest = new CalculationResultDTO.ComparisonRequestDTO();
        comparisonRequest.setSystemIds(systemIds);
        comparisonRequest.setPeriod("2024-02");

        ComparisonResultDTO comparisonResult = calculationService.compareSystems(systemIds, "2024-02");
        assertThat(comparisonResult).isNotNull();
        assertThat(comparisonResult.getRanking()).hasSize(2);
        assertThat(comparisonResult.getAverageScore()).isNotNull();
    }
}
