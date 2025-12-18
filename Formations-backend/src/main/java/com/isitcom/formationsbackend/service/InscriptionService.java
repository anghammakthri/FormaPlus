package com.isitcom.formationsbackend.service;

import com.isitcom.formationsbackend.model.Formation;
import com.isitcom.formationsbackend.model.Inscription;
import com.isitcom.formationsbackend.model.StatutInscription;
import com.isitcom.formationsbackend.repository.InscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class InscriptionService {
    @Autowired
    private InscriptionRepository inscriptionRepository;
    @Autowired
    private FormationService formationService;
    public List<Inscription> getAllInscription(){
        return inscriptionRepository.findAll();
    }
    public Inscription getInscriptionById(Long id) {
        Inscription i = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));

        if (i.getDateInscription() == null) {
            i.setDateInscription(LocalDate.now());
        }

        return i;
    }

    public Inscription createInscription(Inscription inscription){
        Formation formation = formationService.getFormationById(inscription.getFormation().getId());
        LocalDate today = LocalDate.now();
        if (formation.getDateDebut().isBefore(today)) {
            throw new RuntimeException("Impossible de s'inscrire à une formation déjà commencée. Date de début : "
                    + formation.getDateDebut());
        }
        if (formation.getDateFin().isBefore(today)) {
            throw new RuntimeException("Impossible de s'inscrire à une formation terminée. Date de fin : "
                    + formation.getDateFin());
        }
        if (formation.getPlacesDisponibles() == null || formation.getPlacesDisponibles() <= 0){
            throw new RuntimeException("Aucune place disponible pour cette formation");
        }
        formation.setPlacesDisponibles(formation.getPlacesDisponibles() - 1);
        formationService.updateFormation(formation.getId(), formation);
        inscription.setFormation(formation);

        return inscriptionRepository.save(inscription);
    }
    public Inscription updateInscription(Long id,Inscription inscriptionDetails){
        Inscription inscription=getInscriptionById(id);
        inscription.setNomStagiaire(inscriptionDetails.getNomStagiaire());
        inscription.setPrenomStagiaire(inscriptionDetails.getPrenomStagiaire());
        inscription.setEmail(inscriptionDetails.getEmail());
        inscription.setTelephone(inscriptionDetails.getTelephone());
        inscription.setStatut(inscriptionDetails.getStatut());
        return inscriptionRepository.save(inscription);
    }
    public void deleteInscription(Long id){
        Inscription inscription =getInscriptionById(id);
        Formation formation=inscription.getFormation();
        formation.setPlacesDisponibles(formation.getPlacesDisponibles()+1);
        formationService.updateFormation(formation.getId(),formation);
        inscriptionRepository.delete(inscription);
    }
    public Inscription changerStatut(Long id , StatutInscription statut){
        Inscription inscription=getInscriptionById(id);
        inscription.setStatut(statut);
        return inscriptionRepository.save(inscription);
    }
    public List<Inscription>getInscriptionsByFormation(Long formationId){
        return inscriptionRepository.findByFormationId(formationId);
    }
    //  NOUVELLE MÉTHODE : Vérifier si on peut s'inscrire à une formation
    public boolean canInscribeToFormation(Long formationId) {
        Formation formation = formationService.getFormationById(formationId);
        LocalDate today = LocalDate.now();

        return !formation.getDateDebut().isBefore(today)
                && formation.getPlacesDisponibles() > 0;
    }
    public List<Inscription> getInscriptionsByUsername(String username) {
        return inscriptionRepository.findByUsername(username);
    }





}
