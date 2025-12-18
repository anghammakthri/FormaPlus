package com.isitcom.formationsbackend.repository;

import com.isitcom.formationsbackend.model.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormationRepository extends JpaRepository<Formation,Long> {
    List<Formation> findByTitreContainingIgnoreCase(String titre);
    List<Formation> findByPlacesDisponiblesGreaterThan(Integer places);
    List<Formation> findByPrixLessThanEqual(Double prix);
}
