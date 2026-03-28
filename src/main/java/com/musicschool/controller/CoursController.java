package com.musicschool.controller;

import com.musicschool.entity.Cours;
import com.musicschool.service.CoursService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cours")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CoursController {

    private final CoursService coursService;

    @GetMapping
    public ResponseEntity<List<Cours>> getAllCours(
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) String jour) {
        List<Cours> cours = coursService.getAllCours(niveau, jour);
        return ResponseEntity.ok(cours);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cours> getCoursById(@PathVariable Long id) {
        Cours cours = coursService.getCoursById(id);
        return ResponseEntity.ok(cours);
    }

    @PostMapping
    public ResponseEntity<Cours> planifierCours(@RequestBody Cours cours,
                                                @RequestParam Long professeurId,
                                                @RequestParam(required = false) Long instrumentId) {
        Cours created = coursService.planifierCours(cours, professeurId, instrumentId);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cours> updateCours(@PathVariable Long id, @RequestBody Cours cours) {
        Cours updated = coursService.updateCours(id, cours);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCours(@PathVariable Long id) {
        coursService.deleteCours(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/assigner-professeur")
    public ResponseEntity<Cours> assignerProfesseur(@PathVariable Long id, @RequestParam Long professeurId) {
        Cours updated = coursService.assignerProfesseur(id, professeurId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActif(@PathVariable Long id) {
        coursService.toggleActif(id);
        return ResponseEntity.ok().build();
    }
}