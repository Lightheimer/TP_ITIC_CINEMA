package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.model.Auteur;
import com.itic.tp_itic_cinema.service.AuteurService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auteurs")
public class AuteurController {
    private final AuteurService auteurService;

    public AuteurController(AuteurService auteurService) {
        this.auteurService = auteurService;
    }

    @GetMapping
    public List<Auteur> getAllAuteurs() {
        return auteurService.getAuteurs();
    }

    @GetMapping("/{id}")
    public Auteur getAuteurById(@PathVariable Long id) {
        return auteurService.findAuteurById(id);
    }

    @PostMapping
    public Auteur createAuteur( @RequestBody Auteur auteur) {
        return auteurService.CreateNewAuteur(auteur);
    }

    @PutMapping("/{id}")
    public Auteur updateAuteur(@PathVariable Long id, @RequestBody Auteur auteur) {
        return auteurService.update(id, auteur);
    }

    @DeleteMapping("/{id}")
    public void deleteAuteur(@PathVariable Long id) {
        auteurService.delete(id);
    }
}
