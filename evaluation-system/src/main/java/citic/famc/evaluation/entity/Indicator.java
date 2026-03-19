package citic.famc.evaluation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 指标定义实体类
 * 支持动态配置，无数量限制
 */
@Entity
@Table(name = "indicators")
@Data
@EntityListeners(AuditingEntityListener.class)
public class Indicator {

    public enum IndicatorType {
        POSITIVE,      // 正向指标
        NEGATIVE       // 负向指标
    }

    public enum Status {
        ACTIVE,        // 启用
        INACTIVE       // 停用
    }

    public enum ExtractMethod {
        AUTO,          // 自动采集
        MANUAL         // 人工录入
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    /**
     * 维度编码（关联dimension_config表）
     * 使用String类型支持动态配置，而非枚举硬编码
     * 示例：SAFETY, STABILITY, PRACTICALITY, USABILITY, INTELLIGENCE
     */
    @Column(nullable = false, length = 50)
    private String dimension;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;

    @Column(length = 20)
    private String unit;

    @Column(name = "min_value", precision = 10, scale = 2)
    private BigDecimal minValue;

    @Column(name = "max_value", precision = 10, scale = 2)
    private BigDecimal maxValue;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ACTIVE;

    @Column(name = "calculation_formula", length = 500)
    private String calculationFormula;

    @Column(name = "data_source", length = 200)
    private String dataSource;

    @Column(name = "responsible_dept", length = 100)
    private String responsibleDept;

    @Enumerated(EnumType.STRING)
    @Column(name = "extract_method", length = 20)
    private ExtractMethod extractMethod = ExtractMethod.MANUAL;

    @Column(name = "target_value", precision = 10, scale = 2)
    private BigDecimal targetValue;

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
     * 便捷方法：获取维度对象（懒加载）
     * 注意：此方法会触发额外查询，请在Service层使用JOIN FETCH优化
     */
    @Transient
    private DimensionConfig dimensionConfig;

    /**
     * 设置维度编码和维度对象
     */
    public void setDimension(String dimensionCode, DimensionConfig dimensionConfig) {
        this.dimension = dimensionCode;
        this.dimensionConfig = dimensionConfig;
    }

    /**
     * 获取维度名称（用于展示）
     * 如果dimensionConfig已加载，返回其名称；否则返回编码
     */
    public String getDimensionName() {
        if (dimensionConfig != null) {
            return dimensionConfig.getDimensionName();
        }
        return dimension;
    }
}