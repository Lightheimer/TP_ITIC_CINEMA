let filmsAffiches = [];

document.addEventListener("DOMContentLoaded", () => {
    remplirSelect("film-genre", GENRES, g => g, g => g, "-- Choisir --");
    remplirSelect("recherche-genre", GENRES, g => g, g => g, "Tous les genres");

    document.getElementById("form-film").addEventListener("submit", enregistrerFilm);
    document.getElementById("btn-annuler").addEventListener("click", reinitialiserFormulaire);
    document.getElementById("form-recherche").addEventListener("submit", e => {
        e.preventDefault();
        chargerFilms();
    });
    document.getElementById("btn-tout").addEventListener("click", () => {
        document.getElementById("recherche-titre").value = "";
        document.getElementById("recherche-genre").value = "";
        chargerFilms();
    });

    chargerFilms();
});

async function chargerFilms() {
    const filtres = { titre: valeur("recherche-titre").trim(), genre: valeur("recherche-genre") };
    try {
        filmsAffiches = await api.films.lister(filtres);
        afficherFilms(filmsAffiches);
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

function afficherFilms(films) {
    const grille = document.getElementById("grille-films");
    if (films.length === 0) {
        grille.innerHTML = `<p class="vide">Aucun film trouvé.</p>`;
        return;
    }
    grille.innerHTML = films.map(f => `
        <article class="carte-film">
            <span class="badge">${echapper(f.genre || "Sans genre")}</span>
            ${f.catalogueId ? `<span class="badge">Au catalogue</span>` : ""}
            ${!estSorti(f) ? `<span class="badge badge-gris">${f.dateSortie ? "Sortie le " + dateFr(f.dateSortie) : "Date de sortie à renseigner"}</span>` : ""}
            <h3>${echapper(f.titre)}</h3>
            <p class="meta">${echapper(f.realisateur || "Réalisateur non renseigné")} · ${formaterDuree(f.duree)} · ${f.dateSortie ? f.dateSortie.slice(0, 4) : "—"}</p>
            <p class="synopsis">${echapper(f.synopsis || "")}</p>
            <div class="actions">
                ${f.catalogueId
                    ? `<button class="btn-secondaire btn-petit" onclick="retirerDuCatalogue(${f.id})">Retirer du catalogue</button>`
                    : estSorti(f)
                        ? `<button class="btn-petit" onclick="ajouterAuCatalogue(${f.id})">Ajouter au catalogue</button>`
                        : `<button class="btn-petit" disabled title="${echapper(raisonPasAuCatalogue(f))}">Ajouter au catalogue</button>`}
                <button class="btn-secondaire btn-petit" onclick="voirFilm(${f.id})">Détail</button>
                <button class="btn-secondaire btn-petit" onclick="preparerModification(${f.id})">Modifier</button>
                <button class="btn-danger btn-petit" onclick="supprimerFilm(${f.id})">Supprimer</button>
            </div>
        </article>`).join("");
}

async function voirFilm(id) {
    try {
        const f = await api.films.detail(id);
        document.getElementById("detail-contenu").innerHTML = `
            <span class="badge">${echapper(f.genre || "Sans genre")}</span>
            <h2>${echapper(f.titre)}</h2>
            <p class="meta">${echapper(f.realisateur || "Réalisateur non renseigné")} · ${formaterDuree(f.duree)}
               · sortie ${f.dateSortie ? new Date(f.dateSortie).toLocaleDateString("fr-FR") : "non renseignée"}</p>
            <p>${echapper(f.synopsis || "Pas de synopsis.")}</p>`;
        document.getElementById("detail-film").showModal();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

function preparerModification(id) {
    const f = filmsAffiches.find(x => x.id === id);
    if (!f) return;
    document.getElementById("film-id").value = f.id;
    document.getElementById("film-titre").value = f.titre;
    document.getElementById("film-realisateur").value = f.realisateur || "";
    document.getElementById("film-duree").value = f.duree;
    document.getElementById("film-genre").value = f.genre || "";
    document.getElementById("film-date").value = f.dateSortie || "";
    document.getElementById("film-synopsis").value = f.synopsis || "";
    document.getElementById("titre-formulaire").textContent = `Modifier « ${f.titre} »`;
    document.getElementById("btn-enregistrer").textContent = "Enregistrer les modifications";
    document.getElementById("form-film").scrollIntoView({ behavior: "smooth" });
}

function reinitialiserFormulaire() {
    document.getElementById("form-film").reset();
    document.getElementById("film-id").value = "";
    document.getElementById("titre-formulaire").textContent = "Ajouter un film";
    document.getElementById("btn-enregistrer").textContent = "Ajouter le film";
    afficherErreur("erreur-film", "");
}

async function enregistrerFilm(event) {
    event.preventDefault();
    afficherErreur("erreur-film", "");

    const id = valeur("film-id");
    const film = {
        titre: valeur("film-titre").trim(),
        realisateur: valeur("film-realisateur").trim(),
        duree: parseInt(valeur("film-duree")) || 0,
        genre: valeur("film-genre") || null,
        dateSortie: valeur("film-date") || null,
        synopsis: valeur("film-synopsis").trim()
    };

    // RG-01, vérifiée aussi côté front pour un retour immédiat
    if (!film.titre ) {
        afficherErreur("erreur-film", "Le titre est obligatoire ");
        return;
    }
    if (film.duree <= 0) {
        afficherErreur("erreur-film", "la durée doit être supérieure à 0 minute.");
        return;
    }

    if (film.titre.length > 150) {
        afficherErreur("erreur-film", "Le titre ne doit pas dépasser 150 caractères.");
        return;
    }
    if (film.duree > 600) {
        afficherErreur("erreur-film", "La durée ne peut pas dépasser 600 minutes (10 h).");
        return;
    }
    if (film.dateSortie && film.dateSortie < "1888-01-01") {
        afficherErreur("erreur-film", "Date de sortie invalide : elle ne peut pas être antérieure à 1888.");
        return;
    }
    // Un film du catalogue doit rester un film déjà sorti
    const actuel = filmsAffiches.find(x => String(x.id) === String(id));
    if (actuel && actuel.catalogueId && !estSorti(film)) {
        afficherErreur("erreur-film",
            "Ce film est au catalogue : sa date de sortie doit être renseignée et déjà passée. Retirez-le d'abord du catalogue.");
        return;
    }

    await pendantEnvoi("btn-enregistrer", async () => {
        try {
            if (id) {
                await api.films.modifier(id, film);
                notifier("Film modifié.");
            } else {
                await api.films.creer(film);
                notifier("Film ajouté à la liste.");
            }
            reinitialiserFormulaire();
            chargerFilms();
        } catch (e) {
            afficherErreur("erreur-film", e.message);
        }
    });
}

async function supprimerFilm(id) {
    const f = filmsAffiches.find(x => x.id === id);
    if (!confirmer(`Supprimer « ${f ? f.titre : "ce film"} » de la liste des films ?`)) return;
    try {
        await api.films.supprimer(id);
        notifier("Film supprimé.");
        chargerFilms();
    } catch (e) {
        notifier(e.message, "erreur"); // RG-05 : refus si le film a des séances
    }
}

// Seul un film déjà sorti peut entrer au catalogue
function raisonPasAuCatalogue(f) {
    return f.dateSortie
        ? `« ${f.titre} » sort le ${dateFr(f.dateSortie)} : il pourra être ajouté au catalogue à partir de cette date.`
        : `Renseignez la date de sortie de « ${f.titre} » avant de l'ajouter au catalogue.`;
}

async function ajouterAuCatalogue(id) {
    const f = filmsAffiches.find(x => x.id === id);
    if (f && !estSorti(f)) {
        notifier(raisonPasAuCatalogue(f), "erreur");
        return;
    }
    try {
        await api.catalogue.ajouter(id);
        notifier("Film ajouté au catalogue.");
        chargerFilms();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

async function retirerDuCatalogue(id) {
    const f = filmsAffiches.find(x => x.id === id);
    if (!confirmer(`Retirer « ${f ? f.titre : "ce film"} » du catalogue ?`)) return;
    try {
        await api.catalogue.retirer(id);
        notifier("Film retiré du catalogue.");
        chargerFilms();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}
