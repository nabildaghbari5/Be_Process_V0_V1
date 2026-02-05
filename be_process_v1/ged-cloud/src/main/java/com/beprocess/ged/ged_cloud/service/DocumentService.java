package com.beprocess.ged.ged_cloud.service;

import com.beprocess.ged.ged_cloud.client.UserClient;
import com.beprocess.ged.ged_cloud.file.FileStorageService;
import com.beprocess.ged.ged_cloud.file.FileUtils;
import com.beprocess.ged.ged_cloud.model.Document;
import com.beprocess.ged.ged_cloud.DTO.DocumentDTO;
import com.beprocess.ged.ged_cloud.model.Dossier;
import com.beprocess.ged.ged_cloud.model.Permissions;
import com.beprocess.ged.ged_cloud.repository.DocumentRepository;
import com.beprocess.ged.ged_cloud.repository.DossierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.UrlResource;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository ;
    private final DossierRepository dossierRepository ;
    private final FileStorageService fileStorageService;
    private final UserClient userClient ;


    public List<DocumentDTO> uploadDocument(List<MultipartFile> documents, Authentication authentication, Integer parentId) {
        if (documents == null || documents.isEmpty()) {
            throw new IllegalArgumentException("Aucun fichier à uploader.");
        }
        // Extraire l'email d'une manière générique
        String email = authentication.getName(); // fonctionne avec Jwt ou UsernamePasswordAuthenticationToken


        var userConnected = userClient.findByEmail(email);
        if (userConnected == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé avec l'id " + email);
        }

        Dossier parent = dossierRepository.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Dossier non trouvé avec l'id " + parentId));

        List<DocumentDTO> savedDocumentDTOs = new ArrayList<>();

        for (MultipartFile file : documents) {
            try {
                String storedPath = fileStorageService.saveFile(file, userConnected.getEmail(), "documents"); // chemin structuré

                Document document = new Document();
                document.setNom(file.getOriginalFilename());
                document.setType(file.getContentType());
                document.setTaille(file.getSize());
                document.setDateUpload(LocalDateTime.now());
                document.setDateModification(LocalDateTime.now());
                document.setFile(storedPath);
                document.setPath(storedPath);
                document.setPermissions(Permissions.LECTURE); // ou autre logique selon tes besoins
                document.setUserId(userConnected.getId());
                document.setDossier(parent);

                Document saved = documentRepository.save(document);
                savedDocumentDTOs.add(mapToDocumentDtoResponse(saved));

            } catch (Exception e) {
                log.error("Erreur lors de l'upload du fichier : {}", file.getOriginalFilename(), e);
                // Continue l'upload des autres fichiers sans tout casser
            }
        }

        return savedDocumentDTOs;
    }




    private DocumentDTO mapToDocumentDtoResponse(Document document) {
        String  filePath = document.getFile();
        String extension = document.getExtension();
        // URL  relative pour Angular
        String fileUrl = "/ged-cloud/api/v1/document/download/" + document.getId();
        // Aperçu uniquement pour les images
        String filePreview = null;
        if(document.isImageExtension(extension)){
          try{
              byte[] imageBytes = FileUtils.readFileFromLocation(filePath);
              String base64Image = Base64.getEncoder().encodeToString(imageBytes);
              filePreview = "data:" + document.getType() + ";base64," + base64Image;
          }catch (Exception e){
              log.error("Erreur lors de la lecture de l'image pour l'aperçu", e);
          }
        }
    return DocumentDTO.builder()
           .id(document.getId())
           .nom(document.getNom())
            .type(document.getType())
            .taille(document.getTaille())
            .dateUpload(document.getDateUpload())
            .userId(document.getUserId())
            .fileUrl(fileUrl)
            .filePreview(filePreview)
           .build() ;
    }

    public DocumentDTO findById(Integer id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("file not found by id" + id));
        return mapToDocumentDtoResponse(document);
    }
    public Page<DocumentDTO> findAllPage(Pageable pageable) {
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber() , pageable.getPageSize() , Sort.by(Sort.Direction.DESC  , "id"));
        return documentRepository.findAll(sortedPage)
                .map(this::mapToDocumentDtoResponse); // lambda
    }

    public ResponseEntity<Resource> downloadDocument(Integer id) throws IOException {
       Document document =documentRepository.findById(id)
               .orElseThrow(()-> new IllegalArgumentException("Document not found by id" + id));
       Path filePath= Paths.get(document.getFile());
       Resource resource = new UrlResource(filePath.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getNom() + "\"")
                .body(resource);


    }
}
