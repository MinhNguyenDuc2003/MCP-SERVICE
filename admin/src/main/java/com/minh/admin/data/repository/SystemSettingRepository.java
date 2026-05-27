package com.minh.admin.data.repository;

import com.minh.admin.data.entity.SystemSettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SystemSettingRepository extends JpaRepository<SystemSettingEntity, UUID> {
}
