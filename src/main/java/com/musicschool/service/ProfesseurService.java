package com.musicschool.service;

import com.musicschool.entity.Professeur;
import com.musicschool.exception.ResourceNotFoundException;
import com.musicschool.repository.ProfesseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfesseurService {

    private final ProfesseurRepository professeurRepository;

    // CRUD - Create
    @Transactional
    public Professeur createProfesseur(Professeur professeur) {
        validateProfesseur(professeur);
        return professeurRepository.save(professeur);
    }

    // CRUD - Read All
    public List<Professeur> getAllProfesseurs() {
        return professeurRepository.findAll();
    }

    // CRUD - Read One
    public Professeur getProfesseurById(Long id) {
        return professeurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professeur non trouvé avec l'id: " + id));
    }

    // CRUD - Update
    @Transactional
    public Professeur updateProfesseur(Long id, Professeur professeurDetails) {
        Professeur professeur = getProfesseurById(id);
        professeur.setNom(professeurDetails.getNom());
        professeur.setPrenom(professeurDetails.getPrenom());
        professeur.setSpecialite(professeurDetails.getSpecialite());
        professeur.setEmail(professeurDetails.getEmail());
        professeur.setTelephone(professeurDetails.getTelephone());
        professeur.setDisponible(professeurDetails.getDisponible());
        professeur.setTarifHoraire(professeurDetails.getTarifHoraire());
        professeur.setBio(professeurDetails.getBio());

        return professeurRepository.save(professeur);
    }

    // CRUD - Delete
    @Transactional
    public void deleteProfesseur(Long id) {
        Professeur professeur = getProfesseurById(id);
        professeurRepository.delete(professeur);
    }

    // Filtrage par spécialité
    public List<Professeur> filterBySpecialite(String specialite) {
        if (specialite != null && !specialite.isEmpty()) {
            return professeurRepository.findBySpecialite(specialite);
        }
        return professeurRepository.findAll();
    }

    // Recherche de professeurs disponibles par spécialité
    public List<Professeur> findAvailableBySpecialite(String specialite) {
        return professeurRepository.findAvailableBySpecialite(specialite);
    }

    // Statistiques: nombre de cours par professeur
    public List<Object[]> getStatistiquesCoursParProfesseur() {
        return professeurRepository.findProfesseurAvecNbCours();
    }

    private void validateProfesseur(Professeur professeur) {
        if (professeur.getNom() == null || professeur.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est requis");
        }
        if (professeur.getPrenom() == null || professeur.getPrenom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom est requis");
        }
        if (professeur.getSpecialite() == null || professeur.getSpecialite().trim().isEmpty()) {
            throw new IllegalArgumentException("La spécialité est requise");
        }
    }
}