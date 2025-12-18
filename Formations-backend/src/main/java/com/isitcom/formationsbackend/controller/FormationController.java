package com.isitcom.formationsbackend.controller;

import com.isitcom.formationsbackend.model.Formation;
import com.isitcom.formationsbackend.model.Inscription;
import com.isitcom.formationsbackend.service.FormationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/formations")
@CrossOrigin(origins = "http://localhost:4200")
public class FormationController {
    @Autowired
    private FormationService formationService;
    @GetMapping
    public ResponseEntity<List<Formation>> getAllFormations(){
        List<Formation> formations=formationService.getAllFormations();
        return ResponseEntity.ok(formations);
    }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Formation>createFormation(@Valid @RequestBody Formation formation){
        Formation newFormation= formationService.createFormation(formation);
        return ResponseEntity.status(HttpStatus.CREATED).body(newFormation);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Formation> updateFormation(@PathVariable Long id,@Valid @RequestBody Formation formation){
        Formation updatedFormation=formationService.updateFormation(id,formation);
        return ResponseEntity.ok(updatedFormation);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteFormation (@PathVariable Long id){
        formationService.deleteFormation(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/upload-image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = formationService.uploadImage(id, file);
            return ResponseEntity.ok(Map.of("imageUrl", imageUrl));


        } catch (IOException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'upload de l'image");
        }
    }


    @GetMapping("/search")
    public ResponseEntity<List<Formation>> searchFormations(@RequestParam String titre){
        List<Formation> formations=formationService.searchByTitre(titre);
        return ResponseEntity.ok(formations);
    }
    @GetMapping("/{id}")
    public Formation getById(@PathVariable Long id) {
        return formationService.getFormationById(id);
    }


}
