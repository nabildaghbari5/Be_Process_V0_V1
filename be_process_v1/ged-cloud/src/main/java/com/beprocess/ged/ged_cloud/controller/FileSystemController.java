package com.beprocess.ged.ged_cloud.controller;

import com.beprocess.ged.ged_cloud.DTO.FileSystemItemDTO;
import com.beprocess.ged.ged_cloud.model.Document;
import com.beprocess.ged.ged_cloud.model.Dossier;
import com.beprocess.ged.ged_cloud.service.FileSystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ged-cloud/api/v1/filesystem")
@RequiredArgsConstructor
public class FileSystemController {

     private final FileSystemService fileSystemService ;

    /**
     * Récupère l'arborescence complète des dossiers et fichiers
     */
    @GetMapping("/tree")
    public ResponseEntity<List<FileSystemItemDTO>> getFileSystemTree(Authentication userConnected ) {
        return ResponseEntity.ok(fileSystemService.getFileSystemTree(userConnected));
    }

    /**
     * Crée un nouveau dossier
     */
    @PostMapping("/folders")
    public ResponseEntity<Dossier> createFolder(
            @RequestParam String nom,
            @RequestParam(required = false) Integer parentId,
            Authentication authentication ) {
        return ResponseEntity.ok(fileSystemService.createFolder(nom, parentId, authentication));
    }

    /**
     * Déplace un dossier
     */
    @PutMapping("/folders/{folderId}/move")
    public ResponseEntity<Dossier> moveFolder(
            @PathVariable Integer folderId,
            @RequestParam(required = false) Integer newParentId) {
        return ResponseEntity.ok(fileSystemService.moveFolder(folderId, newParentId));
    }

    /**
     * Supprime un dossier
     */
    @DeleteMapping("/folders/{folderId}")
    public ResponseEntity<Void> deleteFolder(@PathVariable Integer folderId) {
        fileSystemService.deleteFolder(folderId);
        return ResponseEntity.ok().build();
    }

    /**
     * Télécharge un fichier dans un dossier
     */
    @PostMapping("/documents")
    public ResponseEntity<Document> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Integer dossierId,
            @RequestParam Integer userId) throws IOException {

        Document document = new Document();
        document.setNom(file.getOriginalFilename());
        document.setType(file.getContentType());
        document.setTaille(file.getSize());
        document.setUserId(userId);
        document.setFile(new String(file.getBytes())); // Pour les fichiers texte
        // Pour les fichiers binaires, vous devriez stocker le chemin ou utiliser un service de stockage

        return ResponseEntity.ok(fileSystemService.createDocument(document, dossierId));
    }

    /**
     * Déplace un document
     */
    @PutMapping("/documents/{documentId}/move")
    public ResponseEntity<Document> moveDocument(
            @PathVariable Integer documentId,
            @RequestParam(required = false) Integer newDossierId) {
        return ResponseEntity.ok(fileSystemService.moveDocument(documentId, newDossierId));
    }

    /**
     * Supprime un document
     */
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Integer documentId) {
        fileSystemService.deleteDocument(documentId);
        return ResponseEntity.ok().build();
    }

    /**
     * Recherche des dossiers et documents
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, List<?>>> search(
            @RequestParam String searchTerm,
            @RequestParam Integer userId) {
        return ResponseEntity.ok(fileSystemService.search(searchTerm, userId));
    }

    /**
     * Récupère les statistiques du système de fichiers
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getFileSystemStats(
            @RequestParam Integer userId) {
        return ResponseEntity.ok(fileSystemService.getFileSystemStats(userId));
    }

 }
