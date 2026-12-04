
/// la c'est le fichier avec les appel backend
const API_BASE = "/api/v1";
// true c'est pour les donnees fictive que j'ai mis dans le fichier demo
// false c'est pour le backend ( ce que tu fais )
const MODE_DEMO = false;

// ici jenvoie une requete et retourn le json. En cas d'erreur, lance une Error avec un message lisible.
async function requete(methode, chemin, corps) {
    if (MODE_DEMO) return demo(methode, chemin, corps);

    const options = { method: methode, headers: {} };
    if (corps !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(corps);
    }

    let reponse;
    try {
        reponse = await fetch(API_BASE + chemin, options);
    } catch (e) {
        throw new Error("Serveur injoignable : vérifiez que l'application Spring Boot est lancée.");
    }

    if (reponse.status === 204) return null; // ca c'est quand la suppression est reussie et quil nya plus de contenu
    const texte = await reponse.text();
    let donnees = null;
    try { donnees = texte ? JSON.parse(texte) : null; } catch (e) { donnees = texte; }

    if (!reponse.ok) throw new Error(messageErreur(donnees, reponse.status));
    return donnees;
}

// iic je peaufine la reponse du backend pour la rendre plus jolie et comprehensible avec une phrase
function messageErreur(donnees, statut) {
    if (!donnees) return `Erreur ${statut}`;
    if (typeof donnees === "string") return donnees;
    if (donnees.erreur) return donnees.erreur;
    if (Array.isArray(donnees.errors) && donnees.errors.length) return donnees.errors.map(e => e.defaultMessage).join(" | ");
    if (donnees.message) return donnees.message;
    return Object.values(donnees).join(" | ");
}

// ici je construit "?titre=dune&genre=Drame" en ignorant les filtres vides
function parametres(filtres) {
    const p = new URLSearchParams();
    for (const [cle, valeur] of Object.entries(filtres || {})) {
        if (valeur !== "" && valeur !== null && valeur !== undefined) p.append(cle, valeur);
    }
    const texte = p.toString();
    return texte ? "?" + texte : "";
}

const EQUIPEMENT_VERS_FRONT = { STANDARD: "Standard", THREE_D: "3D", IMAX: "IMAX", DOLBY_ATMOS: "Dolby Atmos" };
const EQUIPEMENT_VERS_BACK  = { "Standard": "STANDARD", "3D": "THREE_D", "IMAX": "IMAX", "Dolby Atmos": "DOLBY_ATMOS" };

function dateIso(d) {
    if (!d) return d;
    const [a, m, j] = String(d).split("-");
    return `${a}-${m.padStart(2, "0")}-${j.padStart(2, "0")}`;
}

function heureComplete(h) {
    if (!h) return h;
    const morceaux = String(h).split(":");
    while (morceaux.length < 3) morceaux.push("00");
    return morceaux.map(x => x.padStart(2, "0")).join(":");
}

function filmVersFront(f) {
    if (MODE_DEMO || !f) return f;
    return {
        id: f.id,
        titre: f.title,
        duree: f.duration,
        genre: f.genre,
        dateSortie: dateIso(f.releaseDate),
        synopsis: f.description,
        realisateur: f.auteur,
        catalogueId: f.catalogueId
    };
}

function filmVersBack(f) {
    if (MODE_DEMO) return f;
    return {
        title: f.titre,
        duration: f.duree,
        genre: f.genre,
        releaseDate: f.dateSortie,
        description: f.synopsis,
        auteur: f.realisateur,
        catalogueId: f.catalogueId
    };
}

function salleVersFront(s) {
    if (MODE_DEMO || !s) return s;
    return { ...s, equipement: EQUIPEMENT_VERS_FRONT[s.equipement] || s.equipement };
}

function salleVersBack(s) {
    if (MODE_DEMO) return s;
    return { ...s, equipement: EQUIPEMENT_VERS_BACK[s.equipement] || s.equipement };
}

function seanceVersFront(s) {
    if (MODE_DEMO || !s) return s;
    return {
        id: s.id,
        filmId: s.filmId,
        filmTitre: s.filmTitle,
        salleId: s.salleId,
        salleNom: s.salleNom,
        dateHeureDebut: `${dateIso(s.date)}T${heureComplete(s.heure)}`,
        dateHeureFin: s.dateHeureFin,
        tarif: s.tarif
    };
}

