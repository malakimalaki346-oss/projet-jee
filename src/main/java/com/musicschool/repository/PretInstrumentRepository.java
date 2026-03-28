package com.musicschool.repository;

import com.musicschool.entity.PretInstrument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretInstrumentRepository extends JpaRepository<PretInstrument, Long> {

    // Prêts en cours
    List<PretInstrument> findByEstRenduFalse();

    // Prêts par instrument
    List<PretInstrument> findByInstrumentId(Long instrumentId);

    // Prêts par étudiant
    List<PretInstrument> findByEtudiantNomContainingIgnoreCase(String nom);

    // Prêts en cours par instrument
    @Query("SELECT p FROM PretInstrument p WHERE p.instrument.id = :instrumentId AND p.estRendu = false")
    List<PretInstrument> findActivePretsByInstrument(@Param("instrumentId") Long instrumentId);

    // Statistiques: nombre de prêts par instrument
    @Query("SELECT p.instrument.nom, COUNT(p) FROM PretInstrument p GROUP BY p.instrument.id ORDER BY COUNT(p) DESC")
    List<Object[]> countPretsParInstrument();

    // Instruments les plus empruntés
    @Query("SELECT p.instrument, COUNT(p) FROM PretInstrument p GROUP BY p.instrument ORDER BY COUNT(p) DESC")
    List<Object[]> findMostBorrowedInstruments();
}