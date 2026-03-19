package citic.famc.evaluation.repository;

import citic.famc.evaluation.entity.System;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemRepository extends JpaRepository<System, Long> {

    System findByCode(String code);

    @Query("SELECT s FROM System s WHERE " +
           "(:name IS NULL OR s.name LIKE %:name%) AND " +
           "(:code IS NULL OR s.code LIKE %:code%) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<System> searchSystems(@Param("name") String name,
                               @Param("code") String code,
                               @Param("status") String status,
                               Pageable pageable);

    /**
     * 统计系统的指标数据数量
     */
    @Query(value = "SELECT COUNT(*) FROM indicator_data WHERE system_id = :systemId", nativeQuery = true)
    long countIndicatorDataBySystemId(@Param("systemId") Long systemId);
}