package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.CatalogueDto;
import com.itic.tp_itic_cinema.service.CatalogueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/catalogues")
public class CatalogueController {
    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/today")
    public CatalogueDto getTodayCatalogue() {
        return catalogueService.getCatalogueForDate(LocalDate.now());
    }

    @GetMapping("/{date}")
    public CatalogueDto getCatalogue(@PathVariable LocalDate date) {
        return catalogueService.getCatalogueForDate(date);
    }

    @PostMapping("/{date}")
    public CatalogueDto createCatalogue(@PathVariable LocalDate date) {
        return catalogueService.createCatalogue(date);
    }

    @PostMapping("/{catalogueId}/add-film/{filmId}")
    public CatalogueDto addFilmToCatalogue(@PathVariable Long catalogueId, @PathVariable Long filmId) {
        return catalogueService.addFilmToCatalogue(catalogueId, filmId);
    }

    @DeleteMapping("/{catalogueId}/films/{filmId}")
    public CatalogueDto removeFilmFromCatalogue(@PathVariable Long catalogueId, @PathVariable Long filmId) {
        return catalogueService.deleteFilmFromCatalogue(catalogueId, filmId);
    }

    @DeleteMapping("/{date}")
    public void deleteCatalogue(@PathVariable LocalDate date) {
        catalogueService.deleteCatalogue(date);
    }
}
