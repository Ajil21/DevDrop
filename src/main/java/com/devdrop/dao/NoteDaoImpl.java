package com.devdrop.dao;

import com.devdrop.model.Note;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NoteDaoImpl implements NoteDao {

    private static final String NOTE_COLUMNS =
            "id, title, description, subject_id, type, file_url, file_size_kb, uploader_id, status, download_count, created_at";

    private final JdbcTemplate jdbcTemplate;

    public NoteDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Note> findApproved(String search, Long subjectId, String type, int limit, int offset) {
        FilterQuery filterQuery = buildApprovedFilter(search, subjectId, type);
        String sql = "SELECT " + NOTE_COLUMNS + " FROM notes WHERE " + filterQuery.whereClause()
                + " ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Object> params = new ArrayList<>(filterQuery.params());
        params.add(limit);
        params.add(offset);
        return jdbcTemplate.query(sql, RowMappers.NOTE_MAPPER, params.toArray());
    }

    @Override
    public long countApproved(String search, Long subjectId, String type) {
        FilterQuery filterQuery = buildApprovedFilter(search, subjectId, type);
        String sql = "SELECT COUNT(*) FROM notes WHERE " + filterQuery.whereClause();
        Long count = jdbcTemplate.queryForObject(sql, Long.class, filterQuery.params().toArray());
        return count != null ? count : 0;
    }

    @Override
    public Optional<Note> findApprovedById(Long id) {
        String sql = "SELECT " + NOTE_COLUMNS + " FROM notes WHERE id = ? AND status = 'APPROVED'";
        List<Note> notes = jdbcTemplate.query(sql, RowMappers.NOTE_MAPPER, id);
        return notes.stream().findFirst();
    }

    @Override
    public Optional<Note> findById(Long id) {
        String sql = "SELECT " + NOTE_COLUMNS + " FROM notes WHERE id = ?";
        List<Note> notes = jdbcTemplate.query(sql, RowMappers.NOTE_MAPPER, id);
        return notes.stream().findFirst();
    }

    @Override
    public Long insert(Note note) {
        String sql = """
                INSERT INTO notes (title, description, subject_id, type, file_url, file_size_kb, uploader_id, status, download_count)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, note.getTitle());
            ps.setString(2, note.getDescription());
            ps.setLong(3, note.getSubjectId());
            ps.setString(4, note.getType().name());
            ps.setString(5, note.getFileUrl());
            if (note.getFileSizeKb() != null) {
                ps.setInt(6, note.getFileSizeKb());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            ps.setLong(7, note.getUploaderId());
            ps.setString(8, note.getStatus().name());
            ps.setInt(9, note.getDownloadCount() != null ? note.getDownloadCount() : 0);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    @Override
    public void incrementDownloadCount(Long id) {
        String sql = "UPDATE notes SET download_count = download_count + 1 WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public void updateStatus(Long id, Note.NoteStatus status) {
        String sql = "UPDATE notes SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), id);
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM notes WHERE status != 'DELETED'";
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0;
    }

    @Override
    public long sumDownloadCounts() {
        String sql = "SELECT COALESCE(SUM(download_count), 0) FROM notes WHERE status = 'APPROVED'";
        Long sum = jdbcTemplate.queryForObject(sql, Long.class);
        return sum != null ? sum : 0;
    }

    private FilterQuery buildApprovedFilter(String search, Long subjectId, String type) {
        StringBuilder where = new StringBuilder("status = 'APPROVED'");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            where.append(" AND (title LIKE ? OR description LIKE ?)");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (subjectId != null) {
            where.append(" AND subject_id = ?");
            params.add(subjectId);
        }
        if (type != null && !type.isBlank()) {
            where.append(" AND type = ?");
            params.add(type.trim().toUpperCase());
        }
        return new FilterQuery(where.toString(), params);
    }

    private record FilterQuery(String whereClause, List<Object> params) {
    }
}
