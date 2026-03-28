package com.musicschool.service;

import com.musicschool.repository.CoursRepository;
import com.musicschool.repository.InstrumentRepository;
import com.musicschool.repository.PretInstrumentRepository;
import com.musicschool.repository.ProfesseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueService {

    private final CoursRepository coursRepository;
    private final InstrumentRepository instrumentRepository;
    private final ProfesseurRepository professeurRepository;
    private final PretInstrumentRepository pretInstrumentRepository;

    // Statistique 1: Nombre de cours par semaine
    public Map<String, Long> getNombreCoursParSemaine() {
        List<Object[]> results = coursRepository.countCoursParJour();
        Map<String, Long> stats = new HashMap<>();

        // Ordre des jours de la semaine
        String[] joursOrdre = {"lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};

        // Initialiser avec 0 pour tous les jours
        for (String jour : joursOrdre) {
            stats.put(jour, 0L);
        }

        // Remplir les données
        for (Object[] result : results) {
            stats.put((String) result[0], (Long) result[1]);
        }

        return stats;
    }

    // Statistique 2: Popularité des instruments (nombre de cours où ils sont utilisés)
    public List<Object[]> getPopulariteInstruments() {
        return instrumentRepository.findMostUsedInstruments();
    }

    // Statistique complète: Tableau de bord
    public Map<String, Object> getTableauBord() {
        Map<String, Object> dashboard = new HashMap<>();

        // Nombre total
        dashboard.put("totalInstruments", instrumentRepository.count());
        dashboard.put("totalProfesseurs", professeurRepository.count());
        dashboard.put("totalCours", coursRepository.count());
        dashboard.put("totalCoursActifs", coursRepository.findByActifTrue().size());

        // Disponibilités
        dashboard.put("instrumentsDisponibles", instrumentRepository.findByDisponibiliteTrue().size());
        dashboard.put("professeursDisponibles", professeurRepository.findByDisponibleTrue().size());

        // Prêts en cours
        dashboard.put("pretsEnCours", pretInstrumentRepository.findByEstRenduFalse().size());

        // Cours par semaine
        dashboard.put("coursParSemaine", getNombreCoursParSemaine());

        // Cours par niveau
        dashboard.put("coursParNiveau", coursRepository.countCoursParNiveau());

        // Popularité des instruments
        dashboard.put("populariteInstruments", getPopulariteInstruments());

        return dashboard;
    }

    // Statistiques avancées
    public Map<String, Object> getStatistiquesAvancees() {
        Map<String, Object> stats = new HashMap<>();

        // Taux d'occupation des professeurs
        List<Object[]> profStats = professeurRepository.findMostRequestedProfesseurs();
        stats.put("professeursLesPlusDemandes", profStats);

        // Instruments les plus empruntés
        List<Object[]> instrumentPrets = pretInstrumentRepository.findMostBorrowedInstruments();
        stats.put("instrumentsLesPlusEmpruntes", instrumentPrets);

        // Répartition des cours par salle
        // À implémenter si besoin

        return stats;
    }
}