package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CatalogueService {
    private final CatalogueRepository catalogueRepository;
    private final FilmRepository filmRepository;

    public CatalogueService(CatalogueRepository catalogueRepository, FilmRepository filmRepository) {
        this.catalogueRepository = catalogueRepository;
        this.filmRepository = filmRepository;
    }

    public Catalogue getCatalogueForDate(LocalDate forDate) {
        return catalogueRepository.findByForDate(forDate);
    }

    public Catalogue createCatalogue(LocalDate forDate) {
        Catalogue catalogue = new Catalogue();
        catalogue.setForDate(forDate);
        return catalogueRepository.save(catalogue);
    }

    public Catalogue addFilmToCatalogue(long catalogueId, long filmId) {
        var cat = catalogueRepository.findById(catalogueId).orElseThrow(() -> new IllegalArgumentException("Catalogue not found"));

        cat.getFilms().add(filmRepository.findById(filmId).orElseThrow(() -> new IllegalArgumentException("Film " +
                                                                                                          "not found")));
        return catalogueRepository.save(cat);
    }

    public void deleteCatalogue(LocalDate forDate) {
        catalogueRepository.deleteByForDate(forDate);
    }

    public void deleteFilmFromCatalogue(long catalogueId, long filmId) {
        var cat = catalogueRepository.findById(catalogueId).orElseThrow(() -> new IllegalArgumentException("Catalogue not found"));
        cat.getFilms().remove(filmRepository.findById(filmId).orElseThrow(() -> new IllegalArgumentException("Film " +
                                                                                                             "not found")));
        catalogueRepository.save(cat);
    }

}
