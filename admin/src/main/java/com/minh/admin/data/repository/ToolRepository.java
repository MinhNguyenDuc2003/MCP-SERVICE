package com.minh.admin.data.repository;

import com.minh.admin.data.entity.ToolEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ToolRepository extends JpaRepository<ToolEntity, UUID> {

    Optional<ToolEntity> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNull(String name);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(String name, UUID excludeId);

    List<ToolEntity> findAllByActiveIsTrueAndDeletedAtIsNull();

    @Query(value = """
            SELECT t FROM ToolEntity t
            WHERE t.deletedAt IS NULL
              AND (:search IS NULL OR :search = '' OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<ToolEntity> getPaging(Pageable pageable, @Param("search") String search);

    @Query("SELECT t FROM ToolEntity t WHERE t.active = true AND t.deletedAt IS NULL AND t.type = 'MCP' AND t.connectionConfig IS NOT NULL")
    List<ToolEntity> findActiveExternalTools();
}
