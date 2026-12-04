package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;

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

    public Catalogue() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public List<Film> getFilms() { return films; }
    public void setFilms(List<Film> films) { this.films = films; }
}
