package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.Indicator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IndicatorRepository extends JpaRepository<Indicator, Long> {

    Optional<Indicator> findByCode(String code);

    Page<Indicator> findByDimension(String dimension, Pageable pageable);

    List<Indicator> findByStatus(Indicator.Status status);

    @Query("SELECT i FROM Indicator i WHERE " +
           "(:name IS NULL OR i.name LIKE %:name%) AND " +
           "(:dimension IS NULL OR i.dimension = :dimension) AND " +
           "(:status IS NULL OR i.status = :status)")
    Page<Indicator> findByFilters(@Param("name") String name,
                                  @Param("dimension") String dimension,
                                  @Param("status") String status,
                                  Pageable pageable);

    /**
     * 统计使用某个指标的数据数量
     */
    @Query(value = "SELECT COUNT(*) FROM indicator_data WHERE indicator_id = :indicatorId", nativeQuery = true)
    long countIndicatorDataById(@Param("indicatorId") Long indicatorId);
}