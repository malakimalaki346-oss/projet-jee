package com.musicschool.repository;

import com.musicschool.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {

    // Recherches simples
    List<Cours> findByNiveau(String niveau);

    List<Cours> findByJour(String jour);

    List<Cours> findByProfesseurId(Long professeurId);

    List<Cours> findByNiveauAndJour(String niveau, String jour);

    List<Cours> findByActifTrue();

    List<Cours> findByJourAndSalle(String jour, String salle);

    // Recherche par jour et heure
    @Query("SELECT c FROM Cours c WHERE c.jour = :jour AND c.heureDebut >= :heure")
    List<Cours> findByJourAndHeureAfter(@Param("jour") String jour, @Param("heure") LocalTime heure);

    // Statistiques
    @Query("SELECT c.jour, COUNT(c) FROM Cours c GROUP BY c.jour")
    List<Object[]> countCoursParJour();

    @Query("SELECT c.niveau, COUNT(c) FROM Cours c GROUP BY c.niveau")
    List<Object[]> countCoursParNiveau();

    // Récupération avec détails
    @Query("SELECT c FROM Cours c JOIN FETCH c.professeur")
    List<Cours> findAllWithProfesseur();

    @Query("SELECT c FROM Cours c JOIN FETCH c.professeur LEFT JOIN FETCH c.instrument")
    List<Cours> findAllWithDetails();
}