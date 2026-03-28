package com.musicschool.service;

import com.musicschool.entity.Instrument;
import com.musicschool.exception.ResourceNotFoundException;
import com.musicschool.repository.InstrumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InstrumentService {

    private final InstrumentRepository instrumentRepository;

    // CRUD - Create
    @Transactional
    public Instrument createInstrument(Instrument instrument) {
        validateInstrument(instrument);
        instrument.setDisponibilite(true);
        return instrumentRepository.save(instrument);
    }

    // CRUD - Read All
    public List<Instrument> getAllInstruments() {
        return instrumentRepository.findAll();
    }

    // CRUD - Read One
    public Instrument getInstrumentById(Long id) {
        return instrumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instrument non trouvé avec l'id: " + id));
    }

    // CRUD - Update
    @Transactional
    public Instrument updateInstrument(Long id, Instrument instrumentDetails) {
        Instrument instrument = getInstrumentById(id);
        instrument.setNom(instrumentDetails.getNom());
        instrument.setFamille(instrumentDetails.getFamille());
        instrument.setDisponibilite(instrumentDetails.getDisponibilite());
        instrument.setCodeSerie(instrumentDetails.getCodeSerie());
        instrument.setDescription(instrumentDetails.getDescription());
        instrument.setPrixLocation(instrumentDetails.getPrixLocation());

        return instrumentRepository.save(instrument);
    }

    // CRUD - Delete
    @Transactional
    public void deleteInstrument(Long id) {
        Instrument instrument = getInstrumentById(id);
        instrumentRepository.delete(instrument);
    }

    // Filtrage par famille et disponibilité
    public List<Instrument> filterByFamilleAndDisponibilite(String famille, Boolean disponible) {
        if (famille != null && disponible != null) {
            return instrumentRepository.findByFamilleAndDisponibiliteTrue(famille);
        } else if (famille != null) {
            return instrumentRepository.findByFamille(famille);
        } else if (disponible != null && disponible) {
            return instrumentRepository.findByDisponibiliteTrue();
        }
        return instrumentRepository.findAll();
    }

    // Recherche par mot-clé
    public List<Instrument> searchInstruments(String keyword) {
        return instrumentRepository.searchByKeyword(keyword);
    }

    // Vérifier disponibilité
    public boolean checkDisponibilite(Long id) {
        Instrument instrument = getInstrumentById(id);
        return instrument.estDisponible();
    }

    // Changer disponibilité
    @Transactional
    public void toggleDisponibilite(Long id) {
        Instrument instrument = getInstrumentById(id);
        instrument.setDisponibilite(!instrument.getDisponibilite());
        instrumentRepository.save(instrument);
    }

    // Statistiques: nombre par famille
    public Map<String, Long> getCountByFamille() {
        List<Object[]> results = instrumentRepository.countByFamille();
        Map<String, Long> stats = new HashMap<>();
        for (Object[] result : results) {
            stats.put((String) result[0], (Long) result[1]);
        }
        return stats;
    }

    // Validation
    private void validateInstrument(Instrument instrument) {
        if (instrument.getNom() == null || instrument.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'instrument est requis");
        }
        if (instrument.getFamille() == null || instrument.getFamille().trim().isEmpty()) {
            throw new IllegalArgumentException("La famille de l'instrument est requise");
        }
    }
}