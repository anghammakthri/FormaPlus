package com.isitcom.formationsbackend.repository;

import com.isitcom.formationsbackend.model.Inscription;
import com.isitcom.formationsbackend.model.StatutInscription;
import jdk.dynalink.linker.LinkerServices;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription,Long> {
    List<Inscription> findByFormationId(Long formationId);
    List<Inscription> findByStatut(StatutInscription statut);
    List<Inscription>findByEmail(String email);
    Inscription getInscriptionById(Long id);
    List<Inscription>findByUsername(String email);

}
