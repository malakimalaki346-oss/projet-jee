package com.musicschool.controller;

import com.musicschool.entity.Instrument;
import com.musicschool.service.InstrumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/instruments")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService instrumentService;

    @GetMapping
    public ResponseEntity<List<Instrument>> getAllInstruments(
            @RequestParam(required = false) String famille,
            @RequestParam(required = false) Boolean disponible) {
        List<Instrument> instruments = instrumentService.filterByFamilleAndDisponibilite(famille, disponible);
        return ResponseEntity.ok(instruments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Instrument> getInstrumentById(@PathVariable Long id) {
        Instrument instrument = instrumentService.getInstrumentById(id);
        return ResponseEntity.ok(instrument);
    }

    @PostMapping
    public ResponseEntity<Instrument> createInstrument(@RequestBody Instrument instrument) {
        Instrument created = instrumentService.createInstrument(instrument);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Instrument> updateInstrument(@PathVariable Long id, @RequestBody Instrument instrument) {
        Instrument updated = instrumentService.updateInstrument(id, instrument);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInstrument(@PathVariable Long id) {
        instrumentService.deleteInstrument(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponible/{id}")
    public ResponseEntity<Map<String, Boolean>> checkDisponibilite(@PathVariable Long id) {
        boolean disponible = instrumentService.checkDisponibilite(id);
        return ResponseEntity.ok(Map.of("disponible", disponible));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleDisponibilite(@PathVariable Long id) {
        instrumentService.toggleDisponibilite(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistiques/par-famille")
    public ResponseEntity<Map<String, Long>> getStatistiquesParFamille() {
        return ResponseEntity.ok(instrumentService.getCountByFamille());
    }

    @GetMapping("/recherche")
    public ResponseEntity<List<Instrument>> searchInstruments(@RequestParam String keyword) {
        return ResponseEntity.ok(instrumentService.searchInstruments(keyword));
    }
}