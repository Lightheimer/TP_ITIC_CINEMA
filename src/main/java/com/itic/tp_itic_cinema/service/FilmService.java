package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.model.Auteur;
import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.AuteurRepository;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class FilmService {
    private final FilmRepository filmRepository;
    private final AuteurRepository auteurRepository;
    private final CatalogueRepository catalogueRepository;

    public FilmService(FilmRepository filmRepository,
                       AuteurRepository auteurRepository,
                       CatalogueRepository catalogueRepository) {
        this.filmRepository = filmRepository;
        this.auteurRepository = auteurRepository;
        this.catalogueRepository = catalogueRepository;
    }

    @Transactional(readOnly = true)
    public List<Film> findAll() {
        return filmRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Film findById(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Film> search(String input) {
        return filmRepository.findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(input, input);
    }

    @Transactional
    public Film CreateNewFilm(Film film) {
        film.setAuteur(auteurRepository.findById(film.getAuteur().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable")));
        film.setDescription(film.getDescription());
        film.setDuration(film.getDuration());
        film.setGenre(film.getGenre());
        film.setReleaseDate(film.getReleaseDate());
        film.setTitle(film.getTitle());
        return filmRepository.save(film);
    }

    @Transactional
    public Film update(Long id, Film film) {
        var existingFilm = findById(id);
        existingFilm.setAuteur(auteurRepository.findById(film.getAuteur().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable")));
        existingFilm.setCatalogue(catalogueRepository.findById(film.getCatalogue().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable")));
        existingFilm.setDescription(film.getDescription());
        existingFilm.setDuration(film.getDuration());
        existingFilm.setGenre(film.getGenre());
        existingFilm.setReleaseDate(film.getReleaseDate());
        existingFilm.setTitle(film.getTitle());
        return filmRepository.save(existingFilm);
    }

    @Transactional
    public void delete(Long id) {
        Film film = findById(id);
        filmRepository.delete(film);
    }
}
