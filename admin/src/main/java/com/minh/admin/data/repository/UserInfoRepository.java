package com.minh.admin.data.repository;

import com.minh.admin.data.entity.UserInfoEntity;
import com.minh.admin.data.vo.projection.UserInfoProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserInfoRepository extends JpaRepository<UserInfoEntity, Long> {

    Optional<UserInfoEntity> findByUsernameAndActive(String username, boolean status);

    Optional<UserInfoEntity> findByCicAndActive(String cic, boolean status);

    Optional<UserInfoEntity> findByIdAndActive(Long id, boolean status);

    @Query(
            value = """
                    SELECT ui.id,
                           ui.username AS username,
                           ui.email AS email,
                           ui.full_name AS fullName,
                           ui.cic AS cic,
                           ui.status as status,
                           STRING_AGG(r.code, ',') AS roleStrs
                    FROM gakki.user_info ui
                    LEFT JOIN gakki.user_role ur ON ui.id = ur.user_id
                    LEFT JOIN gakki.roles r ON r.id = ur.role_id
                    WHERE (
                        UPPER(COALESCE(ui.full_name, '')) LIKE UPPER(CONCAT('%', :search, '%'))
                        OR UPPER(COALESCE(ui.cic, '')) LIKE UPPER(CONCAT('%', :search, '%'))
                    )
                    AND ui.active = TRUE
                    GROUP BY ui.id, ui.username, ui.email, ui.full_name, ui.cic, ui.status
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT ui.id)
                    FROM gakki.user_info ui
                    WHERE (
                        UPPER(COALESCE(ui.full_name, '')) LIKE UPPER(CONCAT('%', :search, '%'))
                        OR UPPER(COALESCE(ui.cic, '')) LIKE UPPER(CONCAT('%', :search, '%'))
                    )
                    AND ui.active = TRUE
                    """,
            nativeQuery = true
    )
    Page<UserInfoProjection> getPaging(Pageable pageable, @Param("search") String search);

}
