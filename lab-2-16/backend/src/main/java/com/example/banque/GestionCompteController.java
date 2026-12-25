package com.example.banque;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

@Controller
public class GestionCompteController {

    private final CompteRepository compteRepository;
    private final EntityManager entityManager;

    public GestionCompteController(CompteRepository compteRepository, EntityManager entityManager) {
        this.compteRepository = compteRepository;
        this.entityManager = entityManager;
    }

    @QueryMapping
    public List<Compte> findCompteByType(@Argument TypeCompte type) {
        return entityManager.createQuery(
                        "select c from Compte c where c.type = :type order by c.id", Compte.class)
                .setParameter("type", type)
                .getResultList();
    }

    @MutationMapping
    @Transactional
    public boolean deleteCompte(@Argument long id) {
        if (id <= 0) {
            throw new CompteControllerGraphQL.SaisieInvalide("L’identifiant du compte doit être positif.");
        }

        Compte compte = compteRepository.findForUpdate(id)
                .orElseThrow(() -> new CompteControllerGraphQL.CompteIntrouvable(id));

        // Le verrou empêche l’ajout d’une transaction pendant la suppression.
        List<Long> operations = entityManager.createQuery(
                        "select t.id from Transaction t where t.compte.id = :id", Long.class)
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();
        if (!operations.isEmpty()) {
            throw new CompteControllerGraphQL.SaisieInvalide(
                    "Impossible de supprimer un compte qui possède des transactions.");
        }

        compteRepository.delete(compte);
        return true;
    }
}
