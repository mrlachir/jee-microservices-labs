import { gql } from "@apollo/client";

const CHAMPS_COMPTE = gql`
    fragment ChampsCompte on Compte {
        id
        solde
        dateCreation
        type
    }
`;

const CHAMPS_TRANSACTION = gql`
    fragment ChampsTransaction on Transaction {
        id
        type
        montant
        date
        compte {
            id
            solde
            type
        }
    }
`;

export const GET_ALL_COMPTES = gql`
    query GetAllComptes {
        allComptes {
            ...ChampsCompte
        }
    }
    ${CHAMPS_COMPTE}
`;

export const GET_COMPTE_BY_ID = gql`
    query GetCompteById($id: ID!) {
        compteById(id: $id) {
            ...ChampsCompte
        }
    }
    ${CHAMPS_COMPTE}
`;

export const GET_TOTAL_SOLDE = gql`
    query GetTotalSolde {
        totalSolde {
            count
            sum
            average
        }
    }
`;

export const GET_COMPTE_BY_TYPE = gql`
    query GetCompteByType($type: TypeCompte!) {
        findCompteByType(type: $type) {
            ...ChampsCompte
        }
    }
    ${CHAMPS_COMPTE}
`;

export const GET_COMPTE_TRANSACTIONS = gql`
    query GetCompteTransactions($id: ID!) {
        compteTransactions(id: $id) {
            ...ChampsTransaction
        }
    }
    ${CHAMPS_TRANSACTION}
`;

export const GET_ALL_TRANSACTIONS = gql`
    query GetAllTransactions {
        allTransactions {
            ...ChampsTransaction
        }
    }
    ${CHAMPS_TRANSACTION}
`;

export const GET_TRANSACTION_STATS = gql`
    query GetTransactionStats {
        transactionStats {
            count
            sumDepots
            sumRetraits
        }
    }
`;
