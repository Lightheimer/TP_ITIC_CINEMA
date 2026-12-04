package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FilmService {
    private final FilmRepository filmRepository;

    public FilmService(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    public List<Film> findAll() {
        return filmRepository.findAll();
    }

    public Film findById(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Film not found with id: " + id));
    }

    public Film findByTitleOrGenre(String titleOrGenre) {
        return filmRepository.findByTitleOrGenre(titleOrGenre, titleOrGenre)
                .orElseThrow(()
                        -> new RuntimeException("Film not found " +
                                                "with title: " + titleOrGenre)
                );
    }
}
