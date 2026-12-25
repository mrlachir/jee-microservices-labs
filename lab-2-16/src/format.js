const euro = new Intl.NumberFormat("fr-FR", {
    style: "currency",
    currency: "EUR",
});

export function formatMontant(montant) {
    return euro.format(montant);
}

export function formatDate(date) {
    const [annee, mois, jour] = date.split("-");
    return `${jour}/${mois}/${annee}`;
}

export function aujourdhui() {
    const date = new Date();
    const mois = String(date.getMonth() + 1).padStart(2, "0");
    const jour = String(date.getDate()).padStart(2, "0");
    return `${date.getFullYear()}-${mois}-${jour}`;
}
