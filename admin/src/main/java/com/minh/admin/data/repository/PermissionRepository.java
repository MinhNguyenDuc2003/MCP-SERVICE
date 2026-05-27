package com.minh.admin.data.repository;

import com.minh.admin.data.entity.PermissionEntity;
import com.minh.admin.data.vo.projection.PermissionProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {

    @Query(value = """
                SELECT 
                    p.id        AS id,
                    p.code      AS code,
                    p.name      AS name,
                    p.description AS description
                FROM mcp_project.permissions p
                INNER JOIN mcp_project.role_permission rp ON p.id = rp.permission_id
                INNER JOIN mcp_project.roles r ON r.id = rp.role_id
                INNER JOIN mcp_project.user_role ur ON ur.role_id = r.id
                INNER JOIN mcp_project.user_info ui ON ui.id = ur.user_id
                WHERE ui.id = :id
            """, nativeQuery = true)
    List<PermissionProjection> getAllPermissionByUserId(@Param("id") Long id);


    List<PermissionEntity> findAllByIdIn(List<Long> permissionIds);

}
