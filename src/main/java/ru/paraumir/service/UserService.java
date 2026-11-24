package ru.paraumir.service;

import ru.paraumir.model.User;
import ru.paraumir.storage.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        return userRepository.findCurrentUser();
    }
}
