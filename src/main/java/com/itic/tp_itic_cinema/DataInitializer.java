package com.itic.tp_itic_cinema;

import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Equipement;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.model.Seance;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Component
public class DataInitializer implements CommandLineRunner {
    private final CatalogueRepository catalogueRepository;
    private final FilmRepository filmRepository;
    private final SalleRepository salleRepository;
    private final SeanceRepository seanceRepository;

    public DataInitializer(CatalogueRepository catalogueRepository,
                           FilmRepository filmRepository,
                           SalleRepository salleRepository,
                           SeanceRepository seanceRepository) {
        this.catalogueRepository = catalogueRepository;
        this.filmRepository = filmRepository;
        this.salleRepository = salleRepository;
        this.seanceRepository = seanceRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Catalogue catalogue = catalogueRepository.findAll().stream().findFirst()
                .orElseGet(() -> catalogueRepository.save(new Catalogue()));

        if (filmRepository.count() == 0) {
            addFilm(catalogue, "Inception", 148, "Science-fiction", LocalDate.of(2010, 7, 16),
                    "Un voleur s'infiltre dans les rêves pour voler des secrets.", "Christopher Nolan");
            addFilm(catalogue, "Interstellar", 169, "Science-fiction", LocalDate.of(2014, 11, 7),
                    "Des explorateurs traversent un trou de ver pour sauver l'humanité.", "Christopher Nolan");
            addFilm(catalogue, "Le Fabuleux Destin d'Amélie Poulain", 122, "Comédie", LocalDate.of(2001, 4, 25),
                    "Une serveuse de Montmartre décide de changer la vie des autres.", "Jean-Pierre Jeunet");
            addFilm(catalogue, "The Dark Knight", 152, "Action", LocalDate.of(2008, 7, 18),
                    "Batman affronte le Joker à Gotham.", "Christopher Nolan");
            // Film pas encore sorti : il reste hors du catalogue jusqu'à sa date de sortie
            addFilm(null, "Les Gardiens du Phare", 115, "Aventure", LocalDate.now().plusDays(10),
                    "Deux enfants découvrent le secret d'un phare abandonné en Bretagne.", "Claire Morvan");
        }

        if (salleRepository.count() == 0) {
            addSalle("Salle 1", 200, Equipement.IMAX);
            addSalle("Salle 2", 120, Equipement.THREE_D);
            addSalle("Salle 3", 80, Equipement.STANDARD);
            addSalle("Salle 4", 150, Equipement.DOLBY_ATMOS);
        }

        // Jeu de séances de démonstration, toujours dans le futur (dates calculées à partir d'aujourd'hui)
        if (seanceRepository.count() == 0) {
            LocalDate demain = LocalDate.now().plusDays(1);
            LocalDateTime dansUneHeure = LocalDateTime.now().plusHours(1).truncatedTo(ChronoUnit.HOURS);
            if (dansUneHeure.toLocalDate().equals(LocalDate.now())) {
                addSeance("Inception", "Salle 1", dansUneHeure.toLocalDate(), dansUneHeure.toLocalTime(), "9.50");
            }
            addSeance("Interstellar", "Salle 1", demain, LocalTime.of(14, 0), "9.50");
            addSeance("Le Fabuleux Destin d'Amélie Poulain", "Salle 3", demain, LocalTime.of(18, 0), "7.50");
            addSeance("The Dark Knight", "Salle 2", demain, LocalTime.of(20, 30), "11.00");
            addSeance("Inception", "Salle 4", demain, LocalTime.of(21, 0), "10.00");
            addSeance("Interstellar", "Salle 2", demain.plusDays(1), LocalTime.of(16, 0), "11.00");
        }
    }

    private void addFilm(Catalogue catalogue, String title, int duration, String genre,
                         LocalDate releaseDate, String description, String auteur) {
        Film film = new Film();
        film.setTitle(title);
        film.setDuration(duration);
        film.setGenre(genre);
        film.setReleaseDate(releaseDate);
        film.setDescription(description);
        film.setAuteur(auteur);
        if (catalogue != null) {
            film.setCatalogue(catalogue);
            catalogue.getFilms().add(film);
        }
        filmRepository.save(film);
    }

    private void addSeance(String titreFilm, String nomSalle, LocalDate date, LocalTime heure, String tarif) {
        Seance seance = new Seance();
        seance.setFilm(filmRepository.findByTitleIgnoreCase(titreFilm).get(0));
        seance.setSalle(salleRepository.findByNomIgnoreCase(nomSalle).orElseThrow());
        seance.setDate(date);
        seance.setHeure(heure);
        seance.setTarif(new BigDecimal(tarif));
        seanceRepository.save(seance);
    }

    private void addSalle(String nom, int capacite, Equipement equipement) {
        Salle salle = new Salle();
        salle.setNom(nom);
        salle.setCapacite(capacite);
        salle.setEquipement(equipement);
        salleRepository.save(salle);
    }
}
