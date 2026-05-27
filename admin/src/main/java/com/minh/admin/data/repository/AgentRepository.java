package com.minh.admin.data.repository;

import com.minh.admin.data.entity.AgentEntity;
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
public interface AgentRepository extends JpaRepository<AgentEntity, UUID> {

    Optional<AgentEntity> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNull(String name);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(String name, UUID excludeId);

    List<AgentEntity> findAllByActiveIsTrueAndDeletedAtIsNull();

    @Query(value = """
            SELECT a FROM AgentEntity a
            WHERE a.deletedAt IS NULL
              AND (:search IS NULL OR :search = '' OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<AgentEntity> getPaging(Pageable pageable, @Param("search") String search);
}
