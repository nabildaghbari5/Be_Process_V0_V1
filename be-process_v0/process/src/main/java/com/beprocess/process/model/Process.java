package com.beprocess.process.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Process {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      private Integer id;
      private String name;
      private String description;
      private String status ;
      @LastModifiedDate
      @Column(insertable = false)
      private LocalDate lastModifiedDate;
      @Lob// Utilisé pour les champs de grande taille
      @Column(columnDefinition = "LONGTEXT")
      private String bpmnDiagram;


}
