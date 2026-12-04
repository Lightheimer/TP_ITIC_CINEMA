package com.itic.tp_itic_cinema;

import com.itic.tp_itic_cinema.model.Catalogue;
import com.itic.tp_itic_cinema.model.Equipement;
import com.itic.tp_itic_cinema.model.Film;
import com.itic.tp_itic_cinema.model.Salle;
import com.itic.tp_itic_cinema.repository.CatalogueRepository;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {
    private final CatalogueRepository catalogueRepository;
    private final FilmRepository filmRepository;
    private final SalleRepository salleRepository;

    public DataInitializer(CatalogueRepository catalogueRepository,
                           FilmRepository filmRepository,
                           SalleRepository salleRepository) {
        this.catalogueRepository = catalogueRepository;
        this.filmRepository = filmRepository;
        this.salleRepository = salleRepository;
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
        }

        if (salleRepository.count() == 0) {
            addSalle("Salle 1", 200, Equipement.IMAX);
            addSalle("Salle 2", 120, Equipement.THREE_D);
            addSalle("Salle 3", 80, Equipement.STANDARD);
            addSalle("Salle 4", 150, Equipement.DOLBY_ATMOS);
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
        film.setCatalogue(catalogue);
        catalogue.getFilms().add(film);
        filmRepository.save(film);
    }

    private void addSalle(String nom, int capacite, Equipement equipement) {
        Salle salle = new Salle();
        salle.setNom(nom);
        salle.setCapacite(capacite);
        salle.setEquipement(equipement);
        salleRepository.save(salle);
    }
}
