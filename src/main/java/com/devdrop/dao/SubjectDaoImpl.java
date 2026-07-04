package com.devdrop.dao;

import com.devdrop.model.Subject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class SubjectDaoImpl implements SubjectDao {

    private final JdbcTemplate jdbcTemplate;

    public SubjectDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Subject> findAll() {
        String sql = "SELECT id, name, code, semester FROM subjects ORDER BY name";
        return jdbcTemplate.query(sql, RowMappers.SUBJECT_MAPPER);
    }

    @Override
    public Optional<Subject> findById(Long id) {
        String sql = "SELECT id, name, code, semester FROM subjects WHERE id = ?";
        List<Subject> subjects = jdbcTemplate.query(sql, RowMappers.SUBJECT_MAPPER, id);
        return subjects.stream().findFirst();
    }

    @Override
    public Long insert(Subject subject) {
        String sql = "INSERT INTO subjects (name, code, semester) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, subject.getName());
            ps.setString(2, subject.getCode());
            if (subject.getSemester() != null) {
                ps.setInt(3, subject.getSemester());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }
}
