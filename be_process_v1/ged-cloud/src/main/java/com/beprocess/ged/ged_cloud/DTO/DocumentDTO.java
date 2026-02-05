package com.beprocess.ged.ged_cloud.DTO;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentDTO {
    private Integer id;
    private String nom;
    private String type;
    private Long taille;
    private LocalDateTime dateUpload;
    private String lienPartage;  // URL pour le partage
    private boolean lectureSeule; // Indique si c'est en lecture seule
    private String fileUrl ;// Pour tous les types
    private String filePreview ;  // Pour images uniquement (base64 ou lien)
    private Integer userId;
}
