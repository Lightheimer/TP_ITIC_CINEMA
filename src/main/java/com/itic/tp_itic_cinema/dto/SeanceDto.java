package com.itic.tp_itic_cinema.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SeanceDto {
    private Long id;

    @NotNull(message = "Le film est obligatoire")
    private Long filmId;
    private String filmTitle;

    @NotNull(message = "La salle est obligatoire")
    private Long salleId;
    private String salleNom;

    @NotNull(message = "La date et l'heure de début sont obligatoires")
    private LocalDateTime dateHeureDebut;

    private LocalDateTime dateHeureFin;

    @NotNull(message = "Le tarif est obligatoire")
    @DecimalMin(value = "0.0", message = "Le tarif doit être positif")
    private BigDecimal tarif;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFilmId() { return filmId; }
    public void setFilmId(Long filmId) { this.filmId = filmId; }

    public String getFilmTitle() { return filmTitle; }
    public void setFilmTitle(String filmTitle) { this.filmTitle = filmTitle; }

    public Long getSalleId() { return salleId; }
    public void setSalleId(Long salleId) { this.salleId = salleId; }

    public String getSalleNom() { return salleNom; }
    public void setSalleNom(String salleNom) { this.salleNom = salleNom; }

    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public void setDateHeureDebut(LocalDateTime dateHeureDebut) { this.dateHeureDebut = dateHeureDebut; }

    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public void setDateHeureFin(LocalDateTime dateHeureFin) { this.dateHeureFin = dateHeureFin; }

    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }
}
