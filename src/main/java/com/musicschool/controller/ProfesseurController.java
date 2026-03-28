package com.musicschool.controller;

import com.musicschool.entity.Professeur;
import com.musicschool.service.ProfesseurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professeurs")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ProfesseurController {

    private final ProfesseurService professeurService;

    @GetMapping
    public ResponseEntity<List<Professeur>> getAllProfesseurs(
            @RequestParam(required = false) String specialite) {
        List<Professeur> professeurs = professeurService.filterBySpecialite(specialite);
        return ResponseEntity.ok(professeurs);
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Professeur>> getProfesseursDisponibles(
            @RequestParam(required = false) String specialite) {
        List<Professeur> professeurs = professeurService.findAvailableBySpecialite(specialite);
        return ResponseEntity.ok(professeurs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Professeur> getProfesseurById(@PathVariable Long id) {
        Professeur professeur = professeurService.getProfesseurById(id);
        return ResponseEntity.ok(professeur);
    }

    @PostMapping
    public ResponseEntity<Professeur> createProfesseur(@RequestBody Professeur professeur) {
        Professeur created = professeurService.createProfesseur(professeur);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Professeur> updateProfesseur(@PathVariable Long id, @RequestBody Professeur professeur) {
        Professeur updated = professeurService.updateProfesseur(id, professeur);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfesseur(@PathVariable Long id) {
        professeurService.deleteProfesseur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistiques/cours")
    public ResponseEntity<List<Object[]>> getStatistiquesCoursParProfesseur() {
        return ResponseEntity.ok(professeurService.getStatistiquesCoursParProfesseur());
    }
}