const champ = document.getElementById("fichier");
const source = document.getElementById("source");
const resultat = document.getElementById("resultat");
const message = document.getElementById("message");
const boutonConvertir = document.getElementById("convertir");
const boutonTelecharger = document.getElementById("telecharger");

const typeChoisi = () => document.querySelector("input[name=type]:checked").value;

function afficher(texte, estErreur = false) {
    message.textContent = texte;
    message.className = estErreur ? "erreur" : "";
}

function effacerResultat() {
    resultat.textContent = "";
    boutonTelecharger.disabled = true;
}

// Changer de sens : on adapte les fichiers acceptés et on repart à zéro
document.querySelectorAll("input[name=type]").forEach(radio => radio.addEventListener("change", () => {
    const entree = typeChoisi().split("-")[0];
    champ.accept = entree === "yaml" ? ".yaml,.yml" : "." + entree;
    champ.value = "";
    source.textContent = "";
    effacerResultat();
    afficher("Choisissez un fichier " + entree.toUpperCase() + ".");
}));

// Importer : afficher le contenu du fichier
champ.addEventListener("change", async () => {
    effacerResultat();
    const fichier = champ.files[0];
    source.textContent = fichier ? await fichier.text() : "";
    afficher(fichier ? "Fichier prêt à être converti." : "Choisissez un fichier.");
});

// Convertir : envoyer le fichier au contrôleur
boutonConvertir.addEventListener("click", async () => {
    if (!champ.files[0]) {
        afficher("Choisissez d'abord un fichier.", true);
        return;
    }
    effacerResultat();
    const donnees = new FormData();
    donnees.append("fichier", champ.files[0]);
    donnees.append("type", typeChoisi());

    try {
        const reponse = await fetch("/api/convertir", { method: "POST", body: donnees });
        const texte = await reponse.text();
        if (!reponse.ok) {
            afficher(texte, true);
            return;
        }
        resultat.textContent = texte;
        boutonTelecharger.disabled = false;
        afficher("Conversion réussie.");
    } catch (e) {
        afficher("Serveur injoignable. Vérifiez que l'application est lancée.", true);
    }
});

// Télécharger le résultat dans un fichier
boutonTelecharger.addEventListener("click", () => {
    const lien = document.createElement("a");
    lien.href = URL.createObjectURL(new Blob([resultat.textContent], { type: "text/plain" }));
    lien.download = "resultat." + typeChoisi().split("-")[1];
    lien.click();
    URL.revokeObjectURL(lien.href);
});