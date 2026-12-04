package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.CatalogueDto;
import com.itic.tp_itic_cinema.dto.FilmDto;
import com.itic.tp_itic_cinema.model.Auteur;
import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
@Transactional
public class CatalogueService {
    private final CatalogueRepository catalogueRepository;
    private final FilmRepository filmRepository;

    public CatalogueService(CatalogueRepository catalogueRepository, FilmRepository filmRepository) {
        this.catalogueRepository = catalogueRepository;
        this.filmRepository = filmRepository;
    }

    @Transactional(readOnly = true)
    public CatalogueDto getCatalogueForDate(LocalDate forDate) {
        Catalogue catalogue = catalogueRepository.findByForDate(forDate);
        if (catalogue == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable");
        }
        return toDto(catalogue);
    }

    @Transactional
    public CatalogueDto createCatalogue(LocalDate forDate) {
        Catalogue existing = catalogueRepository.findByForDate(forDate);
        if (existing != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un catalogue existe déjà pour cette date");
        }
        Catalogue catalogue = new Catalogue();
        catalogue.setForDate(forDate);
        return toDto(catalogueRepository.save(catalogue));
    }

    @Transactional
    public CatalogueDto addFilmToCatalogue(Long catalogueId, Long filmId) {
        Catalogue catalogue = catalogueRepository.findById(catalogueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));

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
    public CatalogueDto deleteFilmFromCatalogue(Long catalogueId, Long filmId) {
        Catalogue catalogue = catalogueRepository.findById(catalogueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));

        catalogue.getFilms().removeIf(f -> f.getId().equals(filmId));
        if (film.getCatalogue() != null && film.getCatalogue().getId().equals(catalogueId)) {
            film.setCatalogue(null);
            filmRepository.save(film);
        }
        return toDto(catalogueRepository.save(catalogue));
    }

    @Transactional
    public void deleteCatalogue(LocalDate forDate) {
        Catalogue catalogue = catalogueRepository.findByForDate(forDate);
        if (catalogue == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable");
        }
        for (Film film : catalogue.getFilms()) {
            film.setCatalogue(null);
            filmRepository.save(film);
        }
        catalogue.getFilms().clear();
        catalogueRepository.delete(catalogue);
    }

    private CatalogueDto toDto(Catalogue catalogue) {
        CatalogueDto dto = new CatalogueDto();
        dto.setId(catalogue.getId());
        dto.setForDate(catalogue.getForDate());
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

        if (film.getAuteur() != null) {
            dto.setAuteurId(film.getAuteur().getId());
            dto.setAuteurNom(film.getAuteur().getNom());
            dto.setAuteurLastName(film.getAuteur().getPrenom());
        }
        if (film.getCatalogue() != null) {
            dto.setCatalogueId(film.getCatalogue().getId());
        }
        return dto;
    }
}
