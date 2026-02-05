package com.beprocess.ged.ged_cloud.controller;


import com.beprocess.ged.ged_cloud.DTO.DocumentDTO;
import com.beprocess.ged.ged_cloud.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/ged-cloud/api/v1/document")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService documentService ;
    @PostMapping(value = "/upload/{parentId}" , consumes = "multipart/form-data")
    public ResponseEntity<List<DocumentDTO>> uploadDocument(
            Authentication userConnected ,
            @PathVariable Integer parentId ,
            @RequestPart(value="documents") List<MultipartFile> documents
            ){
         List<DocumentDTO> documentDTOs= documentService.uploadDocument(documents , userConnected , parentId);
         return ResponseEntity.ok(documentDTOs);
    }

   @GetMapping("/page")
   public ResponseEntity<Page<DocumentDTO>> findPage(
           @RequestParam(defaultValue = "10")  int pageSize ,
           @RequestParam(defaultValue = "0") int pageNumber
   ) {
     return ResponseEntity.ok(documentService.findAllPage(PageRequest.of(pageNumber,pageSize))) ;
    }

   @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> findById(@PathVariable Integer id){
     return  ResponseEntity.ok(documentService.findById(id));
   }


    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Integer id) throws IOException {
       return documentService.downloadDocument(id);
    }


}
