package com.musicschool.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "professeurs",
        indexes = {@Index(name = "idx_specialite", columnList = "specialite")})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Professeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 50)
    private String specialite;

    @Column(unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(name = "tarif_horaire")
    private Double tarifHoraire = 0.0;

    @Column(name = "date_embauche")
    private LocalDate dateEmbauche;

    @Column(length = 500)
    private String bio;

    @Column(name = "date_creation")
    @CreatedDate
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "professeur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cours> cours = new ArrayList<>();

    // Méthodes utilitaires
    public String getNomComplet() {
        return String.format("%s %s", prenom, nom);
    }

    public boolean peutEnseigner(String specialiteDemandee) {
        return this.specialite.equalsIgnoreCase(specialiteDemandee) && this.disponible;
    }

    @Override
    public String toString() {
        return String.format("Professeur{id=%d, nom='%s %s', specialite='%s'}",
                id, prenom, nom, specialite);
    }
}