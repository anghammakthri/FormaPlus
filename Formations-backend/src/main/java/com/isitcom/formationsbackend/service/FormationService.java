package com.isitcom.formationsbackend.service;

import com.isitcom.formationsbackend.model.Formation;
import com.isitcom.formationsbackend.repository.FormationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class FormationService {
    @Autowired
    private FormationRepository formationRepository;
    private  final String UPLOAD_DIR = "uploads/formations/";
    public List<Formation> getAllFormations() {
        return formationRepository.findAll();
    }
    public Formation getFormationById(Long id){
        return formationRepository.findById(id).orElseThrow(()->new RuntimeException("Formation non trouvée avec l'ID : " + id));

    }
    public Formation createFormation(Formation formation){
        validateDates(formation);
        return formationRepository.save(formation);
    }
    public Formation updateFormation(Long id, Formation formationDetails) {
        Formation formation = getFormationById(id);

        formation.setTitre(formationDetails.getTitre());
        formation.setDescription(formationDetails.getDescription());
        formation.setDuree(formationDetails.getDuree());
        formation.setPrix(formationDetails.getPrix());
        formation.setPlacesDisponibles(formationDetails.getPlacesDisponibles());
        formation.setDateDebut(formationDetails.getDateDebut());
        formation.setDateFin(formationDetails.getDateFin());

        validateDates(formation);
        return formationRepository.save(formation);
    }
    public void deleteFormation(Long id) {
        Formation formation = getFormationById(id);
        formationRepository.delete(formation);
    }
    public String uploadImage(Long id, MultipartFile file) throws IOException {
        Formation formation = getFormationById(id);

        try {
            // Créer le dossier s'il n'existe pas
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("Dossier créé : " + uploadPath.toAbsolutePath());
            }

            // Vérifier que le fichier n'est pas vide
            if (file.isEmpty()) {
                throw new RuntimeException("Le fichier est vide");
            }

            // Générer un nom unique pour l'image
            String originalFilename = file.getOriginalFilename();
            String fileName = UUID.randomUUID().toString() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(fileName);

            System.out.println("Chemin du fichier : " + filePath.toAbsolutePath());

            // Sauvegarder le fichier avec gestion d'écrasement
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Fichier sauvegardé avec succès !");

            // Mettre à jour l'URL de l'image
            String imageUrl = "/uploads/formations/" + fileName;
            formation.setImageUrl(imageUrl);
            formationRepository.save(formation);

            System.out.println("URL enregistrée : " + imageUrl);

            return imageUrl;

        } catch (IOException e) {
            System.err.println("Erreur lors de l'upload : " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Erreur lors de l'upload de l'image : " + e.getMessage());
        }
    }
    private void validateDates(Formation formation){
        if(formation.getDateFin().isBefore((formation.getDateDebut()))){
            throw new RuntimeException("La date de fin doit être après la date de début");
        }
    }
    public List<Formation>searchByTitre(String titre){
        return formationRepository.findByTitreContainingIgnoreCase(titre);
    }

}
