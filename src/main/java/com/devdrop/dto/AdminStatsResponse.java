package com.devdrop.dto;

public class AdminStatsResponse {

    private long totalUsers;
    private long totalNotes;
    private long totalDownloads;
    private String mostLikedSubject;

    public AdminStatsResponse(long totalUsers, long totalNotes, long totalDownloads, String mostLikedSubject) {
        this.totalUsers = totalUsers;
        this.totalNotes = totalNotes;
        this.totalDownloads = totalDownloads;
        this.mostLikedSubject = mostLikedSubject;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalNotes() {
        return totalNotes;
    }

    public void setTotalNotes(long totalNotes) {
        this.totalNotes = totalNotes;
    }

    public long getTotalDownloads() {
        return totalDownloads;
    }

    public void setTotalDownloads(long totalDownloads) {
        this.totalDownloads = totalDownloads;
    }

    public String getMostLikedSubject() {
        return mostLikedSubject;
    }

    public void setMostLikedSubject(String mostLikedSubject) {
        this.mostLikedSubject = mostLikedSubject;
    }
}
