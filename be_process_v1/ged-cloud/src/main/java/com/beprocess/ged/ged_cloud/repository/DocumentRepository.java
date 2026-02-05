package com.beprocess.ged.ged_cloud.repository;

import com.beprocess.ged.ged_cloud.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document , Integer> {
    // Trouver tous les documents d'un utilisateur
    List<Document> findByUserId(Integer userId);

    // Trouver les documents par type
    List<Document> findByTypeAndUserId(String type, Integer userId);

    // Recherche de documents par nom (contenant la chaîne de recherche)
    List<Document> findByNomContainingAndUserId(String searchTerm, Integer userId);

    // Vérifier si un document avec ce nom existe déjà dans le même dossier
    boolean existsByNomAndDossierIdAndUserId(String nom, Integer dossierId, Integer userId);
}
