package com.beprocess.ged.ged_cloud.service;

import com.beprocess.ged.ged_cloud.DTO.FileSystemItemDTO;
import com.beprocess.ged.ged_cloud.client.UserClient;
import com.beprocess.ged.ged_cloud.file.FileUtils;
import com.beprocess.ged.ged_cloud.model.Document;
import com.beprocess.ged.ged_cloud.model.Dossier;
import com.beprocess.ged.ged_cloud.repository.DocumentRepository;
import com.beprocess.ged.ged_cloud.repository.DossierRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileSystemService {

     private final DossierRepository dossierRepository ;
     private final DocumentRepository documentRepository ;
     private final UserClient userClient ;

    private Integer findUserConnected(Authentication  authentication ){
        String email = authentication.getName(); // fonctionne avec Jwt ou UsernamePasswordAuthenticationToken
        var userConnected = userClient.findByEmail(email);
        if (userConnected == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé avec l'email : " + email);
        }
        return userConnected.getId();
    }
    /**
     * Récupérer l'arborescence complète des dossiers et fichiers pour un utilisateur
     */
    @Transactional
    public List<FileSystemItemDTO>  getFileSystemTree(Authentication authentication ){
       Integer userId = findUserConnected(authentication);
      //Récupérer tous les dossiers racines de l'utilisateur
      List<Dossier>   rootFolders=dossierRepository.findByParentIsNullAndUserId(userId);

      // Convertir en DTOs
        return rootFolders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un dossier en DTO avec tous ses enfants (récursif)
     */

     private FileSystemItemDTO convertToDTO(Dossier dossier) {
         FileSystemItemDTO dto = new FileSystemItemDTO(
                 dossier.getId(),
                 dossier.getNom(),
                 dossier.getLevel(),
                 dossier.getPath(),
                 dossier.getDateModification()
         );
         // Ajouter les sous-dossiers
         for (Dossier sousDossier : dossier.getSousDossiers()) {
             dto.addChild(convertToDTO(sousDossier));
         }

         // Ajouter les documents
         for (Document document : dossier.getDocuments()) {

             String extension= document.getExtension();
             String filePreview = null;
             if(document.isImageExtension(extension)){
                 try{
                     byte[] imageBytes = FileUtils.readFileFromLocation(document.getFile());
                     String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                     filePreview = "data:" + document.getType() + ";base64," + base64Image;
                 }catch (Exception e){
                     log.error("Erreur lors de la lecture de l'image pour l'aperçu", e);
                 }
             }

             FileSystemItemDTO documentDTO = new FileSystemItemDTO(
                     document.getId(),
                     document.getNom(),
                     document.getPath(),
                     document.getType(),
                     document.getTaille(),
                     document.getDateModification()
             );
             documentDTO.setContent(filePreview);
             dto.addChild(documentDTO);
         }

         return dto;
     }

    /**
      * Crée un nouveau dossier
      */
     public Dossier createFolder(String nom , Integer parentId , Authentication authentication){
         Integer userId = findUserConnected(authentication);
       Dossier newFolder = new Dossier();
       newFolder.setNom(nom);
       newFolder.setUserId(userId);
       newFolder.setDateCreation(LocalDateTime.now());
       newFolder.setDateModification(LocalDateTime.now());
       if(parentId !=null) {
         Dossier parent =dossierRepository.findById(parentId)
                 .orElseThrow(() -> new RuntimeException("Dossier parent non trouvé"));
         newFolder.setParent(parent);
         newFolder.setPath(parent.getPath() + "/" + nom);
         newFolder.setLevel(parent.getLevel()+1);
       }else{
          newFolder.setPath(nom);
       }
       return dossierRepository.save(newFolder);
     }

    /**
     * Déplacerun dossier vers un nouveau parent
     */

    @Transactional
    public Dossier moveFolder(Integer folderId, Integer newParentId) {
        Dossier folder = dossierRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        Dossier oldParent = folder.getParent();

        if (newParentId != null) {
            Dossier newParent = dossierRepository.findById(newParentId)
                    .orElseThrow(() -> new RuntimeException("Nouveau dossier parent non trouvé"));

            // Vérifier que le nouveau parent n'est pas un descendant du dossier à déplacer
            if (isDescendant(newParent, folder)) {
                throw new RuntimeException("Impossible de déplacer un dossier vers son propre descendant");
            }

            if (oldParent != null) {
                oldParent.removeSousDossier(folder);
            }

            newParent.addSousDossier(folder);
        } else {
            // Déplacer vers la racine
            if (oldParent != null) {
                oldParent.removeSousDossier(folder);
            }
            folder.setParent(null);
        }

        // Mettre à jour le chemin du dossier et de tous ses descendants
        folder.updatePath();

        return dossierRepository.save(folder);
    }

    /**
     * Vérifie si un dossier est descendant d'un autre
     */
    private boolean isDescendant(Dossier possibleDescendant, Dossier ancestor) {
        Dossier current = possibleDescendant;
        while (current != null) {
            if (current.getId().equals(ancestor.getId())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    /**
     * Supprime un dossier et tout son contenu
     */
    @Transactional
    public void deleteFolder(Integer folderId) {
        Dossier folder = dossierRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        // La suppression en cascade s'occupera des sous-dossiers et documents
        dossierRepository.delete(folder);
    }

    /**
     * Crée un nouveau document dans un dossier
     */
    @Transactional
    public Document createDocument(Document document, Integer dossierId) {
        if (dossierId != null) {
            Dossier dossier = dossierRepository.findById(dossierId)
                    .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
            document.setDossier(dossier);
            document.updatePath();
        }

        return documentRepository.save(document);
    }

    /**
     * Déplace un document vers un nouveau dossier
     */
    @Transactional
    public Document moveDocument(Integer documentId, Integer newDossierId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));

        Dossier oldDossier = document.getDossier();

        if (newDossierId != null) {
            Dossier newDossier = dossierRepository.findById(newDossierId)
                    .orElseThrow(() -> new RuntimeException("Nouveau dossier non trouvé"));

            if (oldDossier != null) {
                oldDossier.removeDocument(document);
            }

            newDossier.addDocument(document);
        } else {
            // Déplacer vers la racine (pas de dossier)
            if (oldDossier != null) {
                oldDossier.removeDocument(document);
            }
            document.setDossier(null);
            document.setPath("");
        }

        return documentRepository.save(document);
    }

    /**
     * Supprime un document
     */
    @Transactional
    public void deleteDocument(Integer documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));

        documentRepository.delete(document);
    }

    /**
     * Recherche des dossiers et documents
     */
    @Transactional
    public Map<String, List<?>> search(String searchTerm, Integer userId) {
        List<Dossier> dossiers = dossierRepository.findByNomContainingAndUserId(searchTerm, userId);
        List<Document> documents = documentRepository.findByNomContainingAndUserId(searchTerm, userId);

        return Map.of(
                "dossiers", dossiers,
                "documents", documents
        );
    }

    /**
     * Calcule les statistiques du système de fichiers pour un utilisateur
     */
    @Transactional
    public Map<String, Object> getFileSystemStats(Integer userId) {
        List<Document> allDocuments = documentRepository.findByUserId(userId);

        long totalSize = allDocuments.stream()
                .mapToLong(Document::getTaille)
                .sum();

        int totalFiles = allDocuments.size();
        int totalFolders = dossierRepository.findByUserId(userId).size();

        return Map.of(
                "totalSize", totalSize,
                "totalFiles", totalFiles,
                "totalFolders", totalFolders
        );
    }

 }
