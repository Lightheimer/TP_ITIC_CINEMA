package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.SeanceDto;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.model.Seance;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class SeanceService {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    private final SeanceRepository seanceRepository;
    private final FilmRepository filmRepository;
    private final SalleRepository salleRepository;

    public SeanceService(SeanceRepository seanceRepository,
                         FilmRepository filmRepository,
                         SalleRepository salleRepository) {
        this.seanceRepository = seanceRepository;
        this.filmRepository = filmRepository;
        this.salleRepository = salleRepository;
    }

    @Transactional(readOnly = true)
    public List<SeanceDto> findAll(Long salleId, Long filmId) {
        List<Seance> seances;
        if (salleId != null && filmId != null) {
            seances = seanceRepository.findBySalleIdAndFilmId(salleId, filmId);
        } else if (salleId != null) {
            seances = seanceRepository.findBySalleId(salleId);
        } else if (filmId != null) {
            seances = seanceRepository.findByFilmId(filmId);
        } else {
            seances = seanceRepository.findAll();
        }
        return seances.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SeanceDto findSeanceById(Long id) {
        return toDto(seanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable")));
    }

    @Transactional
    public SeanceDto CreateSeance(SeanceDto dto) {
        Seance seance = new Seance();
        var film = findFilm(dto.getFilmId());


        seance.setSalle(findSalle(dto.getSalleId()));
        seance.setDate(dto.getDate());
        seance.setHeure(dto.getHeure());
        seance.setTarif(dto.getTarif());


        if (seance.getDateHeureDebut().toLocalDate().isBefore(film.getReleaseDate()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La séance ne peut pas être planifiée avant la sortie du film");

        if (!seance.getDateHeureDebut().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La séance ne peut pas être planifiée dans le passé");

        seance.setFilm(film);
        checkOverlapWithAnotherSeance(seance);
        return toDto(seanceRepository.save(seance));
    }

    @Transactional
    public SeanceDto updateSeance(Long id, SeanceDto dto) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable"));
        var film = findFilm(dto.getFilmId());

        seance.setSalle(findSalle(dto.getSalleId()));
        seance.setDate(dto.getDate());
        seance.setHeure(dto.getHeure());
        seance.setTarif(dto.getTarif());

        if (film.getReleaseDate().isBefore(seance.getDateHeureDebut().toLocalDate()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La séance ne peut pas être planifiée avant la sortie du film");

        if (!seance.getDateHeureDebut().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La séance ne peut pas être planifiée dans le passé");

        seance.setFilm(film);
        checkOverlapWithAnotherSeance(seance);

        return toDto(seanceRepository.save(seance));
    }

    @Transactional
    public void deleteSeance(Long id) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable"));
        seanceRepository.delete(seance);
    }


    private Film findFilm(Long filmId) {
        if (filmId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Film introuvable");
        }

        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));


        if (film.getCatalogue() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le film doit être ajouté au catalogue avant de programmer une séance");
        }
        return film;
    }

    private Salle findSalle(Long salleId) {
        if (salleId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salle introuvable");
        }
        return salleRepository.findById(salleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable"));
    }

    private void checkOverlapWithAnotherSeance(Seance seance) {
        LocalDateTime fin = seance.getDateHeureFin();
        for (Seance existing : seanceRepository.findBySalleId(seance.getSalle().getId())) {
            if (existing.getId().equals(seance.getId())) {
                continue;
            }
            if (existing.getDateHeureDebut().isBefore(fin)
                && existing.getDateHeureFin().isAfter(seance.getDateHeureDebut())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La salle est déjà occupée sur ce créneau (« " + existing.getFilm().getTitle()
                        + " » de " + existing.getHeure().format(FORMAT_HEURE)
                        + " à " + existing.getDateHeureFin().toLocalTime().format(FORMAT_HEURE) + ")");
            }
        }
    }

    private SeanceDto toDto(Seance seance) {
        SeanceDto dto = new SeanceDto();
        dto.setId(seance.getId());
        dto.setDate(seance.getDate());
        dto.setHeure(seance.getHeure());
        dto.setDateHeureFin(seance.getDateHeureFin());
        dto.setTarif(seance.getTarif());

        if (seance.getFilm() != null) {
            dto.setFilmId(seance.getFilm().getId());
            dto.setFilmTitle(seance.getFilm().getTitle());
        }
        if (seance.getSalle() != null) {
            dto.setSalleId(seance.getSalle().getId());
            dto.setSalleNom(seance.getSalle().getNom());
        }
        return dto;
    }
}
