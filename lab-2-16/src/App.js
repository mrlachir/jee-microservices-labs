import { ApolloProvider, useQuery } from "@apollo/client";
import { client } from "./apollo/client";
import CompteList from "./components/CompteList";
import CreateCompte from "./components/CreateCompte";
import TransactionForm from "./components/TransactionForm";
import TransactionList from "./components/TransactionList";
import { formatMontant } from "./format";
import { GET_TOTAL_SOLDE } from "./graphql/queries";

function Apercu() {
    const { data, error, loading } = useQuery(GET_TOTAL_SOLDE);
    const stats = data?.totalSolde;

    return (
        <section className="mb-7 rounded-2xl bg-pine px-6 py-6 text-white sm:px-8" aria-labelledby="titre-apercu">
            <h1 id="titre-apercu" className="text-2xl font-bold tracking-tight sm:text-3xl">
                Gestion des comptes et transactions
            </h1>
            <dl className="mt-5 grid gap-2.5 sm:grid-cols-3" aria-busy={loading}>
                <div className="rounded-xl bg-white/10 px-4 py-3">
                    <dt className="text-sm font-medium text-emerald-100">Solde total</dt>
                    <dd className="mt-1 text-2xl font-bold tabular-nums">{stats ? formatMontant(stats.sum) : "—"}</dd>
                </div>
                <div className="rounded-xl bg-white/10 px-4 py-3">
                    <dt className="text-sm font-medium text-emerald-100">Nombre de comptes</dt>
                    <dd className="mt-1 text-2xl font-bold tabular-nums">{stats ? stats.count : "—"}</dd>
                </div>
                <div className="rounded-xl bg-white/10 px-4 py-3">
                    <dt className="text-sm font-medium text-emerald-100">Solde moyen</dt>
                    <dd className="mt-1 text-2xl font-bold tabular-nums">{stats ? formatMontant(stats.average) : "—"}</dd>
                </div>
            </dl>
            {error && (
                <p role="alert" className="mt-4 text-sm text-amber-100">
                    API inaccessible. Vérifiez que le backend du Lab 16 est démarré, puis rechargez la page.
                </p>
            )}
        </section>
    );
}

export default function App() {
    return (
        <ApolloProvider client={client}>
            <header className="border-b border-emerald-950/10 bg-white">
                <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-2 px-5 py-3 sm:px-6">
                    <span className="text-lg font-bold tracking-tight text-pine">Banque</span>
                    <nav aria-label="Navigation principale" className="flex gap-5 text-sm font-semibold text-forest">
                        <a className="hover:underline" href="#comptes">Comptes</a>
                        <a className="hover:underline" href="#transactions">Transactions</a>
                    </nav>
                </div>
            </header>

            <main className="mx-auto max-w-6xl px-5 py-6 sm:px-6 lg:py-8">
                <Apercu />
                <div className="grid grid-cols-1 gap-5 lg:grid-cols-2 lg:gap-6">
                    <div id="comptes" className="min-w-0 space-y-5">
                        <CreateCompte />
                        <CompteList />
                    </div>
                    <div id="transactions" className="min-w-0 space-y-5">
                        <TransactionForm />
                        <TransactionList />
                    </div>
                </div>
            </main>
        </ApolloProvider>
    );
}
