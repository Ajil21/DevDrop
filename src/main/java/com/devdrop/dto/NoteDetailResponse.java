package com.devdrop.dto;

import com.devdrop.model.Note;

public class NoteDetailResponse extends NoteResponse {

    private boolean likedByCurrentUser;

    public static NoteDetailResponse from(Note note, String subjectName, int likeCount, boolean likedByCurrentUser) {
        NoteDetailResponse response = new NoteDetailResponse();
        response.setId(note.getId());
        response.setTitle(note.getTitle());
        response.setDescription(note.getDescription());
        response.setSubjectId(note.getSubjectId());
        response.setSubjectName(subjectName);
        response.setType(note.getType().name());
        response.setFileSizeKb(note.getFileSizeKb());
        response.setDownloadCount(note.getDownloadCount());
        response.setLikeCount(likeCount);
        response.setCreatedAt(note.getCreatedAt());
        response.setLikedByCurrentUser(likedByCurrentUser);
        return response;
    }

    public boolean isLikedByCurrentUser() {
        return likedByCurrentUser;
    }

    public void setLikedByCurrentUser(boolean likedByCurrentUser) {
        this.likedByCurrentUser = likedByCurrentUser;
    }
}
