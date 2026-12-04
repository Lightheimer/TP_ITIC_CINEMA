let sallesAffichees = [];

document.addEventListener("DOMContentLoaded", () => {
    remplirSelect("salle-equipement", EQUIPEMENTS, e => e, e => e, null);
    document.getElementById("form-salle").addEventListener("submit", enregistrerSalle);
    document.getElementById("btn-annuler").addEventListener("click", reinitialiserFormulaire);
    chargerSalles();
});

async function chargerSalles() {
    try {
        sallesAffichees = await api.salles.lister();
        afficherSalles(sallesAffichees);
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

function afficherSalles(salles) {
    const tbody = document.getElementById("tableau-salles");
    if (salles.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" class="vide">Aucune salle enregistrée.</td></tr>`;
        return;
    }
    tbody.innerHTML = salles.map(s => `
        <tr>
            <td><strong>${echapper(s.nom)}</strong></td>
            <td>${s.capacite} places</td>
            <td><span class="badge">${echapper(s.equipement || "Standard")}</span></td>
            <td class="actions">
                <button class="btn-secondaire btn-petit" onclick="preparerModification(${s.id})">Modifier</button>
                <button class="btn-danger btn-petit" onclick="supprimerSalle(${s.id})">Supprimer</button>
            </td>
        </tr>`).join("");
}

function preparerModification(id) {
    const s = sallesAffichees.find(x => x.id === id);
    if (!s) return;
    document.getElementById("salle-id").value = s.id;
    document.getElementById("salle-nom").value = s.nom;
    document.getElementById("salle-capacite").value = s.capacite;
    document.getElementById("salle-equipement").value = s.equipement || "Standard";
    document.getElementById("titre-formulaire").textContent = `Modifier « ${s.nom} »`;
    document.getElementById("btn-enregistrer").textContent = "Enregistrer les modifications";
    document.getElementById("form-salle").scrollIntoView({ behavior: "smooth" });
}

function reinitialiserFormulaire() {
    document.getElementById("form-salle").reset();
    document.getElementById("salle-id").value = "";
    document.getElementById("titre-formulaire").textContent = "Ajouter une salle";
    document.getElementById("btn-enregistrer").textContent = "Ajouter la salle";
    afficherErreur("erreur-salle", "");
}

async function enregistrerSalle(event) {
    event.preventDefault();
    afficherErreur("erreur-salle", "");

    const id = valeur("salle-id");
    const salle = {
        nom: valeur("salle-nom").trim(),
        capacite: parseInt(valeur("salle-capacite")) || 0,
        equipement: valeur("salle-equipement")
    };

    // RG-01
    if (!salle.nom || salle.capacite <= 0) {
        afficherErreur("erreur-salle", "Le nom est obligatoire et la capacité doit être supérieure à 0.");
        return;
    }
    if (!EQUIPEMENTS.includes(salle.equipement)) {
        afficherErreur("erreur-salle", "Choisissez un équipement dans la liste.");
        return;
    }
    if (salle.capacite > 1000) {
        afficherErreur("erreur-salle", "La capacité ne peut pas dépasser 1000 places.");
        return;
    }
    // Nom unique : « Salle 1 » et « salle 1 » sont la même salle
    const doublon = sallesAffichees.find(s =>
        s.nom.trim().toLowerCase() === salle.nom.toLowerCase() && String(s.id) !== String(id));
    if (doublon) {
        afficherErreur("erreur-salle", `Une salle s'appelle déjà « ${doublon.nom} ».`);
        return;
    }

    await pendantEnvoi("btn-enregistrer", async () => {
        try {
            if (id) {
                await api.salles.modifier(id, salle);
                notifier("Salle modifiée.");
            } else {
                await api.salles.creer(salle);
                notifier("Salle ajoutée.");
            }
            reinitialiserFormulaire();
            chargerSalles();
        } catch (e) {
            afficherErreur("erreur-salle", e.message);
        }
    });
}

async function supprimerSalle(id) {
    const s = sallesAffichees.find(x => x.id === id);
    if (!confirmer(`Supprimer la salle « ${s ? s.nom : ""} » ?`)) return;
    try {
        await api.salles.supprimer(id);
        notifier("Salle supprimée.");
        chargerSalles();
    } catch (e) {
        notifier(e.message, "erreur"); // RG-05 : refus si la salle a des séances
    }
}
