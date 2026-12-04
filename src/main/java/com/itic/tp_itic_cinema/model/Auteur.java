package com.itic.tp_itic_cinema.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "auteurs")
public class Auteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'auteur est obligatoire")
    @Column(nullable = false)
    private String nom;

    private String prenom;
    private String nationalite;

    @JsonIgnore
    @OneToMany(mappedBy = "auteur")
    private List<Film> films = new ArrayList<>();

    public Auteur() {
    }

    public Auteur(String nom, String prenom, String nationalite) {
        this.nom = nom;
        this.prenom = prenom;
        this.nationalite = nationalite;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNationalite() { return nationalite; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }

    public List<Film> getFilms() { return films; }
    public void setFilms(List<Film> films) { this.films = films; }

    @Override
    public String toString() {
        return "Auteur{id=" + id + ", nom='" + nom + "', prenom='" + prenom + "', nationalite='" + nationalite + "'}";
    }
}
