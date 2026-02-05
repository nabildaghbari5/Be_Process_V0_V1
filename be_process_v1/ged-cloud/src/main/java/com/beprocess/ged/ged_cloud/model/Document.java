package com.beprocess.ged.ged_cloud.model;

import com.beprocess.ged.ged_cloud.service.FileSystemItem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Entity
@Table(name = "documents")
public class Document implements FileSystemItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nom;

    private String type;

    private Long taille;

    private LocalDateTime dateUpload;

    private LocalDateTime dateModification;

    private String lienPartage;  // URL pour le partage

    @Enumerated(EnumType.STRING)
    private Permissions permissions; // Indique si c'est en lecture seule

    private String file;

    private Integer userId;

    // Chemin complet du document (pour la cohérence avec l'interface)
    private String path;

    // Relation avec le dossier parent
    @ManyToOne
    @JoinColumn(name = "dossier_id")
    private Dossier dossier;

    // Constructeurs
    public Document() {
        this.dateUpload = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
    }

    // Méthodes de l'interface FileSystemItem
    @Override
    public boolean isFolder() {
        return false;
    }

    // Méthode pour mettre à jour le chemin complet
    public void updatePath() {
        if (dossier != null) {
            this.path = dossier.getPath();
        } else {
            this.path = "";
        }
    }

    // Méthode pour obtenir l'extension des images
    public boolean isImageExtension(String ext) {
        return List.of("png", "jpg", "jpeg", "gif", "bmp").contains(ext.toLowerCase());
    }

    // Méthode pour obtenir l'extension du fichier
    public String getExtension() {
        int lastDotIndex = nom.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return nom.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }
}