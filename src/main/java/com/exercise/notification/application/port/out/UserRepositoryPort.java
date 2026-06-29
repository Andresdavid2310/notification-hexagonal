package com.exercise.notification.application.port.out;

import com.exercise.notification.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID userId);

    List<User> findAll();
}
