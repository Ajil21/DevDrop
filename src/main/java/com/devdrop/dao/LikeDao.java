package com.devdrop.dao;

public interface LikeDao {

    boolean exists(Long noteId, Long userId);

    void insert(Long noteId, Long userId);

    void delete(Long noteId, Long userId);

    int countByNoteId(Long noteId);

    String findMostLikedSubjectName();
}
