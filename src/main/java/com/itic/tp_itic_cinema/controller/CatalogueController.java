package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.service.CatalogueService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController("api/v1/catalogue")
public class CatalogueController {
    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("{date}")
    public Catalogue getCatalogue(@PathVariable LocalDate date) {
        return catalogueService.getCatalogueForDate(date);
    }

    @GetMapping("/today")
    public Catalogue getTodayCatalogue() {
        return catalogueService.getCatalogueForDate(LocalDate.now());
    }

    @PostMapping("/{date}")
    public Catalogue createCatalogue(@PathVariable LocalDate date) {
        return catalogueService.createCatalogue(date);
    }

    @PostMapping("/{catalogueId}/add-film/{filmId}")
    public Catalogue addFilmToCatalogue(@PathVariable Long catalogueId, @PathVariable Long filmId) {
        return catalogueService.addFilmToCatalogue(catalogueId, filmId);
    }
}
