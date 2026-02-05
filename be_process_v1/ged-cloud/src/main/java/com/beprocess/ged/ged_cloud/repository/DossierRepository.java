package com.beprocess.ged.ged_cloud.repository;

import com.beprocess.ged.ged_cloud.model.Dossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DossierRepository extends JpaRepository<Dossier, Integer> {
    // Trouver tous les dossiers racines (sans parent) pour un utilisateur
    List<Dossier> findByParentIsNullAndUserId(Integer userId);

    // Trouver tous les dossiers d'un utilisateur
    List<Dossier> findByUserId(Integer userId);

    // Trouver les sous-dossiers d'un dossier
    List<Dossier> findByParentId(Integer parentId);

    // Trouver un dossier par son chemin
    Dossier findByPathAndUserId(String path, Integer userId);

    // Recherche de dossiers par nom (contenant la chaîne de recherche)
    List<Dossier> findByNomContainingAndUserId(String searchTerm, Integer userId);

    // Vérifier si un dossier avec ce nom existe déjà au même niveau
    boolean existsByNomAndParentIdAndUserId(String nom, Integer parentId, Integer userId);

}
