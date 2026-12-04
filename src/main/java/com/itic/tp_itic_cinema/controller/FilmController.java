package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.service.FilmService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("api/v1")
public class FilmController {
    private final FilmService filmService;


    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping("/films")
    public List<Film> getAllFilms() {
        return filmService.findAll();
    }

    @GetMapping("/films/{id}")
    public Film getFilmById(@PathVariable Long id) {
        return filmService.findById(id);
    }

    @GetMapping("/films/{titleOrGenre}")
    public Film getReviewsByFilmId(@PathVariable String titleOrGenre) {
        return filmService.findByTitleOrGenre(titleOrGenre);
    }
}
