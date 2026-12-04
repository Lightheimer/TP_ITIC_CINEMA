package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeanceRepository extends JpaRepository<Seance, Long> {
    List<Seance> findBySalleId(Long salleId);

    List<Seance> findByFilmId(Long filmId);

    List<Seance> findBySalleIdAndFilmId(Long salleId, Long filmId);

    boolean existsByFilmId(Long filmId);

    boolean existsBySalleId(Long salleId);
}
