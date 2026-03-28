package com.musicschool.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instruments",
        indexes = {@Index(name = "idx_famille", columnList = "famille")})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Instrument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 50)
    private String famille;

    @Column(nullable = false)
    private Boolean disponibilite = true;

    @Column(unique = true, length = 50)
    private String codeSerie;

    @Column(length = 500)
    private String description;

    @Column(name = "prix_location")
    private Double prixLocation = 0.0;

    @Column(name = "date_ajout")
    @CreatedDate
    private LocalDateTime dateAjout;

    @OneToMany(mappedBy = "instrument", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cours> cours = new ArrayList<>();

    @OneToMany(mappedBy = "instrument", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PretInstrument> prets = new ArrayList<>();

    // Méthodes utilitaires
    public boolean estDisponible() {
        return disponibilite && prets.stream().noneMatch(p -> !p.getEstRendu());
    }

    public void emprunter() {
        this.disponibilite = false;
    }

    public void retourner() {
        this.disponibilite = true;
    }

    @Override
    public String toString() {
        return String.format("Instrument{id=%d, nom='%s', famille='%s', disponible=%s}",
                id, nom, famille, disponibilite);
    }
}