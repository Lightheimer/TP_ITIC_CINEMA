package com.itic.tp_itic_cinema.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class FilmDto {
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @Min(value = 1, message = "La durée doit être supérieure à 0")
    private int duration;

    private String genre;
    @JsonFormat(pattern = "yyyy-M-d")
    private LocalDate releaseDate;
    private String description;

    private Long auteurId;
    private String auteurNom;
    private String auteurLastName;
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

    public Long getAuteurId() { return auteurId; }
    public void setAuteurId(Long auteurId) { this.auteurId = auteurId; }

    public String getAuteurNom() { return auteurNom; }
    public void setAuteurNom(String auteurNom) { this.auteurNom = auteurNom; }

    public String getAuteurLastName() { return auteurLastName; }
    public void setAuteurLastName(String auteurLastName) { this.auteurLastName = auteurLastName; }

    public Long getCatalogueId() { return catalogueId; }
    public void setCatalogueId(Long catalogueId) { this.catalogueId = catalogueId; }
}
