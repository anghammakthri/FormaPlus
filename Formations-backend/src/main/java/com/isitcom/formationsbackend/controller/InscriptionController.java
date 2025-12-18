package com.isitcom.formationsbackend.controller;

import com.isitcom.formationsbackend.model.Inscription;
import com.isitcom.formationsbackend.model.StatutInscription;
import com.isitcom.formationsbackend.service.InscriptionService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
@CrossOrigin(origins = "http://localhost:4200")
public class InscriptionController {
    @Autowired
    private InscriptionService inscriptionService;
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Inscription>> getAllInscriptions(){
        List<Inscription> inscription=inscriptionService.getAllInscription();
        return ResponseEntity.ok(inscription);
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Inscription> createInscription(@Valid @RequestBody Inscription inscription, Authentication auth) {
        inscription.setUsername(auth.getName());
        Inscription newInscription = inscriptionService.createInscription(inscription);
        return ResponseEntity.status(HttpStatus.CREATED).body(newInscription);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Inscription> updateInscription(@PathVariable Long id, @Valid @RequestBody Inscription inscription) {
        Inscription updatedInscription = inscriptionService.updateInscription(id, inscription);
        return ResponseEntity.ok(updatedInscription);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInscription(@PathVariable Long id) {
        inscriptionService.deleteInscription(id);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Inscription> changerStatut(@PathVariable Long id , @RequestParam StatutInscription statut){
        Inscription inscription=inscriptionService.changerStatut(id,statut);
        return ResponseEntity.ok(inscription);
    }
    @GetMapping("/formation/{formationId}")
    public ResponseEntity<List<Inscription>> getInscriptionsByFormation(@PathVariable Long formationId){
        List<Inscription>inscriptions=inscriptionService.getInscriptionsByFormation(formationId);
        return ResponseEntity.ok(inscriptions);
    }
    @GetMapping("/can-inscribe/{formationId}")
    public ResponseEntity<Boolean> canInscribe(@PathVariable Long formationId) {
        boolean canInscribe = inscriptionService.canInscribeToFormation(formationId);
        return ResponseEntity.ok(canInscribe);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Inscription> getInscriptionById(@PathVariable Long id) {
        Inscription i = inscriptionService.getInscriptionById(id);
        return ResponseEntity.ok(i);
    }
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Inscription>> getUserInscriptions(Authentication auth) {
        return ResponseEntity.ok(inscriptionService.getInscriptionsByUsername(auth.getName()));
    }









}
