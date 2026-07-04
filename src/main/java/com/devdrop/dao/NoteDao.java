package com.devdrop.dao;

import com.devdrop.model.Note;

import java.util.List;
import java.util.Optional;

public interface NoteDao {

    List<Note> findApproved(String search, Long subjectId, String type, int limit, int offset);

    long countApproved(String search, Long subjectId, String type);

    Optional<Note> findApprovedById(Long id);

    Optional<Note> findById(Long id);

    Long insert(Note note);

    void incrementDownloadCount(Long id);

    void updateStatus(Long id, Note.NoteStatus status);

    long countAll();

    long sumDownloadCounts();
}
