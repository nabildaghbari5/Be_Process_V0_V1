package com.beprocess.form.formio.repository;

import com.beprocess.form.formio.model.FormSubmission;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormSubmissionRepository extends MongoRepository<FormSubmission, String> {
    // Ajouter des méthodes personnalisées si nécessaire
}