package com.exercise.notification.infrastructure.adapter.out.persistence.mapper;

import com.exercise.notification.domain.model.User;
import com.exercise.notification.infrastructure.adapter.out.persistence.entity.UserJpaEntity;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(user.getId(), user.getName(), user.getCreatedAt());
    }

    public static User toDomain(UserJpaEntity entity) {
        return new User(entity.getId(), entity.getName(), entity.getCreatedAt());
    }
}
