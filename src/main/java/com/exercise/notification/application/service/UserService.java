package com.exercise.notification.application.service;

import com.exercise.notification.application.port.in.CreateUserUseCase;
import com.exercise.notification.application.port.in.GetUsersUseCase;
import com.exercise.notification.application.port.out.UserRepositoryPort;
import com.exercise.notification.domain.exception.UserNotFoundException;
import com.exercise.notification.domain.model.User;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class UserService implements CreateUserUseCase, GetUsersUseCase {

    private final UserRepositoryPort userRepository;
    private final Clock clock;

    public UserService(UserRepositoryPort userRepository, Clock clock) {
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Override
    public User create(String name) {
        return userRepository.save(User.create(name, clock.instant()));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
