package com.musicschool.controller;

import com.musicschool.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistiques")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    @GetMapping("/cours-par-semaine")
    public ResponseEntity<Map<String, Long>> getCoursParSemaine() {
        return ResponseEntity.ok(statistiqueService.getNombreCoursParSemaine());
    }

    @GetMapping("/popularite-instruments")
    public ResponseEntity<List<Object[]>> getPopulariteInstruments() {
        return ResponseEntity.ok(statistiqueService.getPopulariteInstruments());
    }

    @GetMapping("/tableau-bord")
    public ResponseEntity<Map<String, Object>> getTableauBord() {
        return ResponseEntity.ok(statistiqueService.getTableauBord());
    }

    @GetMapping("/avancees")
    public ResponseEntity<Map<String, Object>> getStatistiquesAvancees() {
        return ResponseEntity.ok(statistiqueService.getStatistiquesAvancees());
    }
}