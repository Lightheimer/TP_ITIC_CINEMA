package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Catalogue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface CatalogueRepository extends JpaRepository<Catalogue, Long> {
    Catalogue findByForDate(LocalDate forDate);

    void deleteByForDate(LocalDate forDate);
}
