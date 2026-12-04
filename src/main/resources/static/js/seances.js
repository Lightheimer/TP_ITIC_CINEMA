
let films = [];
let catalogue = [];
let salles = [];
let seancesAffichees = [];

document.addEventListener("DOMContentLoaded", async () => {
    // RG-04 : le calendrier ne propose ni date passée, ni date à plus d'un an
    const champDate = document.getElementById("seance-date");
    champDate.min = aujourdhuiIso();
    champDate.max = dansUnAnIso();

    document.getElementById("form-seance").addEventListener("submit", enregistrerSeance);
    document.getElementById("btn-annuler").addEventListener("click", reinitialiserFormulaire);
    document.getElementById("seance-film").addEventListener("change", adapterDateAuFilm);
    ["seance-film", "seance-date", "seance-heure"].forEach(id =>
        document.getElementById(id).addEventListener("change", afficherFinPrevue));
    document.getElementById("filtre-salle").addEventListener("change", chargerPlanning);
    document.getElementById("filtre-film").addEventListener("change", chargerPlanning);

    await chargerListes();
    chargerPlanning();
});

async function chargerListes() {
    try {
        [films, catalogue, salles] = await Promise.all([api.films.lister(), api.catalogue.lister(), api.salles.lister()]);
        remplirSelect("seance-film", catalogue, f => f.id, f => `${f.titre} (${formaterDuree(f.duree)})`, "-- Choisir un film du catalogue --");
        remplirSelect("seance-salle", salles, s => s.id, s => `${s.nom} — ${s.capacite} places`, "-- Choisir une salle --");
        remplirSelect("filtre-film", films, f => f.id, f => f.titre, "Tous les films");
        remplirSelect("filtre-salle", salles, s => s.id, s => s.nom, "Toutes les salles");
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

function dansUnAnIso() {
    const d = new Date();
    d.setFullYear(d.getFullYear() + 1);
    return dateLocaleIso(d);
}

function filmChoisi() {
    return films.find(f => f.id === Number(valeur("seance-film")));
}

// Un film ne peut pas être programmé avant sa date de sortie : le calendrier commence à cette date
function adapterDateAuFilm() {
    const film = filmChoisi();
    const champDate = document.getElementById("seance-date");
    const sortie = film && film.dateSortie;
    champDate.min = sortie && sortie > aujourdhuiIso() ? sortie : aujourdhuiIso();
    document.getElementById("info-sortie").textContent = sortie && sortie > aujourdhuiIso()
        ? `Ce film sort le ${dateFr(sortie)} : programmation possible à partir de cette date.`
        : "";
}

// RG-03 : montre l'heure de fin (durée du film + 15 min de nettoyage)
function afficherFinPrevue() {
    const zone = document.getElementById("fin-prevue");
    const film = filmChoisi();
    if (!film || !valeur("seance-date") || !valeur("seance-heure")) {
        zone.textContent = "";
        return;
    }
    const fin = new Date(`${valeur("seance-date")}T${valeur("seance-heure")}:00`);
    fin.setMinutes(fin.getMinutes() + film.duree + 15);
    zone.textContent = `Salle occupée jusqu'à ${formaterHeure(fin)} (${film.duree} min de film + 15 min de nettoyage).`;
}

async function chargerPlanning() {
    const filtres = { salleId: valeur("filtre-salle"), filmId: valeur("filtre-film") };
    try {
        seancesAffichees = await api.seances.lister(filtres);
        afficherPlanning(seancesAffichees);
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

// Une séance commencée ou terminée ne peut plus être modifiée ni annulée
function estCommencee(s) {
    return new Date(s.dateHeureDebut) <= new Date();
}

function actionsSeance(s) {
    if (estCommencee(s)) {
        const etat = new Date(s.dateHeureFin) > new Date() ? "En cours" : "Passée";
        return `<span class="badge badge-gris">${etat}</span>`;
    }
    return `<button class="btn-secondaire btn-petit" onclick="preparerModification(${s.id})">Modifier</button>
                <button class="btn-danger btn-petit" onclick="annulerSeance(${s.id})">Annuler</button>`;
}

function afficherPlanning(seances) {
    const tbody = document.getElementById("tableau-seances");
    if (seances.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="vide">Aucune séance programmée.</td></tr>`;
        return;
    }
    // Planning dans l'ordre chronologique
    seances.sort((a, b) => new Date(a.dateHeureDebut) - new Date(b.dateHeureDebut));
    tbody.innerHTML = seances.map(s => `
        <tr>
            <td>${formaterDate(s.dateHeureDebut)}</td>
            <td>${formaterHeure(s.dateHeureDebut)} – ${formaterHeure(s.dateHeureFin)}</td>
            <td><strong>${echapper(s.filmTitre)}</strong></td>
            <td>${echapper(s.salleNom)}</td>
            <td>${formaterPrix(s.tarif)}</td>
            <td class="actions">${actionsSeance(s)}</td>
        </tr>`).join("");
}

function preparerModification(id) {
    const s = seancesAffichees.find(x => x.id === id);
    if (!s) return;
    if (estCommencee(s)) {
        notifier("Cette séance a déjà commencé : elle ne peut plus être modifiée.", "erreur");
        return;
    }
    document.getElementById("seance-id").value = s.id;
    document.getElementById("seance-film").value = s.filmId;
    document.getElementById("seance-salle").value = s.salleId;
    document.getElementById("seance-date").value = s.dateHeureDebut.slice(0, 10);
    document.getElementById("seance-heure").value = s.dateHeureDebut.slice(11, 16);
    adapterDateAuFilm();
    document.getElementById("seance-tarif").value = s.tarif;
    document.getElementById("titre-formulaire").textContent = "Modifier la séance";
    document.getElementById("btn-enregistrer").textContent = "Enregistrer les modifications";
    afficherFinPrevue();
    document.getElementById("form-seance").scrollIntoView({ behavior: "smooth" });
}

function reinitialiserFormulaire() {
    document.getElementById("form-seance").reset();
    document.getElementById("seance-id").value = "";
    document.getElementById("titre-formulaire").textContent = "Programmer une séance";
    document.getElementById("btn-enregistrer").textContent = "Programmer la séance";
    document.getElementById("fin-prevue").textContent = "";
    adapterDateAuFilm();
    afficherErreur("erreur-seance", "");
}

async function enregistrerSeance(event) {
    event.preventDefault();
    afficherErreur("erreur-seance", "");

    const id = valeur("seance-id");
    const seance = {
        filmId: Number(valeur("seance-film")) || null,
        salleId: Number(valeur("seance-salle")) || null,
        dateHeureDebut: valeur("seance-date") && valeur("seance-heure") ? `${valeur("seance-date")}T${valeur("seance-heure")}:00` : null,
        tarif: parseFloat(valeur("seance-tarif"))
    };

    // RG-01 et RG-04 côté front (le back vérifie aussi, avec RG-02 et RG-03)
    if (!seance.filmId || !seance.salleId || !seance.dateHeureDebut) {
        afficherErreur("erreur-seance", "Choisissez un film, une salle, une date et une heure.");
        return;
    }
    if (new Date(seance.dateHeureDebut) < new Date()) {
        afficherErreur("erreur-seance", "Impossible de programmer une séance à une date ou une heure déjà passée.");
        return;
    }
    const film = filmChoisi();
    const date = valeur("seance-date");
    if (film && film.dateSortie && date < film.dateSortie) {
        afficherErreur("erreur-seance",
            `« ${film.titre} » sort le ${dateFr(film.dateSortie)} : impossible de le programmer avant cette date.`);
        return;
    }
    if (date > dansUnAnIso()) {
        afficherErreur("erreur-seance", "Une séance ne peut pas être programmée plus d'un an à l'avance.");
        return;
    }
    if (isNaN(seance.tarif) || seance.tarif <= 0 || seance.tarif > 100) {
        afficherErreur("erreur-seance", "Le tarif doit être compris entre 0,01 € et 100 €.");
        return;
    }
    if (Math.abs(Math.round(seance.tarif * 100) - seance.tarif * 100) > 1e-6) {
        afficherErreur("erreur-seance", "Le tarif doit avoir au maximum 2 décimales (ex. 9,50).");
        return;
    }

    await pendantEnvoi("btn-enregistrer", async () => {
        try {
            if (id) {
                await api.seances.modifier(id, seance);
                notifier("Séance modifiée.");
            } else {
                await api.seances.creer(seance);
                notifier("Séance programmée.");
            }
            reinitialiserFormulaire();
            chargerPlanning();
        } catch (e) {
            afficherErreur("erreur-seance", e.message); // ex. RG-03 : salle déjà occupée
        }
    });
}

async function annulerSeance(id) {
    const s = seancesAffichees.find(x => x.id === id);
    if (s && estCommencee(s)) {
        notifier("Cette séance a déjà commencé : elle ne peut plus être annulée.", "erreur");
        return;
    }
    if (!confirmer(`Annuler la séance de « ${s ? s.filmTitre : ""} » ?`)) return;
    try {
        await api.seances.supprimer(id);
        notifier("Séance annulée.");
        chargerPlanning();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}