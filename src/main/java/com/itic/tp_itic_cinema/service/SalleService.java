package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class SalleService {
    private final SalleRepository salleRepository;

    public SalleService(SalleRepository salleRepository) {
        this.salleRepository = salleRepository;
    }

    @Transactional(readOnly = true)
    public List<Salle> findAllSalles() {
        return salleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Salle findSalleById(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable"));
    }

    @Transactional
    public Salle CreateNewSalle(Salle salle) {
        if (salleRepository.existsByNom(salle.getNom())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une salle avec ce nom existe déjà");
        }
        return salleRepository.save(salle);
    }

    @Transactional
    public Salle updateSalle(Long id, Salle salle) {
        findSalleById(id);
        salleRepository.findByNom(salle.getNom()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Une salle avec ce nom existe déjà");
            }
        });
        salle.setId(id);
        return salleRepository.save(salle);
    }

    @Transactional
    public void deleteSalle(Long id) {
        Salle salle = findSalleById(id);
        salleRepository.delete(salle);
    }
}
