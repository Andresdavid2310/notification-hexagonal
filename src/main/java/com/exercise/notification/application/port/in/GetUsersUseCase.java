package com.exercise.notification.application.port.in;

import com.exercise.notification.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface GetUsersUseCase {

    List<User> findAll();

    User findById(UUID userId);
}
