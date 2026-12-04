package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.CatalogueDto;
import com.itic.tp_itic_cinema.dto.FilmDto;
import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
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

@Service
@Transactional
public class CatalogueService {
    private final CatalogueRepository catalogueRepository;
    private final FilmRepository filmRepository;
    private final SeanceRepository seanceRepository;

    public CatalogueService(CatalogueRepository catalogueRepository, FilmRepository filmRepository,
                            SeanceRepository seanceRepository) {
        this.catalogueRepository = catalogueRepository;
        this.filmRepository = filmRepository;
        this.seanceRepository = seanceRepository;
    }

    @Transactional(readOnly = true)
    public CatalogueDto getCatalogue() {
        return toDto(findCatalogue());
    }

    @Transactional
    public CatalogueDto createCatalogue() {
        if (catalogueRepository.count() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un catalogue existe déjà");
        }
        return toDto(catalogueRepository.save(new Catalogue()));
    }

    @Transactional
    public CatalogueDto addFilmToCatalogue(Long filmId) {
        Catalogue catalogue = findCatalogue();
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));
        verifierFilmSorti(film.getTitle(), film.getReleaseDate());

        boolean alreadyInCatalogue = catalogue.getFilms().stream()
                .anyMatch(f -> f.getId().equals(filmId));
        if (!alreadyInCatalogue) {
            catalogue.getFilms().add(film);
        }

        film.setCatalogue(catalogue);
        filmRepository.save(film);
        return toDto(catalogueRepository.save(catalogue));
    }

    @Transactional
    public CatalogueDto deleteFilmFromCatalogue(Long filmId) {
        Catalogue catalogue = findCatalogue();
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));

        if (aDesSeancesAVenir(filmId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de retirer « " + film.getTitle()
                    + " » du catalogue : des séances à venir sont programmées");
        }
        catalogue.getFilms().removeIf(f -> f.getId().equals(filmId));
        if (film.getCatalogue() != null && film.getCatalogue().getId().equals(catalogue.getId())) {
            film.setCatalogue(null);
            filmRepository.save(film);
        }
        return toDto(catalogueRepository.save(catalogue));
    }

    @Transactional
    public void deleteCatalogue() {
        Catalogue catalogue = findCatalogue();
        for (Film film : catalogue.getFilms()) {
            if (aDesSeancesAVenir(film.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Impossible de supprimer le catalogue : « " + film.getTitle()
                        + " » a des séances à venir");
            }
        }
        for (Film film : catalogue.getFilms()) {
            film.setCatalogue(null);
            filmRepository.save(film);
        }
        catalogue.getFilms().clear();
        catalogueRepository.delete(catalogue);
    }

    // Seul un film déjà sorti peut entrer au catalogue (utilisé aussi par FilmService)
    public static void verifierFilmSorti(String titre, LocalDate sortie) {
        if (sortie == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Renseignez la date de sortie de « " + titre + " » avant de l'ajouter au catalogue");
        }
        if (sortie.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "« " + titre + " » sort le " + sortie.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + " : il pourra être ajouté au catalogue à partir de cette date");
        }
    }

    private boolean aDesSeancesAVenir(Long filmId) {
        LocalDateTime maintenant = LocalDateTime.now();
        return seanceRepository.findByFilmId(filmId).stream()
                .anyMatch(s -> s.getDateHeureDebut().isAfter(maintenant));
    }

    private Catalogue findCatalogue() {
        return catalogueRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
    }

    private CatalogueDto toDto(Catalogue catalogue) {
        CatalogueDto dto = new CatalogueDto();
        dto.setId(catalogue.getId());
        dto.setFilms(catalogue.getFilms().stream().map(this::toFilmDto).toList());
        return dto;
    }

    private FilmDto toFilmDto(Film film) {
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
