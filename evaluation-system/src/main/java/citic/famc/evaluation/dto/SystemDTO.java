package citic.famc.evaluation.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@EqualsAndHashCode(callSuper = true)
public class SystemDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 系统编码
     */
    @NotBlank(message = "系统编码不能为空")
    @Size(max = 50, message = "系统编码长度不能超过50")
    private String code;

    /**
     * 系统名称
     */
    @NotBlank(message = "系统名称不能为空")
    @Size(max = 100, message = "系统名称长度不能超过100")
    private String name;

    /**
     * 系统描述
     */
    @Size(max = 500, message = "系统描述长度不能超过500")
    private String description;

    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    private String status;

    /**
     * 租户ID
     */
    @NotNull(message = "租户ID不能为空")
    private Long tenantId;
}
