document.addEventListener("DOMContentLoaded", chargerTableauDeBord);

async function chargerTableauDeBord() {
    try {
        const donnees = await api.dashboard();

        document.getElementById("nb-films").textContent = donnees.nbFilms;
        document.getElementById("nb-salles").textContent = donnees.nbSalles;
        document.getElementById("nb-seances").textContent = donnees.nbSeances;

        const tbody = document.getElementById("prochaines-seances");
        if (donnees.prochainesSeances.length === 0) {
            tbody.innerHTML = `<tr><td colspan="4" class="vide">Plus aucune séance prévue aujourd'hui.</td></tr>`;
            return;
        }
        tbody.innerHTML = donnees.prochainesSeances.map(s => `
            <tr>
                <td>${formaterHeure(s.dateHeureDebut)} – ${formaterHeure(s.dateHeureFin)}</td>
                <td><strong>${echapper(s.filmTitre)}</strong></td>
                <td>${echapper(s.salleNom)}</td>
                <td>${formaterPrix(s.tarif)}</td>
            </tr>`).join("");
    } catch (e) {
        notifier(e.message, "erreur");
    }
}
