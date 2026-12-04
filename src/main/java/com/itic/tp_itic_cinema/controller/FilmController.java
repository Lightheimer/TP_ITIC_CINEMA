package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.FilmDto;
import com.itic.tp_itic_cinema.service.FilmService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/films")
public class FilmController {
    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public List<FilmDto> getAllFilms(@RequestParam(required = false) String input) {
        if (input == null || input.isBlank()) {
            return filmService.findAll();
        }
        return filmService.search(input);
    }

    @GetMapping("/{id}")
    public FilmDto getFilmById(@PathVariable Long id) {
        return filmService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmDto createFilm(@Valid @RequestBody FilmDto dto) {
        return filmService.CreateNewFilm(dto);
    }

    @PutMapping("/{id}")
    public FilmDto updateFilm(@PathVariable Long id, @Valid @RequestBody FilmDto dto) {
        return filmService.updateFilm(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteFilm(@PathVariable Long id) {
        filmService.deleteFilm(id);
    }
}
