package com.itic.tp_itic_cinema.repository;

import com.itic.tp_itic_cinema.model.Catalogue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogueRepository extends JpaRepository<Catalogue, Long> {
}
