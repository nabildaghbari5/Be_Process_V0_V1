package com.beprocess.form.formio.service;
import com.beprocess.form.formio.model.FormSubmission;
import com.beprocess.form.formio.repository.FormSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FormSubmissionService {

    @Autowired
    private FormSubmissionRepository repository;

    public List<FormSubmission> getAllSubmissions() {
        return repository.findAll();
    }

    public FormSubmission saveSubmission(FormSubmission submission) {
        return repository.save(submission);
    }
}