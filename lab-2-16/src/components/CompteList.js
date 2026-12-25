import { useMutation, useQuery } from "@apollo/client";
import { useState } from "react";
import { formatDate, formatMontant } from "../format";
import { DELETE_COMPTE } from "../graphql/mutations";
import { GET_ALL_COMPTES, GET_COMPTE_BY_ID, GET_COMPTE_BY_TYPE } from "../graphql/queries";
import { libellesComptes, TypeCompte } from "../graphql/types";

export default function CompteList() {
    const [type, setType] = useState("");
    const [compteId, setCompteId] = useState("");
    const [message, setMessage] = useState(null);
    const { data, error, loading } = useQuery(type ? GET_COMPTE_BY_TYPE : GET_ALL_COMPTES, {
        variables: type ? { type } : {},
    });
    const details = useQuery(GET_COMPTE_BY_ID, { variables: { id: compteId }, skip: !compteId });
    const [deleteCompte, { loading: suppression }] = useMutation(DELETE_COMPTE, {
        refetchQueries: "active",
        onQueryUpdated(query) {
            return query.queryName === "GetCompteById" ? false : query.refetch();
        },
    });
    const comptes = (type ? data?.findCompteByType : data?.allComptes) ?? [];
    const compte = details.data?.compteById;

    async function supprimerCompte() {
        if (!window.confirm(`Supprimer le compte n° ${compte.id} ?`)) {
            return;
        }

        setMessage(null);
        try {
            await deleteCompte({ variables: { id: compte.id } });
            setCompteId("");
            setMessage({ texte: `Compte n° ${compte.id} supprimé.` });
        } catch (error) {
            setMessage({ erreur: true, texte: error.message });
        }
    }

    return (
        <section className="panel" aria-labelledby="titre-comptes">
            <div className="flex flex-wrap items-end justify-between gap-3">
                <h2 id="titre-comptes" className="panel-title">Liste des comptes</h2>
                <label className="field-label">
                    Filtrer par type
                    <select className="field py-2" value={type} onChange={(event) => {
                        setType(event.target.value);
                        setCompteId("");
                        setMessage(null);
                    }}>
                        <option value="">Tous les types</option>
                        {Object.values(TypeCompte).map((option) => (
                            <option key={option} value={option}>{libellesComptes[option]}</option>
                        ))}
                    </select>
                </label>
            </div>
            {loading && !data && <p role="status" className="mt-4 text-sm text-slate-600">Chargement des comptes…</p>}
            {error && <p className="feedback" role="alert">{error.message}</p>}
            {!loading && !error && comptes.length === 0 && (
                <p className="mt-4 text-sm text-slate-600">Aucun compte pour ce filtre.</p>
            )}
            <ul className="mt-4 space-y-2">
                {comptes.map((item) => (
                    <li key={item.id}>
                        <button type="button" aria-pressed={compteId === item.id}
                            className="flex w-full flex-wrap items-center justify-between gap-2 rounded-xl border border-emerald-950/10 px-3.5 py-2.5 text-left hover:bg-mint focus-visible:outline-forest aria-pressed:border-forest aria-pressed:bg-mint"
                            onClick={() => {
                                setCompteId(item.id);
                                setMessage(null);
                            }}>
                            <span>
                                <span className="block text-sm font-bold">Compte n° {item.id}</span>
                                <span className="block text-xs text-slate-600">{libellesComptes[item.type]} · {formatDate(item.dateCreation)}</span>
                            </span>
                            <span className="font-bold tabular-nums text-pine">{formatMontant(item.solde)}</span>
                        </button>
                    </li>
                ))}
            </ul>
            {compteId && details.loading && <p role="status" className="mt-3 text-sm text-slate-600">Chargement du détail…</p>}
            {compteId && details.error && <p className="feedback" role="alert">{details.error.message}</p>}
            {compteId && !details.loading && !details.error && compte && (
                <div className="mt-3 flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 pt-3">
                    <div>
                        <h3 className="text-sm font-bold text-pine">Détail du compte n° {compte.id}</h3>
                        <p className="text-sm text-slate-600">
                            {libellesComptes[compte.type]} · {formatDate(compte.dateCreation)} · {formatMontant(compte.solde)}
                        </p>
                    </div>
                    <button type="button" disabled={suppression} onClick={supprimerCompte}
                        className="rounded-lg border border-red-200 px-3 py-2 text-sm font-semibold text-red-800 hover:bg-red-50 disabled:opacity-60">
                        {suppression ? "Suppression…" : "Supprimer"}
                    </button>
                </div>
            )}
            {message && <p className="feedback" role={message.erreur ? "alert" : "status"}>{message.texte}</p>}
        </section>
    );
}
