package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

    @NotNull(message = "La date et l'heure de début sont obligatoires")
    @Column(nullable = false)
    private LocalDateTime dateHeureDebut;

    @NotNull(message = "Le tarif est obligatoire")
    @DecimalMin(value = "0.0", message = "Le tarif doit être positif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarif;

    public Seance() {
    }

    public LocalDateTime getDateHeureFin() {
        if (dateHeureDebut == null || film == null) {
            return null;
        }
        return dateHeureDebut.plusMinutes(film.getDuration() + 15L);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }

    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public void setDateHeureDebut(LocalDateTime dateHeureDebut) { this.dateHeureDebut = dateHeureDebut; }

    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }
}
