package com.devdrop.dao;

import com.devdrop.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Long insert(User user);

    List<User> findAll();

    void updateStatus(Long id, User.Status status);
}
