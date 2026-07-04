package com.devdrop.service;

import com.devdrop.dao.SubjectDao;
import com.devdrop.dto.SubjectRequest;
import com.devdrop.dto.SubjectResponse;
import com.devdrop.model.Subject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectDao subjectDao;

    public SubjectService(SubjectDao subjectDao) {
        this.subjectDao = subjectDao;
    }

    public List<SubjectResponse> getAll() {
        return subjectDao.findAll().stream().map(SubjectResponse::from).toList();
    }

    public SubjectResponse create(SubjectRequest request) {
        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setCode(request.getCode());
        subject.setSemester(request.getSemester());
        Long id = subjectDao.insert(subject);
        subject.setId(id);
        return SubjectResponse.from(subject);
    }

    public String getSubjectName(Long subjectId) {
        return subjectDao.findById(subjectId)
                .map(Subject::getName)
                .orElse("Unknown");
    }

    public void ensureSubjectExists(Long subjectId) {
        subjectDao.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subject"));
    }
}
