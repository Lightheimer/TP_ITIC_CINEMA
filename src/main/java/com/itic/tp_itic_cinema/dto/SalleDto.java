package com.itic.tp_itic_cinema.dto;

import com.itic.tp_itic_cinema.model.Equipement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SalleDto {
    private Long id;

    @NotBlank(message = "Le nom de la salle est obligatoire")
    private String nom;

    @Positive(message = "La capacité doit être supérieure à 0")
    private int capacite;

    @NotNull(message = "L'équipement est obligatoire")
    private Equipement equipement;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public Equipement getEquipement() { return equipement; }
    public void setEquipement(Equipement equipement) { this.equipement = equipement; }
}
