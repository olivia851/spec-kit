package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.CalculationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
public interface CalculationResultRepository extends JpaRepository<CalculationResult, Long> {

    List<CalculationResult> findBySystemIdAndPeriod(Long systemId, String period);

    List<CalculationResult> findByDimensionCodeAndPeriod(String dimensionCode, String period);

    List<CalculationResult> findBySystemId(Long systemId);

    @Modifying
    @Transactional
    @Query("DELETE FROM CalculationResult cr WHERE cr.systemId = :systemId AND cr.period = :period")
    void deleteBySystemIdAndPeriod(@Param("systemId") Long systemId, @Param("period") String period);

    /**
     * 获取所有有计算结果的系统ID和周期列表（用于权重变更后重算）
     */
    @Query("SELECT DISTINCT cr.systemId, cr.period FROM CalculationResult cr")
    List<Object[]> findAllSystemIdsAndPeriods();
}
