package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalogue")
public class Catalogue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "catalogue", fetch = FetchType.EAGER)
    private List<Film> films = new ArrayList<>();

    @Column(nullable = false, unique = true)
    private LocalDate forDate;

    public Catalogue() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public List<Film> getFilms() { return films; }
    public void setFilms(List<Film> films) { this.films = films; }

    public LocalDate getForDate() { return forDate; }
    public void setForDate(LocalDate forDate) { this.forDate = forDate; }
}
