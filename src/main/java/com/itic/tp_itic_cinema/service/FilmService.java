package com.itic.tp_itic_cinema.service;

import com.itic.tp_itic_cinema.dto.FilmDto;
import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class FilmService {
    private final FilmRepository filmRepository;

    private final CatalogueRepository catalogueRepository;
    private final SeanceRepository seanceRepository;

    public FilmService(FilmRepository filmRepository,
                       CatalogueRepository catalogueRepository,
                       SeanceRepository seanceRepository) {
        this.filmRepository = filmRepository;
        this.catalogueRepository = catalogueRepository;
        this.seanceRepository = seanceRepository;
    }

    @Transactional(readOnly = true)
    public List<FilmDto> findAll() {
        return filmRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public FilmDto findById(Long id) {
        return toDto(findFilm(id));
    }

    @Transactional(readOnly = true)
    public List<FilmDto> search(String input) {
        return filmRepository.findByTitleContainingIgnoreCaseOrGenreContainingIgnoreCase(input, input)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public FilmDto CreateNewFilm(FilmDto dto) {
        Film film = toEntity(dto);
        return toDto(filmRepository.save(film));
    }

    @Transactional
    public FilmDto updateFilm(Long id, FilmDto dto) {
        Film film = findFilm(id);
        Film source = toEntity(dto);
        film.setTitle(source.getTitle());
        film.setDuration(source.getDuration());
        film.setGenre(source.getGenre());
        film.setReleaseDate(source.getReleaseDate());
        film.setDescription(source.getDescription());
        film.setAuteur(source.getAuteur());
        film.setCatalogue(source.getCatalogue());
        return toDto(filmRepository.save(film));
    }

    @Transactional
    public void deleteFilm(Long id) {
        Film film = findFilm(id);
        if (seanceRepository.existsByFilmId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer ce film : des séances sont programmées");
        }
        filmRepository.delete(film);
    }

    private Film findFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film introuvable"));
    }

    private Film toEntity(FilmDto dto) {
        Film film = new Film();
        film.setTitle(dto.getTitle());
        film.setDuration(dto.getDuration());
        film.setGenre(dto.getGenre());
        film.setReleaseDate(dto.getReleaseDate());
        film.setDescription(dto.getDescription());

        if (dto.getAuteur() != null) {
            film.setAuteur(dto.getAuteur());
        }
        if (dto.getCatalogueId() != null && dto.getCatalogueId() > 0) {
            Catalogue catalogue = catalogueRepository.findById(dto.getCatalogueId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalogue introuvable"));
            film.setCatalogue(catalogue);
        }
        return film;
    }

    private FilmDto toDto(Film film) {
        FilmDto dto = new FilmDto();
        dto.setId(film.getId());
        dto.setTitle(film.getTitle());
        dto.setDuration(film.getDuration());
        dto.setGenre(film.getGenre());
        dto.setReleaseDate(film.getReleaseDate());
        dto.setDescription(film.getDescription());

        dto.setAuteur(film.getAuteur());

        if (film.getCatalogue() != null) {
            dto.setCatalogueId(film.getCatalogue().getId());
        }
        return dto;
    }
}
