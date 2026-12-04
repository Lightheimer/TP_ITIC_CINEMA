package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.SeanceDto;
import com.itic.tp_itic_cinema.service.SeanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seances")
public class SeanceController {
    private final SeanceService seanceService;

    public SeanceController(SeanceService seanceService) {
        this.seanceService = seanceService;
    }

    @GetMapping
    public List<SeanceDto> getAllSeances(@RequestParam(required = false) Long salleId,
                                         @RequestParam(required = false) Long filmId) {
        return seanceService.findAll(salleId, filmId);
    }

    @GetMapping("/{id}")
    public SeanceDto getSeanceById(@PathVariable Long id) {
        return seanceService.findSeanceById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeanceDto createSeance(@Valid @RequestBody SeanceDto dto) {
        return seanceService.CreateSeance(dto);
    }

    @PutMapping("/{id}")
    public SeanceDto updateSeance(@PathVariable Long id, @Valid @RequestBody SeanceDto dto) {
        return seanceService.updateSeance(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSeance(@PathVariable Long id) {
        seanceService.deleteSeance(id);
    }
}
