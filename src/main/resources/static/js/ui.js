 //la cest le fichier ui cest lui qui sert sur toutes les pages

const PAGES = [
    { id: "dashboard", href: "index.html", libelle: "Tableau de bord" },
    { id: "films", href: "films.html", libelle: "Films" },
    { id: "catalogue", href: "catalogue.html", libelle: "Catalogue" },
    { id: "salles", href: "salles.html", libelle: "Salles" },
    { id: "seances", href: "seances.html", libelle: "Séances" }
];
const GENRES = ["Action", "Animation", "Aventure", "Comédie", "Documentaire", "Drame", "Fantastique", "Horreur", "Romance", "Science-fiction", "Thriller"];
const EQUIPEMENTS = ["Standard", "3D", "IMAX", "Dolby Atmos"];

//juste ici c'est le menu c'est la page en sur brillance (grâce à <body data-page="...">)
function afficherMenu() {
    const nav = document.getElementById("menu");
    if (!nav) return;
    const actuelle = document.body.dataset.page;
    nav.innerHTML = PAGES
        .map(p => `<a href="${p.href}" class="${p.id === actuelle ? "actif" : ""}">${p.libelle}</a>`)
        .join("");
}

// Petit message en bas à droite, qui disparaît seul
function notifier(message, type = "succes") {
    const zone = document.getElementById("notifications");
    const div = document.createElement("div");
    div.className = `notif ${type}`;
    div.textContent = message;
    zone.appendChild(div);
    setTimeout(() => div.remove(), 4000);
}

// Affiche (ou cache si message vide) l'erreur sous un formulaire
function afficherErreur(idZone, message) {
    const zone = document.getElementById(idZone);
    zone.textContent = message || "";
    zone.hidden = !message;
}

function confirmer(message) {
    return window.confirm(message);
}

// Protège l'affichage : un titre contenant <script> ne sera pas exécuté
function echapper(texte) {
    return String(texte ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function valeur(id) {
    return document.getElementById(id).value;
}

// Remplit un <select> avec une liste (premierChoix = option vide au début)
function remplirSelect(idSelect, elements, getValeur, getTexte, premierChoix) {
    const select = document.getElementById(idSelect);
    const choixActuel = select.value;
    select.innerHTML = (premierChoix ? `<option value="">${premierChoix}</option>` : "")
        + elements.map(e => `<option value="${getValeur(e)}">${echapper(getTexte(e))}</option>`).join("");
    // On garde le choix précédent seulement s'il existe encore ; sinon le navigateur
    // laisserait le select vide (valeur "") au lieu de choisir la première option
    if ([...select.options].some(o => o.value === choixActuel)) {
        select.value = choixActuel;
    }
}

// Dates au format AAAA-MM-JJ (celui des <input type="date">), à l'heure locale
function dateLocaleIso(d) {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}
function aujourdhuiIso() {
    return dateLocaleIso(new Date());
}
// "2026-12-14" → "14/12/2026"
function dateFr(iso) {
    const [a, m, j] = String(iso).split("-");
    return `${j}/${m}/${a}`;
}

// Un film est sorti si sa date de sortie est connue et n'est pas dans le futur
function estSorti(film) {
    return Boolean(film.dateSortie) && film.dateSortie <= aujourdhuiIso();
}

// Bloque le bouton pendant l'envoi : un double clic ne crée pas deux fois la même chose
async function pendantEnvoi(idBouton, action) {
    const bouton = document.getElementById(idBouton);
    if (bouton.disabled) return;
    bouton.disabled = true;
    try {
        await action();
    } finally {
        bouton.disabled = false;
    }
}

// juste en bas les differents f ormats d'affichage
function formaterDate(iso) {
    return new Date(iso).toLocaleDateString("fr-FR", { weekday: "short", day: "2-digit", month: "short" });
}
function formaterHeure(iso) {
    return new Date(iso).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" });
}
function formaterPrix(prix) {
    return Number(prix).toFixed(2).replace(".", ",") + " €";
}
function formaterDuree(minutes) {
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return h ? `${h} h ${String(m).padStart(2, "0")}` : `${m} min`;
}

document.addEventListener("DOMContentLoaded", afficherMenu);

