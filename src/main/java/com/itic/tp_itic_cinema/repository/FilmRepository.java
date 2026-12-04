package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Film;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FilmRepository extends JpaRepository<Film, Long> {
    Optional<Film> findByTitleOrGenre(String title, String genre);
}
