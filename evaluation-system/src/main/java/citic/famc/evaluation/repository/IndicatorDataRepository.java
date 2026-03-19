package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.IndicatorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IndicatorDataRepository extends JpaRepository<IndicatorData, Long> {

    List<IndicatorData> findBySystemIdAndPeriod(Long systemId, String period);

    List<IndicatorData> findBySystemId(Long systemId);

    @Query("SELECT DISTINCT d.period FROM IndicatorData d ORDER BY d.period DESC")
    List<String> findDistinctPeriods();

    @Query("SELECT DISTINCT d.systemId FROM IndicatorData d WHERE d.period = :period")
    List<Long> findDistinctSystemIdsByPeriod(@Param("period") String period);
}
