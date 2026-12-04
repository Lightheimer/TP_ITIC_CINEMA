package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Film;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Long> {
    List<Film> findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(String title, String genre);

    List<Film> findByTitleIgnoreCase(String title);
}
