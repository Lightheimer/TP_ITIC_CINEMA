// la c'est un fichier de demo pour faire les test  en l'absence e backend
const DEMO = (() => {
    const pad = n => String(n).padStart(2, "0");

    // Date locale au format "2026-12-04T20:30:00" (comme LocalDateTime en Java)
    function versIso(d) {
        return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`;
    }
    function jour(decalage, h, m) {
        const d = new Date();
        d.setDate(d.getDate() + decalage);
        d.setHours(h, m, 0, 0);
        return versIso(d);
    }

    const films = [
        { id: 1, titre: "Dune : Deuxième partie", realisateur: "Denis Villeneuve", duree: 166, genre: "Science-fiction", dateSortie: "2024-02-28", synopsis: "Paul Atréides s'allie aux Fremen pour venger sa famille et affronter l'Empire." },
        { id: 2, titre: "Le Comte de Monte-Cristo", realisateur: "Alexandre de La Patellière", duree: 178, genre: "Aventure", dateSortie: "2024-06-28", synopsis: "Trahi et emprisonné à tort, Edmond Dantès prépare une vengeance méthodique." },
        { id: 3, titre: "Vice-Versa 2", realisateur: "Kelsey Mann", duree: 96, genre: "Animation", dateSortie: "2024-06-19", synopsis: "De nouvelles émotions s'installent dans la tête de Riley, devenue adolescente." },
        { id: 4, titre: "Anatomie d'une chute", realisateur: "Justine Triet", duree: 151, genre: "Drame", dateSortie: "2023-08-23", synopsis: "Une écrivaine est soupçonnée de la mort de son mari, retrouvé au pied de leur chalet." },
        { id: 5, titre: "Un p'tit truc en plus", realisateur: "Artus", duree: 99, genre: "Comédie", dateSortie: "2024-05-01", synopsis: "Deux fuyards se cachent dans une colonie de vacances pour adultes en situation de handicap." },
    ];
    const salles = [
        { id: 1, nom: "Grande Salle", capacite: 300, equipement: "IMAX" },
        { id: 2, nom: "Salle Lumière", capacite: 150, equipement: "Dolby Atmos" },
        { id: 3, nom: "Salle Studio", capacite: 80, equipement: "Standard" }
    ];
    const seances = [
        { id: 1, filmId: 1, salleId: 1, dateHeureDebut: jour(0, 21, 0), tarif: 12.5 },
        { id: 2, filmId: 3, salleId: 2, dateHeureDebut: jour(0, 22, 30), tarif: 9.0 },
        { id: 3, filmId: 4, salleId: 3, dateHeureDebut: jour(1, 18, 0), tarif: 10.0 },
        { id: 4, filmId: 2, salleId: 1, dateHeureDebut: jour(1, 20, 0), tarif: 12.5 },
        { id: 5, filmId: 5, salleId: 2, dateHeureDebut: jour(2, 16, 15), tarif: 9.0 }
    ];
    let prochainId = 100;

    const copie = o => JSON.parse(JSON.stringify(o));
    function erreur(message) { throw new Error(message); }
    const heure = iso => iso.slice(11, 16);

    // RG-03 : fin = début + durée du film + 15 min de nettoyage
    function fin(seance) {
        const film = films.find(f => f.id === seance.filmId);
        const d = new Date(seance.dateHeureDebut);
        d.setMinutes(d.getMinutes() + (film ? film.duree : 0) + 15);
        return versIso(d);
    }
    function enrichir(s) {
        const film = films.find(f => f.id === s.filmId);
        const salle = salles.find(x => x.id === s.salleId);
        return { ...s, filmTitre: film ? film.titre : "?", salleNom: salle ? salle.nom : "?", dateHeureFin: fin(s) };
    }

    // RG-01
    function verifierFilm(f) {
        if (!f.titre || !f.titre.trim()) erreur("Le titre est obligatoire.");
        if (!(f.duree > 0)) erreur("La durée doit être supérieure à 0 minute.");
    }
    function verifierSalle(s, idActuel) {
        if (!s.nom || !s.nom.trim()) erreur("Le nom de la salle est obligatoire.");
        if (!(s.capacite > 0)) erreur("La capacité doit être supérieure à 0.");
        if (salles.some(x => x.id !== idActuel && x.nom.toLowerCase() === s.nom.trim().toLowerCase())) erreur("Une salle porte déjà ce nom.");
    }
    // RG-01 à RG-04 pour une séance
    function verifierSeance(s, idActuel) {
        if (!s.filmId) erreur("Le film est obligatoire.");
        if (!s.salleId) erreur("La salle est obligatoire.");
        if (!films.some(f => f.id === s.filmId)) erreur("Film introuvable.");
        if (!salles.some(x => x.id === s.salleId)) erreur("Salle introuvable.");
        if (!s.dateHeureDebut) erreur("La date et l'heure de début sont obligatoires.");
        if (new Date(s.dateHeureDebut) < new Date()) erreur("Impossible de programmer une séance à une date ou une heure déjà passée.");
        if (!(s.tarif >= 0)) erreur("Le tarif doit être positif ou nul.");
        const debut = new Date(s.dateHeureDebut);
        const finS = new Date(fin(s));
        const conflit = seances.find(x => x.id !== idActuel && x.salleId === s.salleId
            && new Date(x.dateHeureDebut) < finS && debut < new Date(fin(x)));
        if (conflit) {
            const titre = films.find(f => f.id === conflit.filmId).titre;
            erreur(`Salle déjà occupée par « ${titre} » de ${heure(conflit.dateHeureDebut)} à ${heure(fin(conflit))} (nettoyage compris).`);
        }
    }

    async function demo(methode, chemin, corps) {
        await new Promise(r => setTimeout(r, 120)); // imite le délai du réseau
        const [chemin2, requete] = chemin.split("?");
        const params = new URLSearchParams(requete || "");
        const morceaux = chemin2.split("/").filter(Boolean);
        const ressource = morceaux[0];
        const id = morceaux[1] ? Number(morceaux[1]) : null;
        const maintenant = new Date();

        if (ressource === "dashboard" && methode === "GET") {
            const aVenir = seances.filter(s => new Date(s.dateHeureDebut) >= maintenant);
            const aujourdHui = aVenir
                .filter(s => new Date(s.dateHeureDebut).toDateString() === maintenant.toDateString())
                .sort((a, b) => a.dateHeureDebut.localeCompare(b.dateHeureDebut))
                .map(enrichir);
            return { nbFilms: films.length, nbSalles: salles.length, nbSeances: aVenir.length, prochainesSeances: aujourdHui };
        }

        if (ressource === "films") {
            if (methode === "GET" && id === null) {
                const titre = (params.get("titre") || "").toLowerCase();
                const genre = params.get("genre") || "";
                return copie(films.filter(f => f.titre.toLowerCase().includes(titre) && (!genre || f.genre === genre)));
            }
            const film = films.find(f => f.id === id);
            if (methode === "GET") return film ? copie(film) : erreur("Film introuvable.");
            if (methode === "POST") { verifierFilm(corps); const nouveau = { ...corps, id: prochainId++ }; films.push(nouveau); return copie(nouveau); }
            if (!film) erreur("Film introuvable.");
            if (methode === "PUT") { verifierFilm(corps); Object.assign(film, corps, { id }); return copie(film); }
            if (methode === "DELETE") {
                if (seances.some(s => s.filmId === id)) erreur("Ce film a des séances programmées : annulez-les avant de le supprimer.");
                films.splice(films.indexOf(film), 1); return null;
            }
        }

        if (ressource === "salles") {
            if (methode === "GET" && id === null) return copie(salles);
            const salle = salles.find(s => s.id === id);
            if (methode === "GET") return salle ? copie(salle) : erreur("Salle introuvable.");
            if (methode === "POST") { verifierSalle(corps, null); const nouvelle = { ...corps, nom: corps.nom.trim(), id: prochainId++ }; salles.push(nouvelle); return copie(nouvelle); }
            if (!salle) erreur("Salle introuvable.");
            if (methode === "PUT") { verifierSalle(corps, id); Object.assign(salle, corps, { id, nom: corps.nom.trim() }); return copie(salle); }
            if (methode === "DELETE") {
                if (seances.some(s => s.salleId === id)) erreur("Cette salle a des séances programmées : annulez-les avant de la supprimer.");
                salles.splice(salles.indexOf(salle), 1); return null;
            }
        }

        if (ressource === "seances") {
            if (methode === "GET" && id === null) {
                const salleId = Number(params.get("salleId")) || null;
                const filmId = Number(params.get("filmId")) || null;
                return seances
                    .filter(s => (!salleId || s.salleId === salleId) && (!filmId || s.filmId === filmId))
                    .sort((a, b) => a.dateHeureDebut.localeCompare(b.dateHeureDebut))
                    .map(enrichir);
            }
            const seance = seances.find(s => s.id === id);
            if (methode === "POST") { verifierSeance(corps, null); const nouvelle = { ...corps, id: prochainId++ }; seances.push(nouvelle); return enrichir(nouvelle); }
            if (!seance) erreur("Séance introuvable.");
            if (methode === "PUT") { verifierSeance(corps, id); Object.assign(seance, corps, { id }); return enrichir(seance); }
            if (methode === "DELETE") { seances.splice(seances.indexOf(seance), 1); return null; }
        }

        erreur(`Adresse inconnue en mode démo : ${methode} ${chemin}`);
    }

    return { demo };
})();

const demo = DEMO.demo;