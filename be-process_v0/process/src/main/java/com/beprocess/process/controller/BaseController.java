package com.beprocess.process.controller;

import com.beprocess.process.service.BaseService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


public abstract class BaseController<DTO, ID , S extends BaseService<DTO,ID>> {

    protected final S service ;

    protected BaseController(S service) {
        this.service = service;
    }


    @PostMapping
    public ResponseEntity<DTO> create(@RequestBody DTO dto) {
        DTO createdEntity = this.service.create(dto);
        return ResponseEntity.status(201).body(createdEntity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DTO> update(@PathVariable ID id, @RequestBody DTO dto) throws RuntimeException {
        DTO updatedEntity = service.update(id, dto);
        return ResponseEntity.ok(updatedEntity);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DTO> findById(@PathVariable ID id) throws RuntimeException {
        DTO foundEntity = service.findById(id);
        return ResponseEntity.ok(foundEntity);
    }

    @GetMapping
    public ResponseEntity<List<DTO>> findAll() {
        List<DTO> entities = service.findAll();
        return ResponseEntity.ok(entities);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<DTO>> findPage(
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageNumber
      ) {
        Page<DTO> response = service.findPage(pageSize, pageNumber);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable ID id) throws RuntimeException {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deleteAll")
    public ResponseEntity<Void> deleteAll(@RequestBody List<DTO> dto){
     service.deleteAll(dto);
     return  ResponseEntity.noContent().build();
    }

}
