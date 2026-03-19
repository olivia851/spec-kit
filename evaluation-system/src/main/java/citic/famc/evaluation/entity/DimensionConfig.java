package citic.famc.evaluation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维度配置实体类
 * 支持动态配置评价维度，无需修改代码
 */
@Entity
@Table(name = "dimension_config")
@Data
@EntityListeners(AuditingEntityListener.class)
public class DimensionConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 维度编码（唯一标识）
     * 示例：SAFETY, STABILITY, PRACTICALITY, USABILITY, INTELLIGENCE
     */
    @Column(nullable = false, unique = true, length = 50)
    private String dimensionCode;

    /**
     * 维度名称（展示用）
     * 示例：安全、稳定、实用、好用、智能
     */
    @Column(nullable = false, length = 100)
    private String dimensionName;

    /**
     * 维度描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 维度权重（用于综合得分计算）
     * 示例：0.2 表示20%权重
     */
    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal weight = new BigDecimal("0.2");

    /**
     * 排序顺序（用于前端展示排序）
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 状态（ACTIVE-启用，INACTIVE-停用）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    /**
     * 租户ID（用于多租户隔离）
     */
    @Column(name = "tenant_id", nullable = false)
    private Long tenantId = 1L;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Version
    private Long version;

    /**
     * 状态枚举
     */
    public enum Status {
        ACTIVE,    // 启用
        INACTIVE   // 停用
    }
}
