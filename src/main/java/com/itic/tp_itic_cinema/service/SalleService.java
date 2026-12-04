package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.SalleDto;
import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class SalleService {
    private final SalleRepository salleRepository;
    private final SeanceRepository seanceRepository;

    public SalleService(SalleRepository salleRepository, SeanceRepository seanceRepository) {
        this.salleRepository = salleRepository;
        this.seanceRepository = seanceRepository;
    }

    @Transactional(readOnly = true)
    public List<SalleDto> findAllSalles() {
        return salleRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SalleDto findSalleById(Long id) {
        return toDto(findSalle(id));
    }

    @Transactional
    public SalleDto CreateNewSalle(SalleDto dto) {
        String nom = dto.getNom().trim();
        if (salleRepository.existsByNomIgnoreCase(nom)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une salle avec ce nom existe déjà");
        }
        Salle salle = new Salle();
        salle.setNom(nom);
        salle.setCapacite(dto.getCapacite());
        salle.setEquipement(dto.getEquipement());
        return toDto(salleRepository.save(salle));
    }

    @Transactional
    public SalleDto updateSalle(Long id, SalleDto dto) {
        Salle salle = findSalle(id);
        String nom = dto.getNom().trim();
        salleRepository.findByNomIgnoreCase(nom).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Une salle avec ce nom existe déjà");
            }
        });
        salle.setNom(nom);
        salle.setCapacite(dto.getCapacite());
        salle.setEquipement(dto.getEquipement());
        return toDto(salleRepository.save(salle));
    }

    @Transactional
    public void deleteSalle(Long id) {
        Salle salle = findSalle(id);
        if (seanceRepository.existsBySalleId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer cette salle : des séances sont programmées");
        }
        salleRepository.delete(salle);
    }

    private Salle findSalle(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable"));
    }

    private SalleDto toDto(Salle salle) {
        SalleDto dto = new SalleDto();
        dto.setId(salle.getId());
        dto.setNom(salle.getNom());
        dto.setCapacite(salle.getCapacite());
        dto.setEquipement(salle.getEquipement());
        return dto;
    }
}
