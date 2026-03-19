package citic.famc.evaluation.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class IndicatorDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 指标编码
     */
    @NotBlank(message = "指标编码不能为空")
    private String code;

    /**
     * 指标名称
     */
    @NotBlank(message = "指标名称不能为空")
    private String name;

    /**
     * 维度编码
     */
    @NotBlank(message = "维度编码不能为空")
    private String dimension;

    /**
     * 权重（0-1之间）
     */
    @NotNull(message = "权重不能为空")
    @DecimalMin(value = "0.00", message = "权重不能小于0")
    @DecimalMax(value = "1.00", message = "权重不能大于1")
    private BigDecimal weight;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 最小值
     */
    private BigDecimal minValue;

    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 指标描述
     */
    private String description;

    /**
     * 计算公式
     */
    private String calculationFormula;

    /**
     * 数据来源
     */
    private String dataSource;

    /**
     * 责任部门
     */
    private String responsibleDept;

    /**
     * 权重更新DTO
     */
    @Data
    public static class WeightUpdateDTO {
        /**
         * 指标ID
         */
        @NotNull(message = "指标ID不能为空")
        private Long id;

        /**
         * 权重
         */
        @NotNull(message = "权重不能为空")
        @DecimalMin(value = "0.00", message = "权重不能小于0")
        @DecimalMax(value = "1.00", message = "权重不能大于1")
        private BigDecimal weight;
    }
}
