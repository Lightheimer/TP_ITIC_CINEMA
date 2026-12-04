
let films = [];
let catalogue = [];
let salles = [];
let seancesAffichees = [];

document.addEventListener("DOMContentLoaded", async () => {
    // RG-04 : le calendrier ne propose pas de date passée
    const auj = new Date();
    document.getElementById("seance-date").min =
        `${auj.getFullYear()}-${String(auj.getMonth() + 1).padStart(2, "0")}-${String(auj.getDate()).padStart(2, "0")}`;

    document.getElementById("form-seance").addEventListener("submit", enregistrerSeance);
    document.getElementById("btn-annuler").addEventListener("click", reinitialiserFormulaire);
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

// RG-03 : montre l'heure de fin (durée du film + 15 min de nettoyage)
function afficherFinPrevue() {
    const zone = document.getElementById("fin-prevue");
    const film = films.find(f => f.id === Number(valeur("seance-film")));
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

function afficherPlanning(seances) {
    const tbody = document.getElementById("tableau-seances");
    if (seances.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="vide">Aucune séance programmée.</td></tr>`;
        return;
    }
    tbody.innerHTML = seances.map(s => `
        <tr>
            <td>${formaterDate(s.dateHeureDebut)}</td>
            <td>${formaterHeure(s.dateHeureDebut)} – ${formaterHeure(s.dateHeureFin)}</td>
            <td><strong>${echapper(s.filmTitre)}</strong></td>
            <td>${echapper(s.salleNom)}</td>
            <td>${formaterPrix(s.tarif)}</td>
            <td class="actions">
                <button class="btn-secondaire btn-petit" onclick="preparerModification(${s.id})">Modifier</button>
                <button class="btn-danger btn-petit" onclick="annulerSeance(${s.id})">Annuler</button>
            </td>
        </tr>`).join("");
}

function preparerModification(id) {
    const s = seancesAffichees.find(x => x.id === id);
    if (!s) return;
    document.getElementById("seance-id").value = s.id;
    document.getElementById("seance-film").value = s.filmId;
    document.getElementById("seance-salle").value = s.salleId;
    document.getElementById("seance-date").value = s.dateHeureDebut.slice(0, 10);
    document.getElementById("seance-heure").value = s.dateHeureDebut.slice(11, 16);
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
    if (isNaN(seance.tarif) || seance.tarif < 0) {
        afficherErreur("erreur-seance", "Le tarif doit être un nombre positif.");
        return;
    }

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
}

async function annulerSeance(id) {
    const s = seancesAffichees.find(x => x.id === id);
    if (!confirmer(`Annuler la séance de « ${s ? s.filmTitre : ""} » ?`)) return;
    try {
        await api.seances.supprimer(id);
        notifier("Séance annulée.");
        chargerPlanning();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}