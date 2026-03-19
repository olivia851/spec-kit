package citic.famc.evaluation.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DimensionScoreDTO {
    private String dimensionCode;
    private String dimensionName;
    private BigDecimal score;
    private BigDecimal weight;
    private String level;
}
