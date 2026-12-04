package com.itic.tp_itic_cinema;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import com.itic.tp_itic_cinema.model.Seance;
import com.itic.tp_itic_cinema.repository.FilmRepository;
import com.itic.tp_itic_cinema.repository.SalleRepository;
import com.itic.tp_itic_cinema.repository.SeanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Vérifie toutes les règles métier de l'API. Chaque test est annulé à la fin (@Transactional) :
// la base reste propre d'un test à l'autre.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReglesMetierTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    SeanceRepository seanceRepository;

    @Autowired
    FilmRepository filmRepository;

    @Autowired
    SalleRepository salleRepository;

    // Une séance d'hier, enregistrée directement en base (l'API refuse à juste titre de la créer)
    long seancePassee() throws Exception {
        Seance seance = new Seance();
        seance.setFilm(filmRepository.findById(creerFilmAuCatalogue(100)).orElseThrow());
        seance.setSalle(salleRepository.findById(creerSalle()).orElseThrow());
        seance.setDate(LocalDate.now().minusDays(1));
        seance.setHeure(LocalTime.of(20, 0));
        seance.setTarif(new BigDecimal("10"));
        return seanceRepository.save(seance).getId();
    }

    // ---------- outils ----------

    ResultActions envoyer(String methode, String url, String json) throws Exception {
        var requete = switch (methode) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            case "DELETE" -> delete(url);
            default -> get(url);
        };
        if (json != null) {
            requete = requete.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(requete);
    }

    long idDe(ResultActions resultat) throws Exception {
        String json = resultat.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    String unique(String prefixe) {
        return prefixe + " " + UUID.randomUUID().toString().substring(0, 8);
    }

    String jsonFilm(String titre, int duree, LocalDate sortie) {
        return """
                {"title":"%s","duration":%d,"genre":"Drame","releaseDate":%s}"""
                .formatted(titre, duree, sortie == null ? "null" : "\"" + sortie + "\"");
    }

    // Date de sortie d'un film déjà sorti (seuls ces films peuvent entrer au catalogue)
    LocalDate SORTI = LocalDate.now().minusDays(30);

    // Crée un film déjà sorti et l'ajoute au catalogue (obligatoire pour le programmer)
    long creerFilmAuCatalogue(int duree) throws Exception {
        long id = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), duree, SORTI))
                .andExpect(status().isCreated()));
        envoyer("POST", "/api/v1/catalogues/add-film/" + id, null).andExpect(status().isOk());
        return id;
    }

    long creerSalle() throws Exception {
        return idDe(envoyer("POST", "/api/v1/salles",
                "{\"nom\":\"%s\",\"capacite\":100,\"equipement\":\"STANDARD\"}".formatted(unique("Salle")))
                .andExpect(status().isCreated()));
    }

    String jsonSeance(long filmId, long salleId, LocalDate date, String heure, String tarif) {
        return """
                {"filmId":%d,"salleId":%d,"date":"%s","heure":"%s","tarif":%s}"""
                .formatted(filmId, salleId, date, heure, tarif);
    }

    ResultActions programmer(long filmId, long salleId, LocalDate date, String heure) throws Exception {
        return envoyer("POST", "/api/v1/seances", jsonSeance(filmId, salleId, date, heure, "10"));
    }

    LocalDate dans(int jours) {
        return LocalDate.now().plusDays(jours);
    }

    // ---------- jeu de données de démonstration ----------

    @Test
    @DisplayName("Au démarrage : au moins 3 salles, 4 films et des séances")
    void jeuDeDonnees() throws Exception {
        envoyer("GET", "/api/v1/salles", null).andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)));
        envoyer("GET", "/api/v1/films", null).andExpect(jsonPath("$.length()", greaterThanOrEqualTo(4)));
        envoyer("GET", "/api/v1/seances", null).andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)));
    }

    // ---------- films ----------

    @Nested
    @DisplayName("Films")
    class Films {

        @Test
        @DisplayName("RG-01 : un film sans titre est refusé")
        void sansTitre() throws Exception {
            envoyer("POST", "/api/v1/films", jsonFilm("   ", 100, null))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("RG-01 : une durée de 0 minute est refusée")
        void dureeNulle() throws Exception {
            envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 0, null))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Une durée de plus de 600 minutes est refusée")
        void dureeTropLongue() throws Exception {
            envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 601, null))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Le même film (titre + date de sortie) ne peut pas être enregistré deux fois")
        void doublon() throws Exception {
            String titre = unique("Doublon");
            envoyer("POST", "/api/v1/films", jsonFilm(titre, 100, dans(-30))).andExpect(status().isCreated());
            envoyer("POST", "/api/v1/films", jsonFilm(titre.toUpperCase(), 100, dans(-30)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Un remake (même titre, autre date de sortie) est accepté")
        void remake() throws Exception {
            String titre = unique("Remake");
            envoyer("POST", "/api/v1/films", jsonFilm(titre, 100, dans(-3000))).andExpect(status().isCreated());
            envoyer("POST", "/api/v1/films", jsonFilm(titre, 100, dans(-30))).andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Une date de sortie avant 1888 est refusée")
        void sortieAvant1888() throws Exception {
            envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, LocalDate.of(1850, 1, 1)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Un film du catalogue ne peut pas recevoir une date de sortie future")
        void catalogueEtSortieFuture() throws Exception {
            long film = creerFilmAuCatalogue(100);
            envoyer("PUT", "/api/v1/films/" + film, jsonFilm(unique("Film"), 100, dans(20)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Un film du catalogue ne peut pas perdre sa date de sortie")
        void catalogueSansSortie() throws Exception {
            long film = creerFilmAuCatalogue(100);
            envoyer("PUT", "/api/v1/films/" + film, jsonFilm(unique("Film"), 100, null))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Recherche par titre ou par genre")
        void recherche() throws Exception {
            envoyer("GET", "/api/v1/films?input=incep", null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].title").value("Inception"));
        }

        @Test
        @DisplayName("RG-02 : film introuvable → 404")
        void introuvable() throws Exception {
            envoyer("GET", "/api/v1/films/99999", null).andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Identifiant non numérique → 400 avec un message clair")
        void identifiantInvalide() throws Exception {
            envoyer("GET", "/api/v1/films/abc", null)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreur").exists());
        }

        @Test
        @DisplayName("RG-05 : un film qui a des séances ne peut pas être supprimé")
        void suppressionAvecSeances() throws Exception {
            long film = creerFilmAuCatalogue(100);
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isCreated());
            envoyer("DELETE", "/api/v1/films/" + film, null).andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Repousser la sortie après une séance déjà programmée est refusé")
        void sortieApresSeance() throws Exception {
            long film = creerFilmAuCatalogue(100);
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isCreated());
            envoyer("PUT", "/api/v1/films/" + film, jsonFilm(unique("Film"), 100, dans(5)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Allonger un film au point de chevaucher la séance suivante est refusé")
        void dureeQuiCreeUnChevauchement() throws Exception {
            long salle = creerSalle();
            long film = creerFilmAuCatalogue(100);
            long autre = creerFilmAuCatalogue(100);
            programmer(film, salle, dans(3), "14:00:00").andExpect(status().isCreated());  // fin 15:55
            programmer(autre, salle, dans(3), "16:00:00").andExpect(status().isCreated());
            envoyer("PUT", "/api/v1/films/" + film, jsonFilm(unique("Film"), 120, SORTI))  // fin 16:15
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Modifier un film sans préciser le catalogue le laisse au catalogue")
        void modificationGardeLeCatalogue() throws Exception {
            long film = creerFilmAuCatalogue(100);
            envoyer("PUT", "/api/v1/films/" + film, jsonFilm(unique("Film"), 95, SORTI))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.catalogueId").isNumber());
        }
    }

    // ---------- salles ----------

    @Nested
    @DisplayName("Salles")
    class Salles {

        @Test
        @DisplayName("RG-01 : une salle sans nom est refusée")
        void sansNom() throws Exception {
            envoyer("POST", "/api/v1/salles", "{\"nom\":\"\",\"capacite\":50,\"equipement\":\"IMAX\"}")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("RG-01 : une capacité de 0 est refusée")
        void capaciteNulle() throws Exception {
            envoyer("POST", "/api/v1/salles",
                    "{\"nom\":\"%s\",\"capacite\":0,\"equipement\":\"IMAX\"}".formatted(unique("Salle")))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Une capacité de plus de 1000 places est refusée")
        void capaciteTropGrande() throws Exception {
            envoyer("POST", "/api/v1/salles",
                    "{\"nom\":\"%s\",\"capacite\":1001,\"equipement\":\"IMAX\"}".formatted(unique("Salle")))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Le nom est unique, sans tenir compte des majuscules ni des espaces")
        void nomUnique() throws Exception {
            envoyer("POST", "/api/v1/salles", "{\"nom\":\" salle 1 \",\"capacite\":50,\"equipement\":\"IMAX\"}")
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Équipement inconnu → 400 avec un message clair")
        void equipementInconnu() throws Exception {
            envoyer("POST", "/api/v1/salles",
                    "{\"nom\":\"%s\",\"capacite\":50,\"equipement\":\"LASER\"}".formatted(unique("Salle")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreur").exists());
        }

        @Test
        @DisplayName("RG-05 : une salle qui a des séances ne peut pas être supprimée")
        void suppressionAvecSeances() throws Exception {
            long salle = creerSalle();
            programmer(creerFilmAuCatalogue(100), salle, dans(3), "20:00:00").andExpect(status().isCreated());
            envoyer("DELETE", "/api/v1/salles/" + salle, null).andExpect(status().isConflict());
        }
    }

    // ---------- séances ----------

    @Nested
    @DisplayName("Séances")
    class Seances {

        @Test
        @DisplayName("RG-03 : l'heure de fin = début + durée du film + 15 min")
        void heureDeFin() throws Exception {
            programmer(creerFilmAuCatalogue(100), creerSalle(), dans(3), "20:00:00")
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.dateHeureFin", containsString("21:55")));
        }

        @Test
        @DisplayName("RG-01 : une séance sans film est refusée")
        void sansFilm() throws Exception {
            envoyer("POST", "/api/v1/seances",
                    "{\"salleId\":1,\"date\":\"%s\",\"heure\":\"20:00:00\",\"tarif\":10}".formatted(dans(3)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("RG-02 : film inexistant → « Film introuvable »")
        void filmIntrouvable() throws Exception {
            programmer(99999, creerSalle(), dans(3), "20:00:00")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.erreur").value("Film introuvable"));
        }

        @Test
        @DisplayName("RG-02 : salle inexistante → « Salle introuvable »")
        void salleIntrouvable() throws Exception {
            programmer(creerFilmAuCatalogue(100), 99999, dans(3), "20:00:00")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.erreur").value("Salle introuvable"));
        }

        @Test
        @DisplayName("Un film hors catalogue ne peut pas être programmé")
        void horsCatalogue() throws Exception {
            long film = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, null)));
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("RG-04 : une séance dans le passé est refusée")
        void passe() throws Exception {
            programmer(creerFilmAuCatalogue(100), creerSalle(), dans(-1), "20:00:00")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Un film qui n'est pas encore sorti ne peut pas être programmé")
        void pasEncoreSorti() throws Exception {
            long film = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, dans(14))));
            programmer(film, creerSalle(), dans(20), "20:00:00").andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Une séance commencée ou passée ne peut plus être modifiée")
        void modifierSeancePassee() throws Exception {
            long seance = seancePassee();
            Seance s = seanceRepository.findById(seance).orElseThrow();
            envoyer("PUT", "/api/v1/seances/" + seance,
                    jsonSeance(s.getFilm().getId(), s.getSalle().getId(), dans(3), "20:00:00", "10"))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Une séance commencée ou passée ne peut plus être annulée")
        void annulerSeancePassee() throws Exception {
            envoyer("DELETE", "/api/v1/seances/" + seancePassee(), null).andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Une séance à venir peut être annulée")
        void annulerSeanceAVenir() throws Exception {
            long seance = idDe(programmer(creerFilmAuCatalogue(100), creerSalle(), dans(3), "20:00:00"));
            envoyer("DELETE", "/api/v1/seances/" + seance, null).andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Une séance à plus d'un an est refusée")
        void tropLoin() throws Exception {
            programmer(creerFilmAuCatalogue(100), creerSalle(), LocalDate.now().plusYears(1).plusDays(1), "20:00:00")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("RG-03 : deux séances qui se chevauchent dans la même salle sont refusées")
        void chevauchement() throws Exception {
            long salle = creerSalle();
            long film = creerFilmAuCatalogue(100);
            programmer(film, salle, dans(3), "20:00:00").andExpect(status().isCreated());   // occupée jusqu'à 21:55
            programmer(film, salle, dans(3), "21:30:00").andExpect(status().isConflict());
            programmer(film, salle, dans(3), "18:30:00").andExpect(status().isConflict());  // finit à 20:25
        }

        @Test
        @DisplayName("RG-03 : une séance peut commencer pile à la fin du nettoyage")
        void justeApres() throws Exception {
            long salle = creerSalle();
            long film = creerFilmAuCatalogue(100);
            programmer(film, salle, dans(3), "20:00:00").andExpect(status().isCreated());
            programmer(film, salle, dans(3), "21:55:00").andExpect(status().isCreated());
        }

        @Test
        @DisplayName("RG-03 : même horaire dans deux salles différentes = autorisé")
        void autreSalle() throws Exception {
            long film = creerFilmAuCatalogue(100);
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isCreated());
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Décaler une séance de 10 min ne la fait pas entrer en conflit avec elle-même")
        void decalage() throws Exception {
            long film = creerFilmAuCatalogue(100);
            long salle = creerSalle();
            long seance = idDe(programmer(film, salle, dans(3), "20:00:00"));
            envoyer("PUT", "/api/v1/seances/" + seance, jsonSeance(film, salle, dans(3), "20:10:00", "10"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Tarif à 0 €, à plus de 100 € ou avec 3 décimales = refusé")
        void tarifs() throws Exception {
            long film = creerFilmAuCatalogue(100);
            long salle = creerSalle();
            for (String tarif : new String[]{"0", "-5", "150", "9.999"}) {
                envoyer("POST", "/api/v1/seances", jsonSeance(film, salle, dans(3), "20:00:00", tarif))
                        .andExpect(status().isBadRequest());
            }
        }

        @Test
        @DisplayName("Date impossible (31 février) → 400 avec un message clair")
        void dateImpossible() throws Exception {
            envoyer("POST", "/api/v1/seances",
                    "{\"filmId\":1,\"salleId\":1,\"date\":\"2027-02-31\",\"heure\":\"20:00:00\",\"tarif\":10}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreur").exists());
        }
    }

    // ---------- catalogue ----------

    @Nested
    @DisplayName("Catalogue")
    class Catalogue {

        @Test
        @DisplayName("Un film qui n'est pas encore sorti ne peut pas entrer au catalogue")
        void filmPasSorti() throws Exception {
            long film = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, dans(14))));
            envoyer("POST", "/api/v1/catalogues/add-film/" + film, null)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreur", containsString("sort le")));
        }

        @Test
        @DisplayName("Un film sans date de sortie ne peut pas entrer au catalogue")
        void filmSansSortie() throws Exception {
            long film = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, null)));
            envoyer("POST", "/api/v1/catalogues/add-film/" + film, null).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Un film qui sort aujourd'hui entre au catalogue et peut être programmé")
        void filmSortiAujourdhui() throws Exception {
            long film = idDe(envoyer("POST", "/api/v1/films", jsonFilm(unique("Film"), 100, dans(0))));
            envoyer("POST", "/api/v1/catalogues/add-film/" + film, null).andExpect(status().isOk());
            programmer(film, creerSalle(), dans(1), "20:00:00").andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Créer un film directement au catalogue alors qu'il n'est pas sorti = refusé")
        void creationDirecteAuCatalogue() throws Exception {
            envoyer("POST", "/api/v1/films", """
                    {"title":"%s","duration":100,"releaseDate":"%s","catalogueId":1}""".formatted(unique("Film"), dans(14)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Un film qui a des séances à venir ne peut pas être retiré du catalogue")
        void retraitAvecSeances() throws Exception {
            long film = creerFilmAuCatalogue(100);
            programmer(film, creerSalle(), dans(3), "20:00:00").andExpect(status().isCreated());
            envoyer("DELETE", "/api/v1/catalogues/films/" + film, null).andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Le catalogue ne peut pas être supprimé tant que des séances sont à venir")
        void suppressionCatalogue() throws Exception {
            envoyer("DELETE", "/api/v1/catalogues", null).andExpect(status().isConflict());
        }
    }
}
