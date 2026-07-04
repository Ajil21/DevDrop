package com.devdrop.dao;

import com.devdrop.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDaoImpl implements UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, username, email, password_hash, role, status, created_at FROM users WHERE id = ?";
        List<User> users = jdbcTemplate.query(sql, RowMappers.USER_MAPPER, id);
        return users.stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, email, password_hash, role, status, created_at FROM users WHERE username = ?";
        List<User> users = jdbcTemplate.query(sql, RowMappers.USER_MAPPER, username);
        return users.stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, username, email, password_hash, role, status, created_at FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, RowMappers.USER_MAPPER, email);
        return users.stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    @Override
    public Long insert(User user) {
        String sql = "INSERT INTO users (username, email, password_hash, role, status) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getStatus().name());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, email, password_hash, role, status, created_at FROM users ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, RowMappers.USER_MAPPER);
    }

    @Override
    public void updateStatus(Long id, User.Status status) {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), id);
    }
}
