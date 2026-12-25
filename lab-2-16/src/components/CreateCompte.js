import { useMutation } from "@apollo/client";
import { useState } from "react";
import { aujourdhui } from "../format";
import { SAVE_COMPTE } from "../graphql/mutations";
import { libellesComptes, TypeCompte } from "../graphql/types";

export default function CreateCompte() {
    const [solde, setSolde] = useState("");
    const [type, setType] = useState(TypeCompte.COURANT);
    const [dateCreation, setDateCreation] = useState(aujourdhui);
    const [message, setMessage] = useState(null);
    const [saveCompte, { loading }] = useMutation(SAVE_COMPTE, { refetchQueries: "active" });

    async function handleSubmit(event) {
        event.preventDefault();
        setMessage(null);

        /** @type {import("../graphql/interfaces").CompteRequest} */
        const compte = { solde: Number(solde), dateCreation, type };

        try {
            const { data } = await saveCompte({ variables: { compte } });
            setMessage({ texte: `Compte n° ${data.saveCompte.id} créé.` });
            setSolde("");
            setType(TypeCompte.COURANT);
            setDateCreation(aujourdhui());
        } catch (error) {
            setMessage({ erreur: true, texte: error.message });
        }
    }

    return (
        <section className="panel" aria-labelledby="titre-creation">
            <h2 id="titre-creation" className="panel-title">Créer un compte</h2>
            <form className="mt-4 grid gap-3 sm:grid-cols-2" onSubmit={handleSubmit}>
                <label className="field-label">
                    Solde initial (€)
                    <input className="field" type="number" step="0.01" value={solde}
                        onChange={(event) => setSolde(event.target.value)} placeholder="0,00" required />
                </label>
                <label className="field-label">
                    Type de compte
                    <select className="field" value={type} onChange={(event) => setType(event.target.value)}>
                        {Object.values(TypeCompte).map((option) => (
                            <option key={option} value={option}>{libellesComptes[option]}</option>
                        ))}
                    </select>
                </label>
                <label className="field-label">
                    Date de création
                    <input className="field" type="date" value={dateCreation}
                        onChange={(event) => setDateCreation(event.target.value)} required />
                </label>
                <button className="action self-end" type="submit" disabled={loading}>
                    {loading ? "Création…" : "Créer le compte"}
                </button>
            </form>
            {message && <p className="feedback" role={message.erreur ? "alert" : "status"}>{message.texte}</p>}
        </section>
    );
}
