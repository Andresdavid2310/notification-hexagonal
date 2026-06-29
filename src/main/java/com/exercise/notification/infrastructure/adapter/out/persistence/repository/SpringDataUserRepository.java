package com.exercise.notification.infrastructure.adapter.out.persistence.repository;

import com.exercise.notification.infrastructure.adapter.out.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, UUID> {

    List<UserJpaEntity> findAllByOrderByCreatedAtDesc();
}
