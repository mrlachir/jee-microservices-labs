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
class GestionCompteGraphqlTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void filtreLesComptesEtConserveLesOperationsLorsDeLaSuppression() {
        JsonNode comptesCourants = executer("{ findCompteByType(type: COURANT) { id } }");
        assertThat(comptesCourants.at("/data/findCompteByType").size()).isEqualTo(1);
        assertThat(comptesCourants.at("/data/findCompteByType/0/id").asText()).isEqualTo("1");

        JsonNode depot = executer("""
                mutation {
                    addTransaction(transaction: { compteId: 1, montant: 25, date: "2024-11-18", type: DEPOT }) {
                        compte { solde }
                    }
                }
                """);
        assertThat(depot.at("/data/addTransaction/compte/solde").asDouble()).isEqualTo(1525);

        JsonNode refus = executer("mutation { deleteCompte(id: 1) }");
        assertThat(refus.at("/errors/0/extensions/classification").asText()).isEqualTo("BAD_REQUEST");
        assertThat(refus.at("/errors/0/message").asText()).contains("possède des transactions");

        JsonNode suppression = executer("mutation { deleteCompte(id: 2) }");
        assertThat(suppression.at("/data/deleteCompte").asBoolean()).isTrue();

        JsonNode etat = executer("""
                {
                    findCompteByType(type: EPARGNE) { id }
                    compteTransactions(id: 1) { montant }
                    totalSolde { count sum }
                }
                """);
        assertThat(etat.has("errors")).isFalse();
        JsonNode comptesEpargne = etat.at("/data/findCompteByType");
        assertThat(comptesEpargne.isArray()).isTrue();
        assertThat(comptesEpargne).isEmpty();
        assertThat(etat.at("/data/compteTransactions/0/montant").asDouble()).isEqualTo(25);
        assertThat(etat.at("/data/totalSolde/count").asInt()).isEqualTo(1);
    }

    private JsonNode executer(String query) {
        var reponse = http.postForEntity("/graphql", Map.of("query", query), JsonNode.class);
        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        return reponse.getBody();
    }
}
