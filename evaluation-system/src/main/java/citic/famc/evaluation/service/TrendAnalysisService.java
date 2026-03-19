package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.TrendAnalysisResult;
import citic.famc.evaluation.entity.CalculationResult;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.CalculationResultRepository;
import citic.famc.evaluation.repository.SystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrendAnalysisService {

    private final CalculationResultRepository calculationResultRepository;
    private final SystemRepository systemRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    public TrendAnalysisResult analyzeTrend(Long systemId, String startPeriod, String endPeriod) {
        log.info("开始趋势分析 - systemId: {}, startPeriod: {}, endPeriod: {}", systemId, startPeriod, endPeriod);

        // 验证系统存在
        systemRepository.findById(systemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "系统不存在"));

        // 获取历史数据
        List<CalculationResult> historyResults = calculationResultRepository
                .findBySystemIdAndPeriodBetween(systemId, startPeriod, endPeriod);

        if (historyResults.isEmpty()) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "该时间段内没有计算结果数据");
        }

        TrendAnalysisResult result = new TrendAnalysisResult();
        result.setSystemId(systemId);
        result.setSystemName(getSystemName(systemId));
        result.setStartPeriod(startPeriod);
        result.setEndPeriod(endPeriod);

        // 按周期分组数据
        Map<String, List<CalculationResult>> resultsByPeriod = historyResults.stream()
                .collect(Collectors.groupingBy(CalculationResult::getPeriod));

        // 构建周期数据列表
        List<TrendAnalysisResult.PeriodData> periodDataList = new ArrayList<>();
        resultsByPeriod.forEach((period, results) -> {
            TrendAnalysisResult.PeriodData periodData = new TrendAnalysisResult.PeriodData();
            periodData.setPeriod(period);

            // 计算综合得分（所有维度得分的平均值）
            BigDecimal totalScore = results.stream()
                    .map(CalculationResult::getDimensionScore)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(results.size()), 2, BigDecimal.ROUND_HALF_UP);
            periodData.setTotalScore(totalScore);

            // 各维度得分
            Map<String, BigDecimal> dimensionScores = results.stream()
                    .collect(Collectors.toMap(
                            CalculationResult::getDimension,
                            CalculationResult::getDimensionScore,
                            (existing, replacement) -> existing
                    ));
            periodData.setDimensionScores(dimensionScores);

            periodDataList.add(periodData);
        });

        // 按周期排序
        periodDataList.sort(Comparator.comparing(p -> YearMonth.parse(p.getPeriod(), FORMATTER)));
        result.setPeriodDataList(periodDataList);

        // 计算环比和同比
        result.setPeriodOverPeriodChanges(calculatePeriodOverPeriodChanges(periodDataList));
        result.setYearOverYearChanges(calculateYearOverYearChanges(periodDataList));

        // 分析各维度趋势
        result.setDimensionTrends(analyzeDimensionTrends(periodDataList));

        // 识别整体趋势
        result.setOverallTrend(identifyOverallTrend(periodDataList));

        // 识别优势和待改进维度
        Map<String, List<BigDecimal>> dimensionScoresOverTime = new HashMap<>();
        periodDataList.forEach(pd -> {
            pd.getDimensionScores().forEach((dimension, score) -> {
                dimensionScoresOverTime.computeIfAbsent(dimension, k -> new ArrayList<>()).add(score);
            });
        });

        result.setStrengths(identifyStrengths(dimensionScoresOverTime));
        result.setWeaknesses(identifyWeaknesses(dimensionScoresOverTime));

        log.info("趋势分析完成 - systemId: {}, 周期数: {}", systemId, periodDataList.size());
        return result;
    }

    private Map<String, BigDecimal> calculatePeriodOverPeriodChanges(List<TrendAnalysisResult.PeriodData> periodDataList) {
        Map<String, BigDecimal> changes = new HashMap<>();

        for (int i = 1; i < periodDataList.size(); i++) {
            TrendAnalysisResult.PeriodData current = periodDataList.get(i);
            TrendAnalysisResult.PeriodData previous = periodDataList.get(i - 1);

            BigDecimal change = current.getTotalScore().subtract(previous.getTotalScore());
            changes.put(current.getPeriod() + "_mom", change);
        }

        return changes;
    }

    private Map<String, BigDecimal> calculateYearOverYearChanges(List<TrendAnalysisResult.PeriodData> periodDataList) {
        Map<String, BigDecimal> changes = new HashMap<>();

        Map<String, TrendAnalysisResult.PeriodData> periodMap = periodDataList.stream()
                .collect(Collectors.toMap(TrendAnalysisResult.PeriodData::getPeriod, p -> p));

        for (TrendAnalysisResult.PeriodData current : periodDataList) {
            YearMonth currentYm = YearMonth.parse(current.getPeriod(), FORMATTER);
            YearMonth lastYearYm = currentYm.minusYears(1);
            String lastYearPeriod = lastYearYm.format(FORMATTER);

            TrendAnalysisResult.PeriodData lastYearData = periodMap.get(lastYearPeriod);
            if (lastYearData != null) {
                BigDecimal change = current.getTotalScore().subtract(lastYearData.getTotalScore());
                changes.put(current.getPeriod() + "_yoy", change);
            }
        }

        return changes;
    }

    private Map<String, TrendAnalysisResult.TrendInfo> analyzeDimensionTrends(List<TrendAnalysisResult.PeriodData> periodDataList) {
        Map<String, TrendAnalysisResult.TrendInfo> trends = new HashMap<>();

        // 获取所有维度
        Set<String> dimensions = new HashSet<>();
        periodDataList.forEach(pd -> dimensions.addAll(pd.getDimensionScores().keySet()));

        for (String dimension : dimensions) {
            List<BigDecimal> scores = periodDataList.stream()
                    .map(pd -> pd.getDimensionScores().getOrDefault(dimension, BigDecimal.ZERO))
                    .collect(Collectors.toList());

            TrendAnalysisResult.TrendInfo trendInfo = new TrendAnalysisResult.TrendInfo();

            if (scores.size() >= 2) {
                BigDecimal first = scores.get(0);
                BigDecimal last = scores.get(scores.size() - 1);
                BigDecimal changeRate = last.subtract(first).divide(first, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

                trendInfo.setChangeRate(changeRate);

                if (changeRate.compareTo(BigDecimal.valueOf(5)) > 0) {
                    trendInfo.setDirection("UP");
                    trendInfo.setDescription("显著上升");
                } else if (changeRate.compareTo(BigDecimal.valueOf(-5)) < 0) {
                    trendInfo.setDirection("DOWN");
                    trendInfo.setDescription("显著下降");
                } else {
                    trendInfo.setDirection("STABLE");
                    trendInfo.setDescription("保持稳定");
                }
            } else {
                trendInfo.setDirection("STABLE");
                trendInfo.setDescription("数据不足");
                trendInfo.setChangeRate(BigDecimal.ZERO);
            }

            trends.put(dimension, trendInfo);
        }

        return trends;
    }

    private String identifyOverallTrend(List<TrendAnalysisResult.PeriodData> periodDataList) {
        if (periodDataList.size() < 2) {
            return "STABLE";
        }

        BigDecimal first = periodDataList.get(0).getTotalScore();
        BigDecimal last = periodDataList.get(periodDataList.size() - 1).getTotalScore();
        BigDecimal changeRate = last.subtract(first).divide(first, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        if (changeRate.compareTo(BigDecimal.valueOf(5)) > 0) {
            return "UP";
        } else if (changeRate.compareTo(BigDecimal.valueOf(-5)) < 0) {
            return "DOWN";
        } else {
            return "STABLE";
        }
    }

    private List<String> identifyStrengths(Map<String, List<BigDecimal>> dimensionScoresOverTime) {
        List<String> strengths = new ArrayList<>();

        dimensionScoresOverTime.forEach((dimension, scores) -> {
            if (scores.size() >= 2) {
                BigDecimal latest = scores.get(scores.size() - 1);
                BigDecimal average = scores.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(scores.size()), 2, BigDecimal.ROUND_HALF_UP);

                if (latest.compareTo(average.add(BigDecimal.valueOf(5))) > 0) {
                    strengths.add(dimension);
                }
            }
        });

        return strengths;
    }

    private List<String> identifyWeaknesses(Map<String, List<BigDecimal>> dimensionScoresOverTime) {
        List<String> weaknesses = new ArrayList<>();

        dimensionScoresOverTime.forEach((dimension, scores) -> {
            if (scores.size() >= 2) {
                BigDecimal latest = scores.get(scores.size() - 1);
                BigDecimal average = scores.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(scores.size()), 2, BigDecimal.ROUND_HALF_UP);

                if (latest.compareTo(average.subtract(BigDecimal.valueOf(5))) < 0) {
                    weaknesses.add(dimension);
                }
            }
        });

        return weaknesses;
    }

    private String getSystemName(Long systemId) {
        return systemRepository.findById(systemId)
                .map(System::getName)
                .orElse("未知系统");
    }
}