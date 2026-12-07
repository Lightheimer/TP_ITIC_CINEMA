package com.itic.tp_itic_cinema.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class FilmDto {
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    private String title;

    @Min(value = 1, message = "La durée doit être supérieure à 0")
    @Max(value = 600, message = "La durée ne peut pas dépasser 600 minutes (10 h)")
    private int duration;

    private String genre;
    @JsonFormat(pattern = "uuuu-M-d", lenient = OptBoolean.FALSE) // refuse les dates impossibles (31/02)
    private LocalDate releaseDate;
    private String description;

    private String auteur;
    private Long catalogueId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public Long getCatalogueId() { return catalogueId; }
    public void setCatalogueId(Long catalogueId) { this.catalogueId = catalogueId; }
}
