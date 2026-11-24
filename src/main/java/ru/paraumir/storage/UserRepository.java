package ru.paraumir.storage;

import ru.paraumir.model.User;

public interface UserRepository {

    User findCurrentUser();

    void save(User user);
}