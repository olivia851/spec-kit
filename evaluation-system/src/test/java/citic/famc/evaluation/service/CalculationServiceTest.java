package citic.famc.evaluation.service;

import citic.famc.evaluation.entity.*;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.repository.CalculationResultRepository;
import citic.famc.evaluation.repository.IndicatorDataRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationServiceTest {

    @Mock
    private IndicatorRepository indicatorRepository;

    @Mock
    private IndicatorDataRepository indicatorDataRepository;

    @Mock
    private CalculationResultRepository calculationResultRepository;

    @InjectMocks
    private CalculationService calculationService;

    private System testSystem;
    private Indicator safetyIndicator;
    private Indicator stabilityIndicator;
    private IndicatorData testData;

    @BeforeEach
    void setUp() {
        testSystem = new System();
        testSystem.setId(1L);
        testSystem.setSystemName("测试系统");
        testSystem.setSystemCode("TEST_SYS");

        safetyIndicator = new Indicator();
        safetyIndicator.setId(1L);
        safetyIndicator.setIndicatorName("系统可用率");
        safetyIndicator.setIndicatorCode("AVAILABILITY");
        safetyIndicator.setDimension("SAFETY");
        safetyIndicator.setNature("positive");
        safetyIndicator.setWeight(new BigDecimal("0.4"));
        safetyIndicator.setFormula("");

        stabilityIndicator = new Indicator();
        stabilityIndicator.setId(2L);
        stabilityIndicator.setIndicatorName("故障恢复时间");
        stabilityIndicator.setIndicatorCode("RECOVERY_TIME");
        stabilityIndicator.setDimension("STABILITY");
        stabilityIndicator.setNature("negative");
        stabilityIndicator.setWeight(new BigDecimal("0.6"));
        stabilityIndicator.setFormula("100 - x * 0.5");

        testData = new IndicatorData();
        testData.setId(1L);
        testData.setSystemId(1L);
        testData.setIndicatorId(1L);
        testData.setPeriod("2024-01");
        testData.setActualValue(new BigDecimal("99.95"));
        testData.setCreatedAt(LocalDateTime.now());
        testData.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void normalizeValue_WithPositiveIndicator_ShouldReturnCorrectScore() {
        BigDecimal actualValue = new BigDecimal("99.95");
        BigDecimal min = new BigDecimal("90.00");
        BigDecimal max = new BigDecimal("100.00");

        Indicator indicator = new Indicator();
        indicator.setId(1L);
        indicator.setNature("positive");

        when(indicatorDataRepository.findByIndicatorId(1L)).n        when(indicatorDataRepository.findByIndicatorId(1L)).thenReturn(Arrays.asList(testData));

        BigDecimal result = calculationService.normalizeValue(actualValue, indicator);

        assertThat(result).isNotNull();
        assertThat(result.compareTo(BigDecimal.ZERO)).isGreaterThanOrEqualTo(0);
        assertThat(result.compareTo(new BigDecimal("100"))).isLessThanOrEqualTo(0);
    }

    @Test
    void normalizeValue_WithNegativeIndicator_ShouldReturnCorrectScore() {
        testData.setActualValue(new BigDecimal("5"));
        testData.setIndicatorId(2L);

        Indicator indicator = new Indicator();
        indicator.setId(2L);
        indicator.setNature("negative");

        when(indicatorDataRepository.findByIndicatorId(2L)).thenReturn(Arrays.asList(testData));

        BigDecimal actualValue = new BigDecimal("5");
        BigDecimal result = calculationService.normalizeValue(actualValue, indicator);

        assertThat(result).isNotNull();
        assertThat(result.compareTo(BigDecimal.ZERO)).isGreaterThanOrEqualTo(0);
        assertThat(result.compareTo(new BigDecimal("100"))).isLessThanOrEqualTo(0);
    }

    @Test
    void normalizeValue_WithNullValue_ShouldReturnZero() {
        Indicator indicator = new Indicator();
        indicator.setId(1L);
        indicator.setNature("positive");

        BigDecimal result = calculationService.normalizeValue(null, indicator);

        assertThat(result).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void normalizeValue_WithEmptyData_ShouldReturnZero() {
        Indicator indicator = new Indicator();
        indicator.setId(1L);
        indicator.setNature("positive");

        when(indicatorDataRepository.findByIndicatorId(1L)).thenReturn(Collections.emptyList());

        BigDecimal actualValue = new BigDecimal("99.95");
        BigDecimal result = calculationService.normalizeValue(actualValue, indicator);

        assertThat(result).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void normalizeValue_WithEqualMinMax_ShouldReturnZero() {
        IndicatorData data = new IndicatorData();
        data.setActualValue(new BigDecimal("99.95"));
        data.setIndicatorId(1L);

        Indicator indicator = new Indicator();
        indicator.setId(1L);
        indicator.setNature("positive");

        when(indicatorDataRepository.findByIndicatorId(1L)).thenReturn(Arrays.asList(data));

        BigDecimal result = calculationService.normalizeValue(new BigDecimal("99.95"), indicator);

        assertThat(result).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void applyFormula_WithAddition_ShouldWork() {
        String formula = "x + 10";
        BigDecimal normalizedValue = new BigDecimal("50");

        Indicator indicator = new Indicator();
        indicator.setFormula(formula);

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(new BigDecimal("60"));
    }

    @Test
       void applyFormula_WithSubtraction_ShouldWork() {
        String formula = "x - 5";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(new BigDecimal("45"));
    }

    @Test
    void applyFormula_WithMultiplication_ShouldWork() {
        String formula = "x * 2";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(new BigDecimal("100"));
    }

    @Test
    void applyFormula_WithDivision_ShouldWork() {
        String formula = "x / 2";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(new BigDecimal("25"));
    }

    @Test
    void applyFormula_WithComplexFormula_ShouldWork() {
        String formula = "100 - x * 0.5";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(new BigDecimal("75"));
    }

    @Test
    void applyFormula_WithInvalidFormula_ShouldReturnOriginalValue() {
        String formula = "x + ";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(normalizedValue);
    }

    @Test
    void applyFormula_WithEmptyFormula_ShouldReturnOriginalValue() {
        String formula = "";
        BigDecimal normalizedValue = new BigDecimal("50");

        BigDecimal result = calculationService.applyFormula(normalizedValue, formula);

        assertThat(result).isEqualTo(normalizedValue);
    }

    @Test
    void getNormalizationBounds_WithData_ShouldReturnMinMax() {
        IndicatorData data1 = new IndicatorData();
        data1.setActualValue(new BigDecimal("90.00"));
        data1.setIndicatorId(1L);

        IndicatorData data2 = new IndicatorData();
        data2.setActualValue(new BigDecimal("99.95"));
        data2.setIndicatorId(1L);

        IndicatorData data3 = new IndicatorData();
        data3.setActualValue(new BigDecimal("95.50"));
        data3.setIndicatorId(1L);

        when(indicatorDataRepository.findByIndicatorId(1L))
                .thenReturn(Arrays.asList(data1, data2, data3));

        BigDecimal[] bounds = calculationService.getNormalizationBounds(safetyIndicator);

        assertThat(bounds).isNotNull();
        assertThat(bounds[0]).isEqualTo(new BigDecimal("90.00"));
        assertThat(bounds[1]).isEqualTo(new BigDecimal("99.95"));
    }

    @Test
    void getNormalizationBounds_WithEmptyData_ShouldReturnDefaultBounds() {
        when(indicatorDataRepository.findByIndicatorId(1L)).thenReturn(Collections.emptyList());

        BigDecimal[] bounds = calculationService.getNormalizationBounds(safetyIndicator);

        assertThat(bounds).isNotNull();
        assertThat(bounds[0]).isEqualTo(BigDecimal.ZERO);
        assertThat(bounds[1]).isEqualTo(BigDecimal.ONE);
    }

    @Test
    void calculateSystemScore_ShouldSuccess() throws Exception {
        IndicatorData data1 = new IndicatorData();
        data1.setSystemId(1L);
        data1.setIndicatorId(1L);
        data1.setPeriod("2024-01");
        data1.setActualValue(new BigDecimal("99.95"));

        when(indicatorRepository.findAll()).thenReturn(Arrays.asList(safetyIndicator, stabilityIndicator));
        when(indicatorDataRepository.findByIndicatorId(anyLong())).thenReturn(Arrays.asList(data1));
        when(indicatorDataRepository.findBySystemIdAndIndicatorIdAndPeriod(anyLong(), anyLong(), anyString()))
                .thenReturn(Optional.of(data1));

        CompletableFuture<Void> future = calculationService.calculateSystemScore(1L, "2024-01");
        future.get();

        verify(calculationResultRepository, atLeastOnce()).save(any(CalculationResult.class));
    }

    @Test
    void calculateSystemScore_WithNoIndicators_ShouldComplete() throws Exception {
        when(indicatorRepository.findAll()).thenReturn(Collections.emptyList());

        CompletableFuture<Void> future = calculationService.calculateSystemScore(1L, "2024-01");
        future.get();

        verify(calculationResultRepository, never()).save(any(CalculationResult.class));
    }

    @Test
    void recalculateAllScores_ShouldSuccess() throws Exception {
        IndicatorData data1 = new IndicatorData();
        data1.setSystemId(1L);
        data1.setIndicatorId(1L);
        data1.setPeriod("2024-01");
        data1.setActualValue(new BigDecimal("99.95"));

        IndicatorData data2 = new IndicatorData();
        data2.setSystemId(1L);
        data2.setIndicatorId(1L);
        data2.setPeriod("2024-02");
        data2.setActualValue(new BigDecimal("98.50"));

        when(indicatorDataRepository.findAll()).thenReturn(Arrays.asList(data1, data2));
        when(indicatorRepository.findAll()).thenReturn(Collections.singletonList(safetyIndicator));
        when(indicatorDataRepository.findByIndicatorId(anyLong())).thenReturn(Arrays.asList(data1, data2));
        when(indicatorDataRepository.findBySystemIdAndIndicatorIdAndPeriod(anyLong(), anyLong(), anyString()))
                .thenReturn(Optional.of(data1))
                .thenReturn(Optional.of(data2));

        CompletableFuture<Void> future = calculationService.recalculateAllScores();
        future.get();

        verify(calculationResultRepository, atLeast(2)).save(any(CalculationResult.class));
    }

    @Test
    void getDashboardData_ShouldReturnCorrectStructure() {
        CalculationResult dimensionResult = new CalculationResult();
        dimensionResult.setSystemId(1L);
        dimensionResult.setIndicatorId(null);
        dimensionResult.setPeriod("2024-01");
        dimensionResult.setDimension("SAFETY");
        dimensionResult.setScore(new BigDecimal("95.50"));

        CalculationResult indicatorResult = new CalculationResult();
        indicatorResult.setSystemId(1L);
        indicatorResult.setIndicatorId(1L);
        indicatorResult.setPeriod("2024-01");
        indicatorResult.setDimension("SAFETY");
        indicatorResult.setScore(new BigDecimal("99.50"));

        when(calculationResultRepository.findBySystemIdAndPeriod(1L, "2024-01"))
                .thenReturn(Arrays.asList(dimensionResult, indicatorResult));

        CalculationService.DashboardData dashboardData = calculationService.getDashboardData(1L, "2024-01");

        assertThat(dashboardData).isNotNull();
        assertThat(dashboardData.getSystemId()).isEqualTo(1L);
        assertThat(dashboardData.getPeriod()).isEqualTo("2024-01");
        assertThat(dashboardData.getDimensionScores()).hasSize(1);
        assertThat(dashboardData.getIndicatorScores()).hasSize(1);
        assertThat(dashboardData.getRadarData()).hasSize(1);
    }

    @Test
    void getDashboardData_WithNoResults_ShouldReturnEmptyStructure() {
        when(calculationResultRepository.findBySystemIdAndPeriod(1L, "2024-01"))
                .thenReturn(Collections.emptyList());

        CalculationService.DashboardData dashboardData = calculationService.getDashboardData(1L, "2024-01");

        assertThat(dashboardData).isNotNull();
        assertThat(dashboardData.getDimensionScores()).isEmpty();
        assertThat(dashboardData.getIndicatorScores()).isEmpty();
        assertThat(dashboardData.getRadarData()).isEmpty();
    }
}