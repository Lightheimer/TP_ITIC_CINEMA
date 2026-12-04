let filmsDuCatalogue = [];

document.addEventListener("DOMContentLoaded", chargerCatalogue);

async function chargerCatalogue() {
    try {
        filmsDuCatalogue = await api.catalogue.lister();
        afficherCatalogue(filmsDuCatalogue);
    } catch (e) {
        notifier(e.message, "erreur");
    }
}

function afficherCatalogue(films) {
    const grille = document.getElementById("grille-catalogue");
    const resume = document.getElementById("resume-catalogue");
    if (films.length === 0) {
        resume.textContent = "";
        grille.innerHTML = `<p class="vide">Le catalogue est vide. Ajoutez des films depuis la page <a href="films.html">Films</a>.</p>`;
        return;
    }
    resume.textContent = `${films.length} film${films.length > 1 ? "s" : ""} proposé${films.length > 1 ? "s" : ""} aux clients`;
    grille.innerHTML = films.map(f => `
        <article class="carte-film">
            <span class="badge">${echapper(f.genre || "Sans genre")}</span>
            <h3>${echapper(f.titre)}</h3>
            <p class="meta">${echapper(f.realisateur || "Réalisateur non renseigné")} · ${formaterDuree(f.duree)} · ${f.dateSortie ? f.dateSortie.slice(0, 4) : "—"}</p>
            <p class="synopsis">${echapper(f.synopsis || "")}</p>
            <div class="actions">
                <button class="btn-secondaire btn-petit" onclick="retirerFilm(${f.id})">Retirer du catalogue</button>
            </div>
        </article>`).join("");
}

async function retirerFilm(id) {
    const f = filmsDuCatalogue.find(x => x.id === id);
    if (!confirmer(`Retirer « ${f ? f.titre : "ce film"} » du catalogue ?`)) return;
    try {
        await api.catalogue.retirer(id);
        notifier("Film retiré du catalogue.");
        chargerCatalogue();
    } catch (e) {
        notifier(e.message, "erreur");
    }
}
