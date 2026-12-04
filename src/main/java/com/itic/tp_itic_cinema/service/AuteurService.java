package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.AuteurDto;
import com.itic.tp_itic_cinema.model.Auteur;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.AuteurRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AuteurService {
    private final AuteurRepository auteurRepository;
    private final FilmRepository filmRepository;

    public AuteurService(AuteurRepository auteurRepository, FilmRepository filmRepository) {
        this.auteurRepository = auteurRepository;
        this.filmRepository = filmRepository;
    }

    @Transactional(readOnly = true)
    public List<AuteurDto> getAuteurs() {
        return auteurRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AuteurDto findAuteurById(Long id) {
        return toDto(findAuteur(id));
    }

    @Transactional
    public AuteurDto CreateNewAuteur(AuteurDto dto) {
        Auteur auteur = new Auteur();
        auteur.setNom(dto.getNom());
        auteur.setPrenom(dto.getPrenom());
        auteur.setNationalite(dto.getNationalite());
        return toDto(auteurRepository.save(auteur));
    }

    @Transactional
    public AuteurDto updateAuteur(Long id, AuteurDto dto) {
        Auteur auteur = findAuteur(id);
        auteur.setNom(dto.getNom());
        auteur.setPrenom(dto.getPrenom());
        auteur.setNationalite(dto.getNationalite());
        return toDto(auteurRepository.save(auteur));
    }

    @Transactional
    public void deleteAuteur(Long id) {
        Auteur auteur = findAuteur(id);
        for (Film film : auteur.getFilms()) {
            film.setAuteur(null);
            filmRepository.save(film);
        }
        auteurRepository.delete(auteur);
    }

    private Auteur findAuteur(Long id) {
        return auteurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable"));
    }

    private AuteurDto toDto(Auteur auteur) {
        AuteurDto dto = new AuteurDto();
        dto.setId(auteur.getId());
        dto.setNom(auteur.getNom());
        dto.setPrenom(auteur.getPrenom());
        dto.setNationalite(auteur.getNationalite());
        return dto;
    }
}
