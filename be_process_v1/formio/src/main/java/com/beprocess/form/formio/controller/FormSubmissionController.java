package com.beprocess.form.formio.controller;

import com.beprocess.form.formio.model.FormSubmission;
import com.beprocess.form.formio.service.FormSubmissionService;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/formio/api/v1")
public class FormSubmissionController {
    @Autowired
    private FormSubmissionService service;


    @GetMapping
    public List<FormSubmission> getAllSubmissions(
    ) {
        return service.getAllSubmissions();
    }

    @GetMapping("/{id}")
    public FormSubmission findById(@PathVariable String id){
     return  service.findById(id);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<FormSubmission>> findPage(
      @RequestParam(defaultValue = "10")  int pageSize ,
      @RequestParam(defaultValue = "0") int pageNumber
    ) {
    return ResponseEntity.ok(this.service.findAllPage(PageRequest.of(pageNumber, pageSize)));
    }

    @PostMapping
    public FormSubmission createSubmission(@RequestBody FormSubmission submission) {
        return service.saveSubmission(submission);
    }

    @PutMapping("/{id}")
    public FormSubmission updateForm(@PathVariable String id , @RequestBody FormSubmission submission){
      return  service.updateForm(id , submission);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delte(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
