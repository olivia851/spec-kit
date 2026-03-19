package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.DimensionConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 维度配置Repository
 * 提供维度数据的CRUD和查询操作
 */
@Repository
public interface DimensionConfigRepository extends JpaRepository<DimensionConfig, Long> {

    /**
     * 根据维度编码查询
     */
    Optional<DimensionConfig> findByDimensionCode(String dimensionCode);

    /**
     * 根据状态查询（分页）
     */
    Page<DimensionConfig> findByStatus(String status, Pageable pageable);

    /**
     * 根据状态查询（不分页）
     */
    List<DimensionConfig> findByStatus(String status);

    /**
     * 根据租户ID查询
     */
    List<DimensionConfig> findByTenantId(Long tenantId);

    /**
     * 统计使用某个维度的指标数量
     */
    @Query(value = "SELECT COUNT(*) FROM indicators WHERE dimension_code = :dimensionCode", nativeQuery = true)
    long countIndicatorsByDimension(@Param("dimensionCode") String dimensionCode);

    /**
     * 根据维度编码和租户ID查询
     */
    Optional<DimensionConfig> findByDimensionCodeAndTenantId(String dimensionCode, Long tenantId);

    /**
     * 根据状态和租户ID查询
     */
    List<DimensionConfig> findByStatusAndTenantId(String status, Long tenantId);
}
