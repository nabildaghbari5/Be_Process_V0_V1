package com.beprocess.form.formio.service;
import com.beprocess.form.formio.model.FormSubmission;
import com.beprocess.form.formio.repository.FormSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public FormSubmission updateForm(String id, FormSubmission submission) {
      FormSubmission formSubmission =    repository.findById(id)
              .orElseThrow(()-> new IllegalArgumentException("Form not found by id" +id));
      formSubmission.setName(submission.getName());
      formSubmission.setDescription(submission.getDescription());
      formSubmission.setComponents(submission.getComponents());
     return repository.save(formSubmission);
    }
    public Page<FormSubmission> findAllPage(Pageable pageable) {
    Pageable sortedPage = PageRequest.of(pageable.getPageNumber() ,pageable.getPageSize() , Sort.by(Sort.Direction.DESC , "id"));
    return repository.findAll(sortedPage) ;
    }

    public void delete(String id) {
      if(!repository.existsById(id)) {
        throw new IllegalArgumentException("Form not found by id" + id) ;
      }
      repository.deleteById(id);
    }


    public FormSubmission findById(String id) {
      FormSubmission formSubmission = repository.findById(id)
              .orElseThrow(()-> new IllegalArgumentException("Form not found by id "+ id));
      return formSubmission ;
    }
}