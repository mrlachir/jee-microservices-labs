import { useMutation, useQuery } from "@apollo/client";
import { useState } from "react";
import { aujourdhui, formatMontant } from "../format";
import { ADD_TRANSACTION } from "../graphql/mutations";
import { GET_ALL_COMPTES } from "../graphql/queries";
import { libellesComptes, libellesTransactions, TypeTransaction } from "../graphql/types";

export default function TransactionForm() {
    const { data, error } = useQuery(GET_ALL_COMPTES);
    const [compteId, setCompteId] = useState("");
    const [type, setType] = useState(TypeTransaction.DEPOT);
    const [montant, setMontant] = useState("");
    const [date, setDate] = useState(aujourdhui);
    const [message, setMessage] = useState(null);
    const [addTransaction, { loading }] = useMutation(ADD_TRANSACTION, { refetchQueries: "active" });
    const comptes = data?.allComptes ?? [];
    const compteSelectionne = comptes.some((compte) => compte.id === compteId) ? compteId : "";

    async function handleSubmit(event) {
        event.preventDefault();
        setMessage(null);

        /** @type {import("../graphql/interfaces").TransactionRequest} */
        const transactionRequest = { compteId: compteSelectionne, type, montant: Number(montant), date };

        try {
            const { data } = await addTransaction({ variables: { transactionRequest } });
            const operation = data.addTransaction;
            setMessage({
                texte: `${libellesTransactions[operation.type]} enregistré. Nouveau solde : ${formatMontant(operation.compte.solde)}.`,
            });
            setMontant("");
        } catch (error) {
            setMessage({ erreur: true, texte: error.message });
        }
    }

    return (
        <section className="panel" aria-labelledby="titre-operation">
            <h2 id="titre-operation" className="panel-title">Ajouter une transaction</h2>
            {error && <p className="feedback" role="alert">{error.message}</p>}
            <form className="mt-4 grid gap-3 sm:grid-cols-2" onSubmit={handleSubmit}>
                <label className="field-label">
                    Compte à débiter ou créditer
                    <select className="field" value={compteSelectionne} onChange={(event) => setCompteId(event.target.value)} required>
                        <option value="">Choisir un compte</option>
                        {comptes.map((compte) => (
                            <option key={compte.id} value={compte.id}>
                                N° {compte.id} · {libellesComptes[compte.type]} · {formatMontant(compte.solde)}
                            </option>
                        ))}
                    </select>
                </label>
                <label className="field-label">
                    Type d’opération
                    <select className="field" value={type} onChange={(event) => setType(event.target.value)}>
                        {Object.values(TypeTransaction).map((option) => (
                            <option key={option} value={option}>{libellesTransactions[option]}</option>
                        ))}
                    </select>
                </label>
                <label className="field-label">
                    Montant (€)
                    <input className="field" type="number" min="0.01" step="0.01" value={montant}
                        onChange={(event) => setMontant(event.target.value)} placeholder="0,00" required />
                </label>
                <label className="field-label">
                    Date de l’opération
                    <input className="field" type="date" value={date}
                        onChange={(event) => setDate(event.target.value)} required />
                </label>
                <button className="action sm:col-span-2" type="submit" disabled={loading || !compteSelectionne}>
                    {loading ? "Enregistrement…" : "Enregistrer la transaction"}
                </button>
            </form>
            {message && <p className="feedback" role={message.erreur ? "alert" : "status"}>{message.texte}</p>}
        </section>
    );
}
