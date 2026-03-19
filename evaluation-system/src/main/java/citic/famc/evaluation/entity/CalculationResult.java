package citic.famc.evaluation.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "calculation_results",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_calculation",
                        columnNames = {"system_id", "indicator_id", "period"})
        })
@Data
@EntityListeners(AuditingEntityListener.class)
public class CalculationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "system_id", nullable = false)
    private Long systemId;

    @Column(name = "indicator_id", nullable = false)
    private Long indicatorId;

    @Column(nullable = false, length = 20)
    private String period;

    @Column(name = "actual_value", precision = 10, scale = 2)
    private BigDecimal actualValue;

    @Column(name = "normalized_score", precision = 5, scale = 2)
    private BigDecimal normalizedScore;

    @Column(name = "dimension_code", length = 50)
    private String dimensionCode;

    @Column(precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "calculation_time")
    private LocalDateTime calculationTime;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId = 1L;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
