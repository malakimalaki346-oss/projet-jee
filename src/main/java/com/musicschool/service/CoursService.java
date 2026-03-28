package com.musicschool.service;

import com.musicschool.entity.Cours;
import com.musicschool.entity.Instrument;
import com.musicschool.entity.Professeur;
import com.musicschool.exception.ResourceNotFoundException;
import com.musicschool.repository.CoursRepository;
import com.musicschool.repository.InstrumentRepository;
import com.musicschool.repository.ProfesseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CoursService {

    private final CoursRepository coursRepository;
    private final ProfesseurRepository professeurRepository;
    private final InstrumentRepository instrumentRepository;

    // CRUD - Create (Planifier un cours)
    @Transactional
    public Cours planifierCours(Cours cours, Long professeurId, Long instrumentId) {
        // Vérifier et associer le professeur
        Professeur professeur = professeurRepository.findById(professeurId)
                .orElseThrow(() -> new ResourceNotFoundException("Professeur non trouvé avec l'id: " + professeurId));

        cours.setProfesseur(professeur);

        // Associer l'instrument si spécifié
        if (instrumentId != null) {
            Instrument instrument = instrumentRepository.findById(instrumentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Instrument non trouvé avec l'id: " + instrumentId));
            cours.setInstrument(instrument);
        }

        // Vérifier les conflits d'horaires
        verifierConflitsHoraire(cours);

        validateCours(cours);
        return coursRepository.save(cours);
    }

    // CRUD - Read All avec filtres
    public List<Cours> getAllCours(String niveau, String jour) {
        if (niveau != null && jour != null) {
            return coursRepository.findByNiveauAndJour(niveau, jour);
        } else if (niveau != null) {
            return coursRepository.findByNiveau(niveau);
        } else if (jour != null) {
            return coursRepository.findByJour(jour);
        }
        return coursRepository.findAllWithDetails();
    }

    // CRUD - Read One
    public Cours getCoursById(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours non trouvé avec l'id: " + id));
    }

    // CRUD - Update
    @Transactional
    public Cours updateCours(Long id, Cours coursDetails) {
        Cours cours = getCoursById(id);
        cours.setJour(coursDetails.getJour());
        cours.setHeureDebut(coursDetails.getHeureDebut());
        cours.setDureeMin(coursDetails.getDureeMin());
        cours.setNiveau(coursDetails.getNiveau());
        cours.setSalle(coursDetails.getSalle());
        cours.setMaxEtudiants(coursDetails.getMaxEtudiants());
        cours.setDescription(coursDetails.getDescription());

        // Ne pas vérifier les conflits si c'est le même cours
        verifierConflitsHoraire(cours);
        return coursRepository.save(cours);
    }

    // CRUD - Delete
    @Transactional
    public void deleteCours(Long id) {
        Cours cours = getCoursById(id);
        coursRepository.delete(cours);
    }

    // Associer un professeur à un cours
    @Transactional
    public Cours assignerProfesseur(Long coursId, Long professeurId) {
        Cours cours = getCoursById(coursId);
        Professeur professeur = professeurRepository.findById(professeurId)
                .orElseThrow(() -> new ResourceNotFoundException("Professeur non trouvé avec l'id: " + professeurId));

        cours.setProfesseur(professeur);
        return coursRepository.save(cours);
    }

    // Changer la disponibilité d'un cours
    @Transactional
    public void toggleActif(Long id) {
        Cours cours = getCoursById(id);
        cours.setActif(!cours.getActif());
        coursRepository.save(cours);
    }

    // Vérifier les conflits d'horaires - Version simplifiée et corrigée
    private void verifierConflitsHoraire(Cours nouveauCours) {
        // Récupérer tous les cours dans la même salle le même jour
        List<Cours> coursExistants = coursRepository.findByJourAndSalle(
                nouveauCours.getJour(),
                nouveauCours.getSalle()
        );

        // Exclure le cours en cours de modification (pour update)
        if (nouveauCours.getId() != null) {
            coursExistants.removeIf(c -> c.getId().equals(nouveauCours.getId()));
        }

        LocalTime nouvelleHeureDebut = nouveauCours.getHeureDebut();
        LocalTime nouvelleHeureFin = nouvelleHeureDebut.plusMinutes(nouveauCours.getDureeMin());

        // Vérifier les conflits avec chaque cours existant
        for (Cours existant : coursExistants) {
            LocalTime heureDebutExistante = existant.getHeureDebut();
            LocalTime heureFinExistante = heureDebutExistante.plusMinutes(existant.getDureeMin());

            // Vérifier s'il y a chevauchement
            boolean conflit = (nouvelleHeureDebut.isBefore(heureFinExistante) &&
                    nouvelleHeureFin.isAfter(heureDebutExistante));

            if (conflit) {
                throw new IllegalArgumentException(
                        String.format("❌ Conflit d'horaire dans la salle '%s' le %s!\n" +
                                        "Le cours de %s à %s chevauche avec le cours existant de %s à %s",
                                nouveauCours.getSalle(),
                                nouveauCours.getJour(),
                                nouvelleHeureDebut, nouvelleHeureFin,
                                heureDebutExistante, heureFinExistante)
                );
            }
        }
    }

    // Validation des données
    private void validateCours(Cours cours) {
        if (cours.getJour() == null || cours.getJour().trim().isEmpty()) {
            throw new IllegalArgumentException("Le jour du cours est requis");
        }
        if (cours.getHeureDebut() == null) {
            throw new IllegalArgumentException("L'heure de début est requise");
        }
        if (cours.getDureeMin() == null || cours.getDureeMin() <= 0) {
            throw new IllegalArgumentException("La durée du cours doit être positive");
        }
        if (cours.getNiveau() == null || cours.getNiveau().trim().isEmpty()) {
            throw new IllegalArgumentException("Le niveau du cours est requis");
        }
        if (cours.getSalle() == null || cours.getSalle().trim().isEmpty()) {
            throw new IllegalArgumentException("La salle est requise");
        }
        if (cours.getMaxEtudiants() == null || cours.getMaxEtudiants() <= 0) {
            cours.setMaxEtudiants(10);
        }
    }
}