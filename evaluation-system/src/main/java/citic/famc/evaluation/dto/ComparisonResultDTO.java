package citic.famc.evaluation.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ComparisonResultDTO {
    private Long id;
    private String systemCode;
    private String systemName;
    private BigDecimal currentScore;
    private BigDecimal previousScore;
    private BigDecimal changeAmount;
    private Double changePercentage;
    private String trend;
    private String calculationPeriod;
    private LocalDateTime comparisonTime;
    private List<DimensionComparisonDTO> dimensionComparisons;

    @Data
    public static class DimensionComparisonDTO {
        private String dimensionCode;
        private String dimensionName;
        private BigDecimal currentScore;
        private BigDecimal previousScore;
        private BigDecimal changeAmount;
        private Double changePercentage;
        private String trend;
    }
}
