package com.exercise.notification.infrastructure.adapter.out.persistence;

import com.exercise.notification.application.port.out.UserRepositoryPort;
import com.exercise.notification.domain.model.User;
import com.exercise.notification.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import com.exercise.notification.infrastructure.adapter.out.persistence.repository.SpringDataUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        return UserPersistenceMapper.toDomain(
                repository.save(UserPersistenceMapper.toEntity(user))
        );
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return repository.findById(userId)
                .map(UserPersistenceMapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(UserPersistenceMapper::toDomain)
                .toList();
    }
}
