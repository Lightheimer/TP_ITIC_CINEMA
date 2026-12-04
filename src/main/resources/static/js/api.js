
/// la c'est le fichier avec les appel backend
// --- CONFIGURATION ---
const API_BASE = "/api";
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
    if (donnees.erreur) return donnees.erreur;     // format {"erreur": "..."}
    if (donnees.message) return donnees.message;   // format par défaut de Spring
    return Object.values(donnees).join(" | ");     // format validation {"champ": "message"}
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

const api = {
    films: {
        lister: filtres => requete("GET", "/films" + parametres(filtres)),
        detail: id => requete("GET", `/films/${id}`),
        creer: film => requete("POST", "/films", film),
        modifier: (id, film) => requete("PUT", `/films/${id}`, film),
        supprimer: id => requete("DELETE", `/films/${id}`)
    },
    salles: {
        lister: () => requete("GET", "/salles"),
        creer: salle => requete("POST", "/salles", salle),
        modifier: (id, salle) => requete("PUT", `/salles/${id}`, salle),
        supprimer: id => requete("DELETE", `/salles/${id}`)
    },
    seances: {
        lister: filtres => requete("GET", "/seances" + parametres(filtres)),
        creer: seance => requete("POST", "/seances", seance),
        modifier: (id, seance) => requete("PUT", `/seances/${id}`, seance),
        supprimer: id => requete("DELETE", `/seances/${id}`)
    },
    dashboard: () => requete("GET", "/dashboard")
};

