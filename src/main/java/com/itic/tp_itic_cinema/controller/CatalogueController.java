package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.CatalogueDto;
import com.itic.tp_itic_cinema.service.CatalogueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/catalogues")
public class CatalogueController {
    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public CatalogueDto getCatalogue() {
        return catalogueService.getCatalogue();
    }

    @PostMapping
    public CatalogueDto createCatalogue() {
        return catalogueService.createCatalogue();
    }

    @PostMapping("/add-film/{filmId}")
    public CatalogueDto addFilmToCatalogue(@PathVariable Long filmId) {
        return catalogueService.addFilmToCatalogue(filmId);
    }

    @DeleteMapping("/films/{filmId}")
    public CatalogueDto removeFilmFromCatalogue(@PathVariable Long filmId) {
        return catalogueService.deleteFilmFromCatalogue(filmId);
    }

    @DeleteMapping
    public void deleteCatalogue() {
        catalogueService.deleteCatalogue();
    }
}
