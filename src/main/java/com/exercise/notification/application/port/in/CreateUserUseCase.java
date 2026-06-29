package com.exercise.notification.application.port.in;

import com.exercise.notification.domain.model.User;

public interface CreateUserUseCase {

    User create(String name);
}
