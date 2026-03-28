package com.musicschool.repository;

import com.musicschool.entity.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {

    // Recherche par spécialité
    List<Professeur> findBySpecialite(String specialite);

    // Recherche par disponibilité
    List<Professeur> findByDisponibleTrue();

    // Recherche par spécialité et disponibilité
    List<Professeur> findBySpecialiteAndDisponibleTrue(String specialite);

    // Recherche par email
    Optional<Professeur> findByEmail(String email);

    // Recherche par nom (insensible à la casse)
    @Query("SELECT p FROM Professeur p WHERE LOWER(p.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<Professeur> findByNomContainingIgnoreCase(@Param("nom") String nom);

    // Recherche avancée
    @Query("SELECT p FROM Professeur p WHERE LOWER(p.specialite) = LOWER(:specialite) AND p.disponible = true")
    List<Professeur> findAvailableBySpecialite(@Param("specialite") String specialite);

    // Statistiques: nombre de cours par professeur
    @Query("SELECT p, COUNT(c) FROM Professeur p LEFT JOIN Cours c ON p = c.professeur GROUP BY p ORDER BY COUNT(c) DESC")
    List<Object[]> findProfesseurAvecNbCours();

    // Professeurs les plus demandés
    @Query("SELECT p, COUNT(c) FROM Professeur p JOIN Cours c ON p = c.professeur GROUP BY p ORDER BY COUNT(c) DESC")
    List<Object[]> findMostRequestedProfesseurs();
}