package com.itic.tp_itic_cinema.dto;

import java.time.LocalDate;
import java.util.List;

public class CatalogueDto {
    private Long id;
    private LocalDate forDate;
    private List<FilmDto> films;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getForDate() { return forDate; }
    public void setForDate(LocalDate forDate) { this.forDate = forDate; }

    public List<FilmDto> getFilms() { return films; }
    public void setFilms(List<FilmDto> films) { this.films = films; }
}
