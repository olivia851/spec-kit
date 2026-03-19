package citic.famc.evaluation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class TrendAnalysisResult {
    private Long systemId;
    private String systemName;
    private String startPeriod;
    private String endPeriod;
    private List<PeriodData> periodDataList;
    private Map<String, TrendInfo> dimensionTrends;
    private Map<String, BigDecimal> periodOverPeriodChanges; // 环比变化
    private Map<String, BigDecimal> yearOverYearChanges; // 同比变化
    private String overallTrend; // UP, DOWN, STABLE
    private List<String> strengths; // 优势维度
    private List<String> weaknesses; // 待改进维度

    @Data
    public static class PeriodData {
        private String period;
        private BigDecimal totalScore;
        private Map<String, BigDecimal> dimensionScores;
    }

    @Data
    public static class TrendInfo {
        private String direction; // UP, DOWN, STABLE
        private BigDecimal changeRate; // 变化率
        private String description;
    }
}