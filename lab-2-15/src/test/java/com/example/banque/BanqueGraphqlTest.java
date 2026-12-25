package com.example.banque;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BanqueGraphqlTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void gestionDesComptesEtDesTransactions() {
        JsonNode initial = data("""
                query ($id: ID) {
                    allComptes { id solde dateCreation type }
                    compteById(id: $id) { id solde type }
                    transactionStats { count sumDepots sumRetraits }
                }
                """, Map.of("id", "1"));
        assertThat(initial.path("allComptes").size()).isEqualTo(2);
        assertThat(initial.at("/allComptes/0/dateCreation").asText()).isEqualTo("2024-11-18");
        assertThat(initial.at("/compteById/solde").asDouble()).isEqualTo(1500);
        assertThat(initial.at("/transactionStats/count").asInt()).isZero();
        assertThat(initial.at("/transactionStats/sumDepots").asDouble()).isZero();
        assertThat(initial.at("/transactionStats/sumRetraits").asDouble()).isZero();

        JsonNode saved = data("""
                mutation {
                    saveCompte(compte: { solde: 2000.00, dateCreation: "2024/11/18", type: EPARGNE }) {
                        id solde dateCreation type
                    }
                }
                """, Map.of()).path("saveCompte");
        assertThat(saved.path("id").asText()).isEqualTo("3");
        assertThat(saved.path("dateCreation").asText()).isEqualTo("2024-11-18");
        assertThat(saved.path("type").asText()).isEqualTo("EPARGNE");

        JsonNode operations = data("""
                mutation {
                    depot: addTransaction(transaction: { compteId: 1, montant: 500.25, date: "2024/11/18", type: DEPOT }) {
                        id compte { id solde }
                    }
                    retrait: addTransaction(transaction: { compteId: 1, montant: 100.10, date: "2024-11-19", type: RETRAIT }) {
                        id compte { id solde }
                    }
                }
                """, Map.of());
        assertThat(operations.at("/depot/compte/solde").asDouble()).isEqualTo(2000.25);
        assertThat(operations.at("/retrait/compte/solde").asDouble()).isEqualTo(1900.15);

        assertError("{ compteById(id: 999) { id } }", "NOT_FOUND", "Compte 999 introuvable.");
        assertError("""
                mutation {
                    addTransaction(transaction: { compteId: 1, montant: 0.001, date: "2024-11-18", type: DEPOT }) { id }
                }
                """, "BAD_REQUEST", "Les valeurs monétaires acceptent 13 chiffres entiers et 2 décimales au maximum.");
        assertError("""
                mutation {
                    addTransaction(transaction: { compteId: 1, montant: 50, date: "2024-02-30", type: RETRAIT }) { id }
                }
                """, "BAD_REQUEST", "Date invalide. Utilisez AAAA-MM-JJ ou AAAA/MM/JJ.");
        assertError("""
                mutation {
                    addTransaction(transaction: { compteId: 1, montant: 9999999999999.99,
                                                  date: "2024-11-19", type: DEPOT }) { id }
                }
                """, "BAD_REQUEST", "Les valeurs monétaires acceptent 13 chiffres entiers et 2 décimales au maximum.");

        JsonNode etat = data("""
                {
                    compteById(id: 1) { solde }
                    compteTransactions(id: 1) { montant date type }
                    compteSansTransactions: compteTransactions(id: 2) { id }
                    allTransactions { compte { id solde } }
                    totalSolde { count sum average }
                    transactionStats { count sumDepots sumRetraits }
                }
                """, Map.of());
        assertThat(etat.at("/compteById/solde").asDouble()).isEqualTo(1900.15);
        assertThat(etat.path("compteTransactions").size()).isEqualTo(2);
        assertThat(etat.at("/compteTransactions/0/date").asText()).isEqualTo("2024-11-18");
        assertThat(etat.at("/compteTransactions/1/type").asText()).isEqualTo("RETRAIT");
        assertThat(etat.path("compteSansTransactions").isEmpty()).isTrue();
        assertThat(etat.at("/allTransactions/1/compte/id").asText()).isEqualTo("1");
        assertThat(etat.at("/allTransactions/1/compte/solde").asDouble()).isEqualTo(1900.15);
        assertThat(etat.at("/totalSolde/count").asInt()).isEqualTo(3);
        assertThat(etat.at("/totalSolde/sum").asDouble()).isEqualTo(6900.15);
        assertThat(etat.at("/totalSolde/average").asDouble()).isEqualTo(2300.05);
        assertThat(etat.at("/transactionStats/count").asInt()).isEqualTo(2);
        assertThat(etat.at("/transactionStats/sumDepots").asDouble()).isEqualTo(500.25);
        assertThat(etat.at("/transactionStats/sumRetraits").asDouble()).isEqualTo(100.10);
    }

    @Test
    void interfacesLocalesAccessibles() {
        assertThat(http.getForEntity("/graphiql", String.class).getBody()).contains("GraphiQL");
        var console = http.getForEntity("/h2-console/", String.class);
        assertThat(console.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(console.getBody()).contains("H2 Console");
    }

    private JsonNode data(String query, Map<String, String> variables) {
        JsonNode body = executer(query, variables);
        assertThat(body.has("errors")).as("%s", body).isFalse();
        return body.path("data");
    }

    private void assertError(String query, String classification, String message) {
        JsonNode error = executer(query, Map.of()).at("/errors/0");
        assertThat(error.at("/extensions/classification").asText()).isEqualTo(classification);
        assertThat(error.path("message").asText()).isEqualTo(message);
    }

    private JsonNode executer(String query, Map<String, String> variables) {
        var response = http.postForEntity("/graphql", Map.of("query", query, "variables", variables), JsonNode.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }
}
