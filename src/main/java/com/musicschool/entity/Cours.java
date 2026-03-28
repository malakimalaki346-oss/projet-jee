package com.musicschool.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cours",
        indexes = {
                @Index(name = "idx_jour", columnList = "jour"),
                @Index(name = "idx_niveau", columnList = "niveau"),
                @Index(name = "idx_professeur", columnList = "professeur_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String jour;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "duree_min", nullable = false)
    private Integer dureeMin;

    @Column(nullable = false, length = 50)
    private String niveau;

    @Column(length = 50)
    private String salle;

    @Column(name = "max_etudiants")
    private Integer maxEtudiants = 10;

    @Column(nullable = false)
    private Boolean actif = true;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professeur_id", nullable = false)
    private Professeur professeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id")
    private Instrument instrument;

    @Column(name = "date_creation")
    @CreatedDate
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL)
    private List<Inscription> inscriptions = new ArrayList<>();

    // Méthodes utilitaires
    public LocalTime getHeureFin() {
        return heureDebut.plusMinutes(dureeMin);
    }

    public String getHoraireComplet() {
        return String.format("%s %s-%s", jour, heureDebut, getHeureFin());
    }

    public boolean estPlanifie(String jour, LocalTime heure) {
        return this.jour.equalsIgnoreCase(jour) &&
                !heure.isBefore(heureDebut) &&
                !heure.isAfter(getHeureFin());
    }

    public int getPlacesDisponibles() {
        return maxEtudiants - (inscriptions != null ? inscriptions.size() : 0);
    }

    @Override
    public String toString() {
        return String.format("Cours{id=%d, niveau='%s', professeur='%s', %s}",
                id, niveau, professeur != null ? professeur.getNomComplet() : "null",
                getHoraireComplet());
    }
}