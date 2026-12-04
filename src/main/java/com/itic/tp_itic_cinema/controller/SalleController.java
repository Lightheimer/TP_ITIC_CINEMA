package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.service.SalleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salles")
public class SalleController {
    private final SalleService salleService;

    public SalleController(SalleService salleService) {
        this.salleService = salleService;
    }

    @GetMapping
    public List<Salle> getAllSalles() {
        return salleService.findAllSalles();
    }

    @GetMapping("/{id}")
    public Salle getSalleById(@PathVariable Long id) {
        return salleService.findSalleById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Salle createSalle(@Valid @RequestBody Salle salle) {
        return salleService.CreateNewSalle(salle);
    }

    @PutMapping("/{id}")
    public Salle updateSalle(@PathVariable Long id, @Valid @RequestBody Salle salle) {
        return salleService.updateSalle(id, salle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSalle(@PathVariable Long id) {
        salleService.deleteSalle(id);
    }
}
