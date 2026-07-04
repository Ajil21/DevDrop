package com.devdrop.controller;

import com.devdrop.config.AuthUser;
import com.devdrop.dto.NoteDetailResponse;
import com.devdrop.dto.NoteResponse;
import com.devdrop.dto.PagedResponse;
import com.devdrop.service.NoteService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public PagedResponse<NoteResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return noteService.search(search, subjectId, type, page, size);
    }

    @GetMapping("/{id}")
    public NoteDetailResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser authUser) {
        Long userId = authUser != null ? authUser.getId() : null;
        return noteService.getById(id, userId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public NoteResponse upload(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam Long subjectId,
            @RequestParam(defaultValue = "NOTES") String type,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AuthUser authUser) {
        return noteService.upload(title, description, subjectId, type, file, authUser.getId());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Resource resource = noteService.download(id);
        String filename = noteService.getDownloadFilename(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/like")
    public void like(@PathVariable Long id, @AuthenticationPrincipal AuthUser authUser) {
        noteService.like(id, authUser.getId());
    }

    @DeleteMapping("/{id}/like")
    public void unlike(@PathVariable Long id, @AuthenticationPrincipal AuthUser authUser) {
        noteService.unlike(id, authUser.getId());
    }
}
