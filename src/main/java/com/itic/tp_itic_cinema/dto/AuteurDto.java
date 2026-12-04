package com.itic.tp_itic_cinema.dto;

import jakarta.validation.constraints.NotBlank;

public class AuteurDto {
    private Long id;

    @NotBlank(message = "Le nom de l'auteur est obligatoire")
    private String nom;

    private String prenom;
    private String nationalite;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNationalite() { return nationalite; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }
}
