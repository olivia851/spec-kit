package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.CalculationResultDTO;
import citic.famc.evaluation.dto.DimensionScoreDTO;
import citic.famc.evaluation.dto.RadarDataDTO;
import citic.famc.evaluation.entity.*;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.CalculationResultRepository;
import citic.famc.evaluation.repository.IndicatorDataRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalculationService {

    private final IndicatorRepository indicatorRepository;
    private final IndicatorDataRepository indicatorDataRepository;
    private final CalculationResultRepository calculationResultRepository;
    private final MeterRegistry meterRegistry;

    @Async
    @CacheEvict(value = "calculationResults", key = "#systemId + ':' + #period")
    @Transactional
    public CompletableFuture<Void> calculateSystemScore(Long systemId, String period) {
        log.info("开始计算系统得分 - systemId: {}, period: {}", systemId, period);

        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            meterRegistry.counter("calculation.requests",
                    "system", systemId.toString(),
                    "period", period).increment();
            List<Indicator> indicators = indicatorRepository.findAll();
            
            if (indicators.isEmpty()) {
                log.warn("没有配置任何指标，无法计算得分");
                return CompletableFuture.completedFuture(null);
            }

            Map<String, List<Indicator>> indicatorsByDimension = indicators.stream()
                    .collect(Collectors.groupingBy(Indicator::getDimension));

            for (Map.Entry<String, List<Indicator>> entry : indicatorsByDimension.entrySet()) {
                String dimension = entry.getKey();
                List<Indicator> dimensionIndicators = entry.getValue();
                
                BigDecimal dimensionScore = calculateDimensionScore(systemId, period, dimension, dimensionIndicators);
                
                saveCalculationResult(systemId, null, period, dimension, dimensionScore);
                
                for (Indicator indicator : dimensionIndicators) {
                    BigDecimal indicatorScore = calculateIndicatorScore(systemId, period, indicator);
                    saveCalculationResult(systemId, indicator.getId(), period, dimension, indicatorScore);
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            log.info("系统得分计算完成 - systemId: {}, period: {}, 耗时: {}ms", systemId, period, duration);

            // 记录指标
            sample.stop(meterRegistry.timer("calculation.duration",
                    "system", systemId.toString()));

            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("计算系统得分失败 - systemId: {}, period: {}", systemId, period, e);
            sample.stop(meterRegistry.timer("calculation.duration",
                    "system", systemId.toString(), "status", "error"));
            meterRegistry.counter("calculation.failures",
                    "system", systemId.toString(),
                    "period", period).increment();
            return CompletableFuture.failedFuture(e);
        }
    }

    // 对比分析扩展：比较多个系统
    public ComparisonResult compareSystems(List<Long> systemIds, String period) {
        if (systemIds == null || systemIds.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "系统ID列表不能为空");
        }
        
        if (systemIds.size() > 5) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "最多只能对比5个系统");
        }
        
        List<SystemData> systemDataList = new ArrayList<>();
        Map<String, List<BigDecimal>> dimensionScoresMap = new HashMap<>();
        
        // 获取所有系统的数据
        for (Long systemId : systemIds) {
            DashboardData dashboardData = getDashboardData(systemId, period);
            SystemData systemData = new SystemData();
            systemData.setSystemId(systemId);
            systemData.setSystemName(getSystemName(systemId));
            systemData.setDimensionScores(dashboardData.getDimensionScores());
            systemData.setTotalScore(calculateTotalScore(dashboardData.getDimensionScores()));
            systemDataList.add(systemData);
            
            // 收集各维度的分数用于计算平均值
            for (Map.Entry<String, BigDecimal> entry : dashboardData.getDimensionScores().entrySet()) {
                dimensionScoresMap.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                    .add(entry.getValue());
            }
        }
        
        // 计算排名
        systemDataList.sort((a, b) -> b.getTotalScore().compareTo(a.getTotalScore()));
        for (int i = 0; i < systemDataList.size(); i++) {
            systemDataList.get(i).setRank(i + 1);
        }
        
        // 计算各维度平均分
        Map<String, BigDecimal> averageDimensionScores = new HashMap<>();
        for (Map.Entry<String, List<BigDecimal>> entry : dimensionScoresMap.entrySet()) {
            BigDecimal average = entry.getValue().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(entry.getValue().size()), 2, RoundingMode.HALF_UP);
            averageDimensionScores.put(entry.getKey(), average);
        }
        
        ComparisonResult result = new ComparisonResult();
        result.setPeriod(period);
        result.setSystemDataList(systemDataList);
        result.setAverageDimensionScores(averageDimensionScores);
        
        return result;
    }

    private String getSystemName(Long systemId) {
        // 这里应该从SystemRepository获取，为简化直接返回
        return "系统" + systemId;
    }

    private BigDecimal calculateTotalScore(Map<String, BigDecimal> dimensionScores) {
        if (dimensionScores.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sum = dimensionScores.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(dimensionScores.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateDimensionScore(Long systemId, String period, String dimension, List<Indicator> indicators) {
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal weightedSum = BigDecimal.ZERO;

        for (Indicator indicator : indicators) {
            BigDecimal indicatorScore = calculateIndicatorScore(systemId, period, indicator);
            BigDecimal weight = Optional.ofNullable(indicator.getWeight()).orElse(BigDecimal.ONE);
            
            weightedSum = weightedSum.add(indicatorScore.multiply(weight));
            totalWeight = totalWeight.add(weight);
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return weightedSum.divide(totalWeight, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateIndicatorScore(Long systemId, String period, Indicator indicator) {
        Optional<IndicatorData> dataOptional = indicatorDataRepository
                .findBySystemIdAndIndicatorIdAndPeriod(systemId, indicator.getId(), period);

        if (!dataOptional.isPresent()) {
            return BigDecimal.ZERO;
        }

        IndicatorData data = dataOptional.get();
        BigDecimal actualValue = data.getActualValue();

        if (actualValue == null) {
            return BigDecimal.ZERO;
        }

        return normalizeValue(actualValue, indicator);
    }

    @Cacheable(value = "normalizationBounds", key = "#indicator.id")
    public BigDecimal[] getNormalizationBounds(Indicator indicator) {
        List<IndicatorData> allData = indicatorDataRepository.findByIndicatorId(indicator.getId());
        
        if (allData.isEmpty()) {
            return new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE};
        }

        BigDecimal max = allData.stream()
                .map(IndicatorData::getActualValue)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ONE);

        BigDecimal min = allData.stream()
                .map(IndicatorData::getActualValue)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        return new BigDecimal[]{min, max};
    }

    public BigDecimal normalizeValue(BigDecimal value, Indicator indicator) {
        if (value == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal[] bounds = getNormalizationBounds(indicator);
        BigDecimal min = bounds[0];
        BigDecimal max = bounds[1];

        if (max.compareTo(min) == 0) {
            return indicator.getNature() == Indicator.IndicatorType.POSITIVE ?
                    BigDecimal.valueOf(100) : BigDecimal.ZERO;
        }

        BigDecimal normalized;
        if (indicator.getNature() == Indicator.IndicatorType.NEGATIVE) {
            // 负向指标：值越小得分越高
            normalized = max.subtract(value)
                    .divide(max.subtract(min), 10, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        } else {
            // 正向指标：值越大得分越高
            normalized = value.subtract(min)
                    .divide(max.subtract(min), 10, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        normalized = applyFormula(normalized, indicator.getCalculationFormula());

        return normalized.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100));
    }

    private BigDecimal applyFormula(BigDecimal normalizedValue, String formula) {
        if (formula == null || formula.trim().isEmpty()) {
            return normalizedValue;
        }

        try {
            String expression = formula.replace("x", normalizedValue.toString());
            
            if (expression.contains("+") || expression.contains("-") || 
                expression.contains("*") || expression.contains("/")) {
                
                String[] parts = expression.split("\\s*([+\\-*/])\\s*");
                String[] operators = expression.split("\\s*\\d+\\.?\\d*\\s*");
                
                BigDecimal result = new BigDecimal(parts[0]);
                
                for (int i = 1; i < parts.length; i++) {
                    BigDecimal operand = new BigDecimal(parts[i]);
                    String operator = operators[i].trim();
                    
                    switch (operator) {
                        case "+":
                            result = result.add(operand);
                            break;
                        case "-":
                            result = result.subtract(operand);
                            break;
                        case "*":
                            result = result.multiply(operand);
                            break;
                        case "/":
                            if (operand.compareTo(BigDecimal.ZERO) != 0) {
                                result = result.divide(operand, 10, RoundingMode.HALF_UP);
                            }
                            break;
                        default:
                            break;
                    }
                }
                
                return result;
            }
            
            return normalizedValue;
            
        } catch (Exception e) {
            log.warn("公式计算失败: {}, 使用原始值", formula, e);
            return normalizedValue;
        }
    }

    private void saveCalculationResult(Long systemId, Long indicatorId, String period, 
                                     String dimension, BigDecimal score) {
        CalculationResult result = new CalculationResult();
        result.setSystemId(systemId);
        result.setIndicatorId(indicatorId);
        result.setPeriod(period);
        result.setDimension(dimension);
        result.setScore(score);
        result.setCalculatedAt(LocalDateTime.now());
        result.setCalculationMethod("MIN_MAX_NORMALIZATION");
        result.setTenantId(1L);
        
        calculationResultRepository.save(result);
    }

    @Async
    @CacheEvict(value = "calculationResults", allEntries = true)
    @Transactional
    public CompletableFuture<Void> recalculateAllScores() {
        log.info("开始重新计算所有系统得分");
        
        try {
            List<System> allSystems = indicatorDataRepository.findAll()
                    .stream()
                    .map(IndicatorData::getSystemId)
                    .distinct()
                    .map(systemId -> {
                        System system = new System();
                        system.setId(systemId);
                        return system;
                    })
                    .collect(Collectors.toList());

            List<String> allPeriods = indicatorDataRepository.findAll()
                    .stream()
                    .map(IndicatorData::getPeriod)
                    .distinct()
                    .collect(Collectors.toList());

            for (System system : allSystems) {
                for (String period : allPeriods) {
                    calculateSystemScore(system.getId(), period);
                }
            }

            log.info("所有系统得分重新计算完成");
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("重新计算所有系统得分失败", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    @Cacheable(value = "calculationResults", key = "#systemId + ':' + #period")
    public DashboardData getDashboardData(Long systemId, String period) {
        log.info("查询仪表板数据 - systemId: {}, period: {}", systemId, period);
        
        List<CalculationResult> results = calculationResultRepository
                .findBySystemIdAndPeriod(systemId, period);

        DashboardData dashboardData = new DashboardData();
        dashboardData.setSystemId(systemId);
        dashboardData.setPeriod(period);

        Map<String, BigDecimal> dimensionScores = new HashMap<>();
        Map<Long, BigDecimal> indicatorScores = new HashMap<>();

        for (CalculationResult result : results) {
            if (result.getIndicatorId() == null) {
                dimensionScores.put(result.getDimension(), result.getScore());
            } else {
                indicatorScores.put(result.getIndicatorId(), result.getScore());
            }
        }

        dashboardData.setDimensionScores(dimensionScores);
        dashboardData.setIndicatorScores(indicatorScores);

        List<RadarData> radarDataList = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : dimensionScores.entrySet()) {
            RadarData radarData = new RadarData();
            radarData.setDimension(entry.getKey());
            radarData.setScore(entry.getValue());
            radarDataList.add(radarData);
        }
        dashboardData.setRadarData(radarDataList);

        return dashboardData;
    }

    // 对比分析结果类
    public static class ComparisonResult {
        private String period;
        private List<SystemData> systemDataList;
        private Map<String, BigDecimal> averageDimensionScores;

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public List<SystemData> getSystemDataList() {
            return systemDataList;
        }

        public void setSystemDataList(List<SystemData> systemDataList) {
            this.systemDataList = systemDataList;
        }

        public Map<String, BigDecimal> getAverageDimensionScores() {
            return averageDimensionScores;
        }

        public void setAverageDimensionScores(Map<String, BigDecimal> averageDimensionScores) {
            this.averageDimensionScores = averageDimensionScores;
        }
    }

    public static class SystemData {
        private Long systemId;
        private String systemName;
        private Map<String, BigDecimal> dimensionScores;
        private BigDecimal totalScore;
        private Integer rank;

        public Long getSystemId() {
            return systemId;
        }

        public void setSystemId(Long systemId) {
            this.systemId = systemId;
        }

        public String getSystemName() {
            return systemName;
        }

        public void setSystemName(String systemName) {
            this.systemName = systemName;
        }

        public Map<String, BigDecimal> getDimensionScores() {
            return dimensionScores;
        }

        public void setDimensionScores(Map<String, BigDecimal> dimensionScores) {
            this.dimensionScores = dimensionScores;
        }

        public BigDecimal getTotalScore() {
            return totalScore;
        }

        public void setTotalScore(BigDecimal totalScore) {
            this.totalScore = totalScore;
        }

        public Integer getRank() {
            return rank;
        }

        public void setRank(Integer rank) {
            this.rank = rank;
        }
    }

    public static class DashboardData {
        private Long systemId;
        private String period;
        private Map<String, BigDecimal> dimensionScores;
        private Map<Long, BigDecimal> indicatorScores;
        private List<RadarData> radarData;

        public Long getSystemId() {
            return systemId;
        }

        public void setSystemId(Long systemId) {
            this.systemId = systemId;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public Map<String, BigDecimal> getDimensionScores() {
            return dimensionScores;
        }

        public void setDimensionScores(Map<String, BigDecimal> dimensionScores) {
            this.dimensionScores = dimensionScores;
        }

        public Map<Long, BigDecimal> getIndicatorScores() {
            return indicatorScores;
        }

        public void setIndicatorScores(Map<Long, BigDecimal> indicatorScores) {
            this.indicatorScores = indicatorScores;
        }

        public List<RadarData> getRadarData() {
            return radarData;
        }

        public void setRadarData(List<RadarData> radarData) {
            this.radarData = radarData;
        }
    }

    public static class RadarData {
        private String dimension;
        private BigDecimal score;

        public String getDimension() {
            return dimension;
        }

        public void setDimension(String dimension) {
            this.dimension = dimension;
        }

        public BigDecimal getScore() {
            return score;
        }

        public void setScore(BigDecimal score) {
            this.score = score;
        }
    }
}