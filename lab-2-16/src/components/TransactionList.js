import { useQuery } from "@apollo/client";
import { useState } from "react";
import { formatDate, formatMontant } from "../format";
import { GET_ALL_COMPTES, GET_ALL_TRANSACTIONS, GET_COMPTE_TRANSACTIONS, GET_TRANSACTION_STATS } from "../graphql/queries";
import { libellesTransactions, TypeTransaction } from "../graphql/types";

export default function TransactionList() {
    const { data: donneesComptes } = useQuery(GET_ALL_COMPTES);
    const [compteId, setCompteId] = useState("");
    const comptes = donneesComptes?.allComptes ?? [];
    const filtre = comptes.some((compte) => compte.id === compteId) ? compteId : "";
    const { data, error, loading } = useQuery(filtre ? GET_COMPTE_TRANSACTIONS : GET_ALL_TRANSACTIONS, {
        variables: filtre ? { id: filtre } : {},
    });
    const stats = useQuery(GET_TRANSACTION_STATS);
    const transactions = (filtre ? data?.compteTransactions : data?.allTransactions) ?? [];
    const totaux = stats.data?.transactionStats;

    return (
        <section className="panel" aria-labelledby="titre-historique">
            <div className="flex flex-wrap items-end justify-between gap-3">
                <h2 id="titre-historique" className="panel-title">Historique des transactions</h2>
                <label className="field-label">
                    Filtrer par compte
                    <select className="field py-2" value={filtre} onChange={(event) => setCompteId(event.target.value)}>
                        <option value="">Tous les comptes</option>
                        {comptes.map((compte) => (
                            <option key={compte.id} value={compte.id}>Compte n° {compte.id}</option>
                        ))}
                    </select>
                </label>
            </div>
            {stats.error && <p className="feedback" role="alert">{stats.error.message}</p>}
            {totaux && (
                <dl aria-label="Totaux de tous les comptes" className="mt-4 grid grid-cols-3 gap-2 rounded-xl bg-canvas px-3 py-2.5">
                    <div>
                        <dt className="text-xs text-slate-600">Opérations</dt>
                        <dd className="text-sm font-bold tabular-nums">{totaux.count}</dd>
                    </div>
                    <div>
                        <dt className="text-xs text-slate-600">Dépôts totaux</dt>
                        <dd className="text-sm font-bold tabular-nums text-forest">{formatMontant(totaux.sumDepots)}</dd>
                    </div>
                    <div>
                        <dt className="text-xs text-slate-600">Retraits totaux</dt>
                        <dd className="text-sm font-bold tabular-nums">{formatMontant(totaux.sumRetraits)}</dd>
                    </div>
                </dl>
            )}
            {loading && !data && <p role="status" className="mt-4 text-sm text-slate-600">Chargement de l’historique…</p>}
            {error && <p role="alert" className="feedback">{error.message}</p>}
            {!loading && !error && transactions.length === 0 && (
                <p className="mt-4 text-sm text-slate-600">Aucune transaction enregistrée.</p>
            )}
            {transactions.length > 0 && (
                <div className="mt-4 overflow-x-auto">
                    <table className="w-full border-collapse text-left text-sm">
                        <caption className="sr-only">Transactions enregistrées</caption>
                        <thead className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                            <tr>
                                <th scope="col" className="py-2 pr-2">Compte</th>
                                <th scope="col" className="py-2 pr-2">Type</th>
                                <th scope="col" className="py-2 pr-2">Date</th>
                                <th scope="col" className="py-2 text-right">Montant</th>
                            </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                            {transactions.map((transaction) => {
                                const depot = transaction.type === TypeTransaction.DEPOT;
                                return (
                                    <tr key={transaction.id}>
                                        <td className="py-2.5 pr-2">N° {transaction.compte.id}</td>
                                        <td className="py-2.5 pr-2">{libellesTransactions[transaction.type]}</td>
                                        <td className="whitespace-nowrap py-2.5 pr-2">{formatDate(transaction.date)}</td>
                                        <td className={`whitespace-nowrap py-2.5 text-right font-bold tabular-nums ${depot ? "text-forest" : "text-ink"}`}>
                                            {depot ? "+" : "−"}{formatMontant(transaction.montant)}
                                        </td>
                                    </tr>
                                );
                            })}
                        </tbody>
                    </table>
                </div>
            )}
        </section>
    );
}
