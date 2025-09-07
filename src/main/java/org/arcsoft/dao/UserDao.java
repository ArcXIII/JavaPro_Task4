package org.arcsoft.dao;

import org.arcsoft.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    User create(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    boolean update(User user);

    boolean delete(Long id);
}

