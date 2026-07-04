package com.devdrop.service;

import com.devdrop.dao.LikeDao;
import com.devdrop.dao.NoteDao;
import com.devdrop.dao.UserDao;
import com.devdrop.dto.AdminStatsResponse;
import com.devdrop.dto.AdminUserResponse;
import com.devdrop.model.Note;
import com.devdrop.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminService {

    private final UserDao userDao;
    private final NoteDao noteDao;
    private final LikeDao likeDao;
    private final FileStorageService fileStorageService;

    public AdminService(
            UserDao userDao,
            NoteDao noteDao,
            LikeDao likeDao,
            FileStorageService fileStorageService) {
        this.userDao = userDao;
        this.noteDao = noteDao;
        this.likeDao = likeDao;
        this.fileStorageService = fileStorageService;
    }

    public AdminStatsResponse getStats() {
        long totalUsers = userDao.findAll().size();
        long totalNotes = noteDao.countAll();
        long totalDownloads = noteDao.sumDownloadCounts();
        String mostLikedSubject = likeDao.findMostLikedSubjectName();
        if (mostLikedSubject == null) {
            mostLikedSubject = "N/A";
        }
        return new AdminStatsResponse(totalUsers, totalNotes, totalDownloads, mostLikedSubject);
    }

    public void deleteNote(Long id) {
        Note note = noteDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
        noteDao.updateStatus(id, Note.NoteStatus.DELETED);
        try {
            fileStorageService.delete(note.getFileUrl());
        } catch (Exception ignored) {
            // Status update is authoritative; file cleanup is best-effort.
        }
    }

    public List<AdminUserResponse> getAllUsers() {
        return userDao.findAll().stream().map(AdminUserResponse::from).toList();
    }

    public void banUser(Long id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() == User.Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot ban an admin");
        }
        userDao.updateStatus(id, User.Status.BANNED);
    }
}
