package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "seances")
public class Seance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le film est obligatoire")
    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @NotNull(message = "La salle est obligatoire")
    @ManyToOne(optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    @NotNull(message = "La date est obligatoire")
    @Column(name = "date_debut", nullable = false)
    private LocalDate date;

    @NotNull(message = "L'heure est obligatoire")
    @Column(name = "heure_debut", nullable = false)
    private LocalTime heure;

    @NotNull(message = "Le tarif est obligatoire")
    @DecimalMin(value = "0.0", message = "Le tarif doit être positif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarif;

    public Seance() {
    }

        public LocalDateTime getDateHeureDebut() {
        if (date == null || heure == null) {
            return null;
        }
        return LocalDateTime.of(date, heure);
    }

    public LocalDateTime getDateHeureFin() {
        LocalDateTime debut = getDateHeureDebut();
        if (debut == null || film == null) {
            return null;
        }
        return debut.plusMinutes(film.getDuration() + 15L);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getHeure() { return heure; }
    public void setHeure(LocalTime heure) { this.heure = heure; }

    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }
}
