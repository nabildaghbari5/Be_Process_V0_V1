package com.beprocess.form.formio.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@Getter
@Setter
@Document(collection = "formSubmissions")
public class FormSubmission {
    @Id
    private String id;
    private String name;
    private String description;
    private List<Map<String , Object>> components; // Pour stocker les champs dynamiques d'un formulaire
}
