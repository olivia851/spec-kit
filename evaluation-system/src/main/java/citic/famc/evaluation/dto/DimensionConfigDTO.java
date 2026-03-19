package citic.famc.evaluation.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 维度配置DTO
 */
@Data
public class DimensionConfigDTO {

    /**
     * 维度编码
     */
    @NotBlank(message = "维度编码不能为空")
    private String dimensionCode;

    /**
     * 维度名称
     */
    @NotBlank(message = "维度名称不能为空")
    private String dimensionName;

    /**
     * 维度描述
     */
    private String description;

    /**
     * 维度权重
     */
    @NotNull(message = "权重不能为空")
    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "1.0", message = "权重不能大于1")
    private BigDecimal weight = new BigDecimal("0.2");

    /**
     * 排序顺序
     */
    private Integer sortOrder = 0;

    /**
     * 状态
     */
    private String status = "ACTIVE";

    /**
     * 租户ID
     */
    private Long tenantId = 1L;

    /**
     * 权重更新DTO（批量更新用）
     */
    @Data
    public static class WeightUpdate {
        @NotNull(message = "维度ID不能为空")
        private Long id;

        @NotNull(message = "权重不能为空")
        @DecimalMin(value = "0.0", message = "权重不能小于0")
        @DecimalMax(value = "1.0", message = "权重不能大于1")
        private BigDecimal weight;
    }
}
