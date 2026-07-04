package com.devdrop.dao;

import com.devdrop.model.Subject;

import java.util.List;
import java.util.Optional;

public interface SubjectDao {

    List<Subject> findAll();

    Optional<Subject> findById(Long id);

    Long insert(Subject subject);
}
