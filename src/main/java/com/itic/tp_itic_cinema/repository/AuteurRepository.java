package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Film;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuteurRepository extends JpaRepository<Film,Long> {
}
