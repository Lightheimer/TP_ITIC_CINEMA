package com.itic.tp_itic_cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import org.jspecify.annotations.NonNull;

import java.time.LocalDate;

@Entity
@Table(name = "films")
public class Film {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NonNull()
    private  String title;

    @Min(value = 1, message = "Duration must be grater than 0")
    private int duration;

    private String genre;

    private LocalDate releaseDate;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private Auteur auteur;

    @ManyToOne(fetch = FetchType.LAZY)
    private Catalogue catalogue;
}
