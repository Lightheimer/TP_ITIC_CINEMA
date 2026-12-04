package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.FilmDto;
import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.model.Seance;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class FilmService {
    private final FilmRepository filmRepository;

    private final CatalogueRepository catalogueRepository;
    private final SeanceRepository seanceRepository;

    public FilmService(FilmRepository filmRepository,
                       CatalogueRepository catalogueRepository,
                       SeanceRepository seanceRepository) {
        this.filmRepository = filmRepository;
        this.catalogueRepository = catalogueRepository;
        this.seanceRepository = seanceRepository;
    }

    @Transactional(readOnly = true)
    public List<FilmDto> findAll() {
        return filmRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public FilmDto findById(Long id) {
        return toDto(findFilm(id));
    }

    @Transactional(readOnly = true)
    public List<FilmDto> search(String input) {
        return filmRepository.findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(input, input)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public FilmDto CreateNewFilm(FilmDto dto) {
        verifierDateDeSortie(dto);
        verifierDoublon(dto, null);
        Film film = toEntity(dto);
        if (film.getCatalogue() != null) {
            CatalogueService.verifierFilmSorti(film.getTitle(), film.getReleaseDate());
        }
        return toDto(filmRepository.save(film));
    }

    @Transactional
    public FilmDto updateFilm(Long id, FilmDto dto) {
        Film film = findFilm(id);
        verifierDateDeSortie(dto);
        verifierDoublon(dto, id);
        Film source = toEntity(dto);
        verifierSeancesDuFilm(film, source);
        film.setTitle(source.getTitle());
        film.setDuration(source.getDuration());
        film.setGenre(source.getGenre());
        film.setReleaseDate(source.getReleaseDate());
        film.setDescription(source.getDescription());
        film.setAuteur(source.getAuteur());
        // Sans catalogueId envoyé, le film garde son catalogue (sinon une simple modification le retirerait)
        if (dto.getCatalogueId() != null) {
            film.setCatalogue(source.getCatalogue());
        }
        // Un film du catalogue doit rester un film déjà sorti
        if (film.getCatalogue() != null) {
            try {
                CatalogueService.verifierFilmSorti(film.getTitle(), film.getReleaseDate());
            } catch (ResponseStatusException e) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "« " + film.getTitle() + " » est au catalogue : sa date de sortie doit être renseignée"
                        + " et déjà passée. Retirez-le d'abord du catalogue.");
            }
        }
        return toDto(filmRepository.save(film));
    }

    @Transactional
    public void deleteFilm(Long id) {
        Film film = findFilm(id);
        if (seanceRepository.existsByFilmId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer ce film : des séances sont programmées");
        }
        filmRepository.delete(film);
    }

    // Le cinéma est né en 1888 (premier film connu) : une date plus ancienne est une erreur de saisie
    private void verifierDateDeSortie(FilmDto dto) {
        if (dto.getReleaseDate() != null && dto.getReleaseDate().isBefore(LocalDate.of(1888, 1, 1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Date de sortie invalide : elle ne peut pas être antérieure à 1888");
        }
    }

    // Même titre ET même date de sortie = le même film enregistré deux fois
    private void verifierDoublon(FilmDto dto, Long idModifie) {
        for (Film existant : filmRepository.findByTitleIgnoreCase(dto.getTitle().trim())) {
            if (!existant.getId().equals(idModifie)
                && Objects.equals(existant.getReleaseDate(), dto.getReleaseDate())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ce film existe déjà (même titre et même date de sortie)");
            }
        }
    }

    // Changer la date de sortie ou la durée ne doit pas rendre incohérentes les séances déjà programmées
    private void verifierSeancesDuFilm(Film film, Film nouveau) {
        List<Seance> seances = seanceRepository.findByFilmId(film.getId());
        LocalDate sortie = nouveau.getReleaseDate();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Seance seance : seances) {
            if (sortie != null && seance.getDate().isBefore(sortie)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Impossible : une séance de ce film est déjà programmée le "
                        + seance.getDate().format(format) + ", avant la nouvelle date de sortie");
            }
        }

        if (nouveau.getDuration() == film.getDuration()) {
            return;
        }
        for (Seance seance : seances) {
            if (seance.getDateHeureDebut().isBefore(LocalDateTime.now())) {
                continue; // une séance déjà passée ne compte plus
            }
            LocalDateTime debut = seance.getDateHeureDebut();
            LocalDateTime fin = debut.plusMinutes(nouveau.getDuration() + 15L);
            for (Seance autre : seanceRepository.findBySalleId(seance.getSalle().getId())) {
                if (autre.getId().equals(seance.getId())) {
                    continue;
                }
                if (autre.getDateHeureDebut().isBefore(fin) && autre.getDateHeureFin().isAfter(debut)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Impossible : avec cette nouvelle durée, la séance du "
                            + seance.getDate().format(format) + " dans « " + seance.getSalle().getNom()
                            + " » chevaucherait une autre séance");
                }
            }
        }
    }

    private Film findFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));
    }

    private Film toEntity(FilmDto dto) {
        Film film = new Film();
        film.setTitle(dto.getTitle().trim());
        film.setDuration(dto.getDuration());
        film.setGenre(dto.getGenre());
        film.setReleaseDate(dto.getReleaseDate());
        film.setDescription(dto.getDescription());

        if (dto.getAuteur() != null) {
            film.setAuteur(dto.getAuteur());
        }
        if (dto.getCatalogueId() != null && dto.getCatalogueId() > 0) {
            Catalogue catalogue = catalogueRepository.findById(dto.getCatalogueId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
            film.setCatalogue(catalogue);
        }
        return film;
    }

    private FilmDto toDto(Film film) {
        FilmDto dto = new FilmDto();
        dto.setId(film.getId());
        dto.setTitle(film.getTitle());
        dto.setDuration(film.getDuration());
        dto.setGenre(film.getGenre());
        dto.setReleaseDate(film.getReleaseDate());
        dto.setDescription(film.getDescription());

        dto.setAuteur(film.getAuteur());

        if (film.getCatalogue() != null) {
            dto.setCatalogueId(film.getCatalogue().getId());
        }
        return dto;
    }
}
