package com.musicschool.repository;

import com.musicschool.entity.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstrumentRepository extends JpaRepository<Instrument, Long> {

    // Recherche par famille
    List<Instrument> findByFamille(String famille);

    // Recherche par disponibilité
    List<Instrument> findByDisponibiliteTrue();

    // Recherche par famille et disponibilité
    List<Instrument> findByFamilleAndDisponibiliteTrue(String famille);

    // Recherche par nom (insensible à la casse)
    Optional<Instrument> findByNomIgnoreCase(String nom);

    // Recherche par code série
    Optional<Instrument> findByCodeSerie(String codeSerie);

    // Recherche avancée avec LIKE
    @Query("SELECT i FROM Instrument i WHERE LOWER(i.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Instrument> searchByKeyword(@Param("keyword") String keyword);

    // Statistiques: nombre d'instruments par famille
    @Query("SELECT i.famille, COUNT(i) FROM Instrument i GROUP BY i.famille")
    List<Object[]> countByFamille();

    // Instruments les plus utilisés dans les cours
    @Query("SELECT i, COUNT(c) FROM Instrument i LEFT JOIN Cours c ON i = c.instrument GROUP BY i ORDER BY COUNT(c) DESC")
    List<Object[]> findMostUsedInstruments();

    // Instruments disponibles par famille
    @Query("SELECT i FROM Instrument i WHERE i.disponibilite = true AND i.famille = :famille")
    List<Instrument> findAvailableByFamille(@Param("famille") String famille);
}