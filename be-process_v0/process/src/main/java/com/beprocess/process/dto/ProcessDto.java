package com.beprocess.process.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcessDto {
    private Integer id;
    private String name;
    private String description;
    private String status ;
    private LocalDate lastModifiedDate;
    private String bpmnDiagram;
}
