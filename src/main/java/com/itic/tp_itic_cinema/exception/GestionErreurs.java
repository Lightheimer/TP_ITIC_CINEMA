package com.itic.tp_itic_cinema.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.stream.Collectors;

// Transforme les erreurs techniques en messages clairs pour l'utilisateur (format {"erreur": "..."})
@RestControllerAdvice
public class GestionErreurs {

    // Erreurs métier levées par les services (film introuvable, salle occupée, date passée...)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> erreurMetier(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("erreur", e.getReason()));
    }

    // RG-01 : champs obligatoires ou invalides (@NotBlank, @Min...) → tous les messages réunis
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> champsInvalides(MethodArgumentNotValidException e) {
        String messages = e.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(" | "));
        return ResponseEntity.badRequest().body(Map.of("erreur", messages));
    }

    // JSON mal formé : date impossible, texte à la place d'un nombre, équipement inconnu...
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> donneesIllisibles(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("erreur",
                "Données invalides : vérifiez le format des champs (date, heure, nombres, équipement)"));
    }

    // Identifiant non numérique dans l'adresse, ex. /api/v1/films/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> identifiantInvalide(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(Map.of("erreur",
                "Paramètre invalide : « " + e.getValue() + " »"));
    }

    // Contrainte de la base (ex. deux salles enregistrées en même temps avec le même nom)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflitBase(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erreur",
                "Enregistrement impossible : cette donnée existe déjà ou est encore utilisée"));
    }
}
