package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.SalleDto;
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
    public List<SalleDto> getAllSalles() {
        return salleService.findAllSalles();
    }

    @GetMapping("/{id}")
    public SalleDto getSalleById(@PathVariable Long id) {
        return salleService.findSalleById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalleDto createSalle(@Valid @RequestBody SalleDto dto) {
        return salleService.CreateNewSalle(dto);
    }

    @PutMapping("/{id}")
    public SalleDto updateSalle(@PathVariable Long id, @Valid @RequestBody SalleDto dto) {
        return salleService.updateSalle(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSalle(@PathVariable Long id) {
        salleService.deleteSalle(id);
    }
}
