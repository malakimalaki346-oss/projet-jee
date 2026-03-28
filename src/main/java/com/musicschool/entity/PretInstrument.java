package com.musicschool.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prets_instruments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PretInstrument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    private Instrument instrument;

    @Column(name = "etudiant_nom", nullable = false, length = 200)
    private String etudiantNom;

    @Column(name = "etudiant_email", length = 100)
    private String etudiantEmail;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "est_rendu")
    private Boolean estRendu = false;

    @Column(length = 500)
    private String notes;

    @Column(name = "date_creation")
    @CreatedDate
    private LocalDateTime dateCreation;

    // Méthodes utilitaires
    public boolean estEnCours() {
        return !estRendu && (dateFin == null || dateFin.isAfter(LocalDate.now()));
    }

    public void rendre() {
        this.estRendu = true;
        this.dateFin = LocalDate.now();
        if (instrument != null) {
            instrument.retourner();
        }
    }

    @Override
    public String toString() {
        return String.format("Pret{id=%d, instrument='%s', etudiant='%s', rendu=%s}",
                id, instrument != null ? instrument.getNom() : "null",
                etudiantNom, estRendu);
    }
}