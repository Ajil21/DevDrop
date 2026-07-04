package com.devdrop.dao;

import com.devdrop.model.Note;
import com.devdrop.model.Subject;
import com.devdrop.model.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public final class RowMappers {

    private RowMappers() {
    }

    public static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        user.setStatus(User.Status.valueOf(rs.getString("status")));
        user.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return user;
    };

    public static final RowMapper<Subject> SUBJECT_MAPPER = (rs, rowNum) -> {
        Subject subject = new Subject();
        subject.setId(rs.getLong("id"));
        subject.setName(rs.getString("name"));
        subject.setCode(rs.getString("code"));
        int semester = rs.getInt("semester");
        subject.setSemester(rs.wasNull() ? null : semester);
        return subject;
    };

    public static final RowMapper<Note> NOTE_MAPPER = (rs, rowNum) -> {
        Note note = new Note();
        note.setId(rs.getLong("id"));
        note.setTitle(rs.getString("title"));
        note.setDescription(rs.getString("description"));
        note.setSubjectId(rs.getLong("subject_id"));
        note.setType(Note.NoteType.valueOf(rs.getString("type")));
        note.setFileUrl(rs.getString("file_url"));
        int fileSizeKb = rs.getInt("file_size_kb");
        note.setFileSizeKb(rs.wasNull() ? null : fileSizeKb);
        note.setUploaderId(rs.getLong("uploader_id"));
        note.setStatus(Note.NoteStatus.valueOf(rs.getString("status")));
        note.setDownloadCount(rs.getInt("download_count"));
        note.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return note;
    };

    private static java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
