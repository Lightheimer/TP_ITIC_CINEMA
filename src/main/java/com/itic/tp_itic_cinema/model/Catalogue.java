package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "catalogue")
public class Catalogue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "catalogue")
    private List<Film> films =  new ArrayList<>();

    private LocalDate forDate;

    public void setForDate(LocalDate forDate) {
        this.forDate = forDate;

    }

    public Collection<Film> getFilms() {
        return films;
    }
}
