package com.beprocess.ged.ged_cloud.model;

import com.beprocess.ged.ged_cloud.service.FileSystemItem;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Dossier implements FileSystemItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nom;

    private String path;

    private LocalDateTime dateCreation;

    private LocalDateTime dateModification;

    private int level ;

    private Integer userId;

    // Relation avec le dossier parent
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonBackReference // Ignore cet attribut lors de la sérialisation (évite la boucle infinie)
    private Dossier parent;

    // Relation avec les sous-dossiers
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference //Sérialise cet attribut (parent → sous-dossiers)
    private List<Dossier> sousDossiers = new ArrayList<>();

    // Relation avec les documents contenus dans ce dossier
    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Document> documents = new ArrayList<>();

    // Méthodes pour gérer les sous-dossiers
    public void addSousDossier(Dossier sousDossier) {
        sousDossiers.add(sousDossier);
        sousDossier.setParent(this);
        this.dateModification = LocalDateTime.now();
    }

    public void removeSousDossier(Dossier sousDossier) {
        sousDossiers.remove(sousDossier);
        sousDossier.setParent(null);
        this.dateModification = LocalDateTime.now();
    }

    // Méthodes pour gérer les documents
    public void addDocument(Document document) {
        documents.add(document);
        document.setDossier(this);
        this.dateModification = LocalDateTime.now();
    }

    public void removeDocument(Document document) {
        documents.remove(document);
        document.setDossier(null);
        this.dateModification = LocalDateTime.now();
    }

    // Méthodes de l'interface FileSystemItem
    @Override
    public String getType() {
        return "folder";
    }

    @Override
    public Long getTaille() {
        // La taille d'un dossier est la somme des tailles de ses documents
        return documents.stream()
                .mapToLong(Document::getTaille)
                .sum();
    }

    @Override
    public boolean isFolder() {
        return true;
    }

    // Méthode utilitaire pour vérifier si le dossier a des enfants
    public boolean hasChildren() {
        return !sousDossiers.isEmpty() || !documents.isEmpty();
    }

    // Méthode pour mettre à jour le chemin complet
    public void updatePath() {
        if (parent == null) {
            this.path = this.nom;
        } else {
            this.path = parent.getPath() + "/" + this.nom;
        }

        // Mettre à jour récursivement les chemins des sous-dossiers
        for (Dossier sousDossier : sousDossiers) {
            sousDossier.updatePath();
        }
    }
}
