package com.minh.admin.data.repository;

import com.minh.admin.data.entity.UserTokenQuotaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserTokenQuotaRepository extends JpaRepository<UserTokenQuotaEntity, UUID> {

    Optional<UserTokenQuotaEntity> findByUserId(String userId);
}
