package com.minh.admin.data.repository;

import com.minh.admin.data.entity.UsageAggregationStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Repository
public interface UsageAggregationStateRepository extends JpaRepository<UsageAggregationStateEntity, Short> {

    @Query("SELECT COALESCE(MAX(s.lastProcessedDate), :fallback) FROM UsageAggregationStateEntity s WHERE s.id = 1")
    LocalDate getLastProcessedDate(@Param("fallback") LocalDate fallback);

    @Transactional
    @Modifying
    @Query("""
            UPDATE UsageAggregationStateEntity s
            SET s.lastProcessedDate = :date
            WHERE s.id = 1
            """)
    int updateLastProcessedDate(@Param("date") LocalDate date);
}
