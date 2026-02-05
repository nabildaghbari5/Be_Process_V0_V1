package com.beprocess.ged.ged_cloud.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour représenter la structure hiérarchique des dossiers et fichiers
 * Utilisé pour l'API REST
 */

@Getter
@Setter
public class FileSystemItemDTO {
    private Integer id;
    private String name;
    private String path;
    private String type;
    private Long size;
    private String lastModified;
    private boolean isFolder;
    private String content;
    private int level ;
    private List<FileSystemItemDTO> children;

    public FileSystemItemDTO() {
        this.children = new ArrayList<>();
    }

    // Constructeur pour les dossiers
    public FileSystemItemDTO(Integer id, String name, int level , String path, LocalDateTime lastModified) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.type = "folder";
        this.size = null;
        this.level = level ;
        this.lastModified = lastModified.toString();
        this.isFolder = true;
        this.children = new ArrayList<>();
    }

    // Constructeur pour les fichiers
    public FileSystemItemDTO(Integer id, String name, String path, String type, Long size, LocalDateTime lastModified) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.type = type;
        this.size = size;
        this.lastModified = lastModified.toString();
        this.isFolder = false;
        this.children = new ArrayList<>();
    }

    // Méthode pour ajouter un enfant
    public void addChild(FileSystemItemDTO child) {
        this.children.add(child);
    }

}