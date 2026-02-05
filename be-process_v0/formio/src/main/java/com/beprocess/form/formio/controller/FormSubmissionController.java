package com.beprocess.form.formio.controller;

import com.beprocess.form.formio.model.FormSubmission;
import com.beprocess.form.formio.service.FormSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/formio/api/v1")
public class FormSubmissionController {
    @Autowired
    private FormSubmissionService service;


    @GetMapping
    public List<FormSubmission> getAllSubmissions() {
        return service.getAllSubmissions();
    }

    @PostMapping
    public FormSubmission createSubmission(@RequestBody FormSubmission submission) {
        return service.saveSubmission(submission);
    }

}
