package com.itic.tp_itic_cinema.controller;

import com.itic.tp_itic_cinema.dto.AuteurDto;
import com.itic.tp_itic_cinema.service.AuteurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public List<AuteurDto> getAllAuteurs() {
        return auteurService.getAuteurs();
    }

    @GetMapping("/{id}")
    public AuteurDto getAuteurById(@PathVariable Long id) {
        return auteurService.findAuteurById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuteurDto createAuteur(@Valid @RequestBody AuteurDto dto) {
        return auteurService.CreateNewAuteur(dto);
    }

    @PutMapping("/{id}")
    public AuteurDto updateAuteur(@PathVariable Long id, @Valid @RequestBody AuteurDto dto) {
        return auteurService.updateAuteur(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAuteur(@PathVariable Long id) {
        auteurService.deleteAuteur(id);
    }
}
