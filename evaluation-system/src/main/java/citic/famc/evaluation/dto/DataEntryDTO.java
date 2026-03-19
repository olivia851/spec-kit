package citic.famc.evaluation.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class DataEntryDTO extends BaseDTO {

    @NotNull(message = "系统ID不能为空")
    private Long systemId;

    @NotNull(message = "指标ID不能为空")
    private Long indicatorId;

    @NotBlank(message = "周期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "周期格式必须为YYYY-MM")
    private String period;

    @NotNull(message = "实际值不能为空")
    @DecimalMin(value = "0.00", message = "实际值必须大于等于0")
    @Digits(integer = 8, fraction = 2, message = "实际值最多8位整数，2位小数")
    private BigDecimal actualValue;

    @Size(max = 500, message = "备注最多500个字符")
    private String remarks;

    @Size(max = 100, message = "数据来源最多100个字符")
    private String dataSource;

    @Pattern(regexp = "^(DRAFT|SUBMITTED|APPROVED|REJECTED)$", message = "审核状态必须是DRAFT/SUBMITTED/APPROVED/REJECTED之一")
    private String auditStatus = "DRAFT";

    private BigDecimal normalizedScore;

    private BigDecimal weightedScore;
}