function seanceVersBack(s) {
    if (MODE_DEMO) return s;
    const [date, heure] = String(s.dateHeureDebut).split("T");
    return {
        filmId: s.filmId,
        salleId: s.salleId,
        date: date,
        heure: heureComplete(heure),
        tarif: s.tarif
    };
}

async function listerFilms(filtres) {
    if (MODE_DEMO) return requete("GET", "/films" + parametres(filtres));
    const films = (await requete("GET", "/films")).map(filmVersFront);
    const titre = ((filtres && filtres.titre) || "").toLowerCase();
    const genre = (filtres && filtres.genre) || "";
    return films.filter(f => (f.titre || "").toLowerCase().includes(titre) && (!genre || f.genre === genre));
}

async function modifierFilm(id, film) {
    if (MODE_DEMO) return requete("PUT", `/films/${id}`, film);
    const actuel = await requete("GET", `/films/${id}`);
    const corps = { ...filmVersBack(film), catalogueId: actuel.catalogueId };
    return filmVersFront(await requete("PUT", `/films/${id}`, corps));
}

async function listerFilmsDuCatalogue() {
    if (MODE_DEMO) return requete("GET", "/films");
    try {
        const catalogue = await requete("GET", "/catalogues");
        return (catalogue.films || []).map(filmVersFront);
    } catch (e) {
        if (e.message === "Catalogue introuvable") return [];
        throw e;
    }
}

async function ajouterFilmAuCatalogue(filmId) {
    if (MODE_DEMO) return null;
    try {
        return await requete("POST", `/catalogues/add-film/${filmId}`);
    } catch (e) {
        if (e.message !== "Catalogue introuvable") throw e;
        await requete("POST", "/catalogues");
        return requete("POST", `/catalogues/add-film/${filmId}`);
    }
}

async function calculerTableauDeBord() {
    if (MODE_DEMO) return requete("GET", "/dashboard");
    const [catalogue, salles, seances] = await Promise.all([api.catalogue.lister(), api.salles.lister(), api.seances.lister()]);
    const maintenant = new Date();
    const aVenir = seances.filter(s => new Date(s.dateHeureDebut) >= maintenant);
    const aujourdHui = aVenir
        .filter(s => new Date(s.dateHeureDebut).toDateString() === maintenant.toDateString())
        .sort((a, b) => new Date(a.dateHeureDebut) - new Date(b.dateHeureDebut));
    return { nbFilms: catalogue.length, nbSalles: salles.length, nbSeances: aVenir.length, prochainesSeances: aujourdHui };
}

const api = {
    films: {
        lister: filtres => listerFilms(filtres),
        detail: async id => filmVersFront(await requete("GET", `/films/${id}`)),
        creer: async film => filmVersFront(await requete("POST", "/films", filmVersBack(film))),
        modifier: (id, film) => modifierFilm(id, film),
        supprimer: id => requete("DELETE", `/films/${id}`)
    },
    catalogue: {
        lister: () => listerFilmsDuCatalogue(),
        ajouter: filmId => ajouterFilmAuCatalogue(filmId),
        retirer: filmId => MODE_DEMO ? null : requete("DELETE", `/catalogues/films/${filmId}`)
    },
    salles: {
        lister: async () => (await requete("GET", "/salles")).map(salleVersFront),
        creer: async salle => salleVersFront(await requete("POST", "/salles", salleVersBack(salle))),
        modifier: async (id, salle) => salleVersFront(await requete("PUT", `/salles/${id}`, salleVersBack(salle))),
        supprimer: id => requete("DELETE", `/salles/${id}`)
    },
    seances: {
        lister: async filtres => (await requete("GET", "/seances" + parametres(filtres))).map(seanceVersFront),
        creer: async seance => seanceVersFront(await requete("POST", "/seances", seanceVersBack(seance))),
        modifier: async (id, seance) => seanceVersFront(await requete("PUT", `/seances/${id}`, seanceVersBack(seance))),
        supprimer: id => requete("DELETE", `/seances/${id}`)
    },
    dashboard: () => calculerTableauDeBord()
};
