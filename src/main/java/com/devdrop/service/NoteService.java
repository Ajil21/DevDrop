package com.devdrop.service;

import com.devdrop.dao.LikeDao;
import com.devdrop.dao.NoteDao;
import com.devdrop.dto.NoteDetailResponse;
import com.devdrop.dto.NoteResponse;
import com.devdrop.dto.PagedResponse;
import com.devdrop.model.Note;
import com.devdrop.util.FileValidator;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
public class NoteService {

    private final NoteDao noteDao;
    private final LikeDao likeDao;
    private final SubjectService subjectService;
    private final FileStorageService fileStorageService;

    public NoteService(
            NoteDao noteDao,
            LikeDao likeDao,
            SubjectService subjectService,
            FileStorageService fileStorageService) {
        this.noteDao = noteDao;
        this.likeDao = likeDao;
        this.subjectService = subjectService;
        this.fileStorageService = fileStorageService;
    }

    public PagedResponse<NoteResponse> search(String search, Long subjectId, String type, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? Math.min(size, 50) : 10;
        int offset = safePage * safeSize;

        List<Note> notes = noteDao.findApproved(search, subjectId, type, safeSize, offset);
        long total = noteDao.countApproved(search, subjectId, type);

        List<NoteResponse> content = notes.stream()
                .map(note -> toNoteResponse(note))
                .toList();

        return new PagedResponse<>(content, safePage, safeSize, total);
    }

    public NoteDetailResponse getById(Long id, Long currentUserId) {
        Note note = noteDao.findApprovedById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        int likeCount = likeDao.countByNoteId(id);
        boolean liked = currentUserId != null && likeDao.exists(id, currentUserId);
        String subjectName = subjectService.getSubjectName(note.getSubjectId());

        return NoteDetailResponse.from(note, subjectName, likeCount, liked);
    }

    public NoteResponse upload(
            String title,
            String description,
            Long subjectId,
            String type,
            MultipartFile file,
            Long uploaderId) {
        FileValidator.validatePdf(file);
        subjectService.ensureSubjectExists(subjectId);

        Note.NoteType noteType;
        try {
            noteType = Note.NoteType.valueOf(type.toUpperCase());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid note type");
        }

        try {
            String storedPath = fileStorageService.store(file);
            int fileSizeKb = (int) Math.ceil(file.getSize() / 1024.0);

            Note note = new Note();
            note.setTitle(title);
            note.setDescription(description);
            note.setSubjectId(subjectId);
            note.setType(noteType);
            note.setFileUrl(storedPath);
            note.setFileSizeKb(fileSizeKb);
            note.setUploaderId(uploaderId);
            note.setStatus(Note.NoteStatus.APPROVED);
            note.setDownloadCount(0);

            Long id = noteDao.insert(note);
            note.setId(id);

            return toNoteResponse(note);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store file");
        }
    }

    public Resource download(Long id) {
        Note note = noteDao.findApprovedById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        noteDao.incrementDownloadCount(id);

        try {
            return fileStorageService.loadAsResource(note.getFileUrl());
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found");
        }
    }

    public String getDownloadFilename(Long id) {
        Note note = noteDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
        String safeTitle = note.getTitle().replaceAll("[^a-zA-Z0-9-_]", "_");
        return safeTitle + ".pdf";
    }

    public void like(Long noteId, Long userId) {
        ensureApprovedNote(noteId);
        if (!likeDao.exists(noteId, userId)) {
            likeDao.insert(noteId, userId);
        }
    }

    public void unlike(Long noteId, Long userId) {
        ensureApprovedNote(noteId);
        likeDao.delete(noteId, userId);
    }

    private void ensureApprovedNote(Long noteId) {
        noteDao.findApprovedById(noteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    private NoteResponse toNoteResponse(Note note) {
        int likeCount = likeDao.countByNoteId(note.getId());
        String subjectName = subjectService.getSubjectName(note.getSubjectId());
        return NoteResponse.from(note, subjectName, likeCount);
    }
}
