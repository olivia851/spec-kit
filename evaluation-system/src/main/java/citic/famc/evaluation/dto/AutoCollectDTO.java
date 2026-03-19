package citic.famc.evaluation.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class AutoCollectDTO {
    @NotNull(message = "系统ID不能为空")
    private Long systemId;
    
    @NotNull(message = "指标ID不能为空")
    private Long indicatorId;
    
    @NotNull(message = "实际值不能为空")
    private BigDecimal actualValue;
    
    @NotNull(message = "统计周期不能为空")
    private String period;
    
    private String dataSource;
    
    private String remarks;
}