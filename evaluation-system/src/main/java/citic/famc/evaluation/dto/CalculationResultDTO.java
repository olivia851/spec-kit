package citic.famc.evaluation.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CalculationResultDTO {
    private Long id;
    private Long systemId;
    private String systemName;
    private BigDecimal totalScore;
    private String scoreLevel;
    private LocalDateTime calculationTime;
    private String calculationPeriod;
    private String status;
}
