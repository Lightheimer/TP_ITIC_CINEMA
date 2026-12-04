package com.itic.tp_itic_cinema.service;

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
    public Catalogue getCatalogueForDate(LocalDate forDate) {
        return catalogueRepository.findByForDate(forDate);
    }

    public Catalogue createCatalogue(LocalDate forDate) {
        Catalogue existing = catalogueRepository.findByForDate(forDate);
        if (existing != null) {
            return existing;
        }
        Catalogue catalogue = new Catalogue();
        catalogue.setForDate(forDate);
        return catalogueRepository.save(catalogue);
    }

    public Catalogue addFilmToCatalogue(Long catalogueId, Long filmId) {
        Catalogue catalogue = catalogueRepository.findById(catalogueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
        Film film = findFilm(filmId);

        boolean alreadyInCatalogue = catalogue.getFilms().stream()
                .anyMatch(f -> f.getId().equals(filmId));
        if (!alreadyInCatalogue) {
            catalogue.getFilms().add(film);
        }

        film.setCatalogue(catalogue);
        filmRepository.save(film);
        return catalogueRepository.save(catalogue);
    }

    public Catalogue deleteFilmFromCatalogue(Long catalogueId, Long filmId) {
        Catalogue catalogue = catalogueRepository.findById(catalogueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
        Film film = findFilm(filmId);

        catalogue.getFilms().removeIf(f -> f.getId().equals(filmId));
        if (film.getCatalogue() != null && film.getCatalogue().getId().equals(catalogueId)) {
            film.setCatalogue(null);
            filmRepository.save(film);
        }
        return catalogueRepository.save(catalogue);
    }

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
    private Film findFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));
    }
}
