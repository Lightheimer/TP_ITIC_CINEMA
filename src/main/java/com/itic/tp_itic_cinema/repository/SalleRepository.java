package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Salle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    Optional<Salle> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);
}
