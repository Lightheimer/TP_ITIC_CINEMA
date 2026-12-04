
/// la c'est le fichier avec les appel backend
const API_BASE = "/api/v1";
// true c'est pour les donnees fictive que j'ai mis dans le fichier demo
// false c'est pour le backend ( ce que tu fais )
const MODE_DEMO = true;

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
    if (donnees.message) return donnees.message;
    return Object.values(donnees).join(" | ");     /

// ici je construit "?titre=dune&genre=Drame" en ignorant les filtres vides
function parametres(filtres) {
    const p = new URLSearchParams();
    for (const [cle, valeur] of Object.entries(filtres || {})) {
        if (valeur !== "" && valeur !== null && valeur !== undefined) p.append(cle, valeur);
    }
    const texte = p.toString();
    return texte ? "?" + texte : "";
}

//  Traduction entre les noms du back et ceux du front
const EQUIPEMENT_VERS_FRONT = { STANDARD: "Standard", THREE_D: "3D", IMAX: "IMAX", DOLBY_ATMOS: "Dolby Atmos" };
const EQUIPEMENT_VERS_BACK  = { "Standard": "STANDARD", "3D": "THREE_D", "IMAX": "IMAX", "Dolby Atmos": "DOLBY_ATMOS" };

// Film reçu du back vers film du front
function filmVersFront(f) {
    if (MODE_DEMO || !f) return f;
    return {
        id: f.id,
        titre: f.title,
        duree: f.duration,
        genre: f.genre,
        dateSortie: f.releaseDate,
        synopsis: f.description,
        realisateur: f.realisateur || [f.auteurNom, f.auteurLastName].filter(Boolean).join(" ")
    };
}

// Film du front -> film envoyé au back
function filmVersBack(f) {
    if (MODE_DEMO) return f;
    return {
        title: f.titre,
        duration: f.duree,
        genre: f.genre,
        releaseDate: f.dateSortie,
        description: f.synopsis,
        realisateur: f.realisateur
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
    return { ...s, filmTitre: s.filmTitle };
}

// Le back ne sait chercher que par un seul mot : je récupère tous les films
// et je filtre moi-même par titre (contient) et par genre (égal).
async function listerFilms(filtres) {
    if (MODE_DEMO) return requete("GET", "/films" + parametres(filtres));
    const films = (await requete("GET", "/films")).map(filmVersFront);
    const titre = ((filtres && filtres.titre) || "").toLowerCase();
    const genre = (filtres && filtres.genre) || "";
    return films.filter(f => (f.titre || "").toLowerCase().includes(titre) && (!genre || f.genre === genre));
}

// Le back n'a pas d'adresse /dashboard : je calcule les chiffres à partir des 3 listes.
async function calculerTableauDeBord() {
    if (MODE_DEMO) return requete("GET", "/dashboard");
    const [films, salles, seances] = await Promise.all([api.films.lister(), api.salles.lister(), api.seances.lister()]);
    const maintenant = new Date();
    const aVenir = seances.filter(s => new Date(s.dateHeureDebut) >= maintenant);
    const aujourdHui = aVenir
        .filter(s => new Date(s.dateHeureDebut).toDateString() === maintenant.toDateString())
        .sort((a, b) => new Date(a.dateHeureDebut) - new Date(b.dateHeureDebut));
    return { nbFilms: films.length, nbSalles: salles.length, nbSeances: aVenir.length, prochainesSeances: aujourdHui };
}

const api = {
    films: {
        lister: filtres => listerFilms(filtres),
        detail: async id => filmVersFront(await requete("GET", `/films/${id}`)),
        creer: async film => filmVersFront(await requete("POST", "/films", filmVersBack(film))),
        modifier: async (id, film) => filmVersFront(await requete("PUT", `/films/${id}`, filmVersBack(film))),
        supprimer: id => requete("DELETE", `/films/${id}`)
    },
    salles: {
        lister: async () => (await requete("GET", "/salles")).map(salleVersFront),
        creer: async salle => salleVersFront(await requete("POST", "/salles", salleVersBack(salle))),
        modifier: async (id, salle) => salleVersFront(await requete("PUT", `/salles/${id}`, salleVersBack(salle))),
        supprimer: id => requete("DELETE", `/salles/${id}`)
    },
    seances: {
        lister: async filtres => (await requete("GET", "/seances" + parametres(filtres))).map(seanceVersFront),
        creer: async seance => seanceVersFront(await requete("POST", "/seances", seance)),
        modifier: async (id, seance) => seanceVersFront(await requete("PUT", `/seances/${id}`, seance)),
        supprimer: id => requete("DELETE", `/seances/${id}`)
    },
    dashboard: () => calculerTableauDeBord()
};
