package com.devdrop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LikeDaoImpl implements LikeDao {

    private final JdbcTemplate jdbcTemplate;

    public LikeDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean exists(Long noteId, Long userId) {
        String sql = "SELECT COUNT(*) FROM likes WHERE note_id = ? AND user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, noteId, userId);
        return count != null && count > 0;
    }

    @Override
    public void insert(Long noteId, Long userId) {
        String sql = "INSERT INTO likes (note_id, user_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, noteId, userId);
    }

    @Override
    public void delete(Long noteId, Long userId) {
        String sql = "DELETE FROM likes WHERE note_id = ? AND user_id = ?";
        jdbcTemplate.update(sql, noteId, userId);
    }

    @Override
    public int countByNoteId(Long noteId) {
        String sql = "SELECT COUNT(*) FROM likes WHERE note_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, noteId);
        return count != null ? count : 0;
    }

    @Override
    public String findMostLikedSubjectName() {
        String sql = """
                SELECT s.name
                FROM subjects s
                JOIN notes n ON n.subject_id = s.id
                JOIN likes l ON l.note_id = n.id
                WHERE n.status = 'APPROVED'
                GROUP BY s.id, s.name
                ORDER BY COUNT(l.id) DESC
                LIMIT 1
                """;
        return jdbcTemplate.query(sql, rs -> rs.next() ? rs.getString("name") : null);
    }
}
