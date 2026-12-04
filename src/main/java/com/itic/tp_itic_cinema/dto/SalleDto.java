package com.itic.tp_itic_cinema.dto;

import com.itic.tp_itic_cinema.model.Equipement;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class SalleDto {
    private Long id;

    @NotBlank(message = "Le nom de la salle est obligatoire")
    @Size(max = 50, message = "Le nom de la salle ne doit pas dépasser 50 caractères")
    private String nom;

    @Positive(message = "La capacité doit être supérieure à 0")
    @Max(value = 1000, message = "La capacité ne peut pas dépasser 1000 places")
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
