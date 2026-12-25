package com.example.banque;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {

    private static final BigDecimal LIMITE_MONTANT = new BigDecimal("10000000000000");
    private static final DateTimeFormatter FORMAT_AVEC_BARRES =
            DateTimeFormatter.ofPattern("uuuu/MM/dd").withResolverStyle(ResolverStyle.STRICT);

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll(Sort.by("id"));
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        if (id == null || id <= 0) {
            throw new SaisieInvalide("L’identifiant du compte doit être positif.");
        }

        return compteRepository.findById(id)
                .orElseThrow(() -> new CompteIntrouvable(id));
    }

    @QueryMapping
    public CompteRepository.SoldeStats totalSolde() {
        return compteRepository.calculerStats();
    }

    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest compteRequest) {
        BigDecimal solde = verifierMontant(BigDecimal.valueOf(compteRequest.solde()));
        Date dateCreation = Date.valueOf(lireDate(compteRequest.dateCreation()));

        Compte compte = new Compte(null, solde.doubleValue(), dateCreation, compteRequest.type());
        return compteRepository.save(compte);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = compteById(id);
        return transactionRepository.findByCompteOrderByIdAsc(compte);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAllByOrderByIdAsc();
    }

    @QueryMapping
    public TransactionRepository.TransactionStats transactionStats() {
        return transactionRepository.calculerStats();
    }

    @MutationMapping
    @Transactional
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transactionRequest) {
        long compteId = transactionRequest.compteId();
        if (compteId <= 0) {
            throw new SaisieInvalide("L’identifiant du compte doit être positif.");
        }
        if (transactionRequest.montant() <= 0) {
            throw new SaisieInvalide("Le montant de la transaction doit être strictement positif.");
        }

        BigDecimal montant = verifierMontant(BigDecimal.valueOf(transactionRequest.montant()));
        LocalDate date = lireDate(transactionRequest.date());
        TypeTransaction type = transactionRequest.type();

        // Le verrou empêche deux opérations de modifier le même solde en même temps.
        Compte compte = compteRepository.findForUpdate(compteId)
                .orElseThrow(() -> new CompteIntrouvable(compteId));

        // Le dépôt et le retrait sont calculés avec des décimales pour conserver les centimes.
        BigDecimal solde = BigDecimal.valueOf(compte.getSolde());
        if (type == TypeTransaction.DEPOT) {
            solde = solde.add(montant);
        } else {
            solde = solde.subtract(montant);
        }
        compte.setSolde(verifierMontant(solde).doubleValue());

        Transaction transaction = new Transaction(montant, date, type, compte);
        return transactionRepository.save(transaction);
    }

    @SchemaMapping(typeName = "Compte")
    public String dateCreation(Compte compte) {
        return new Date(compte.getDateCreation().getTime()).toLocalDate().toString();
    }

    @SchemaMapping(typeName = "Transaction")
    public String date(Transaction transaction) {
        return transaction.getDate().toString();
    }

    private static BigDecimal verifierMontant(BigDecimal montant) {
        if (montant.stripTrailingZeros().scale() > 2 || montant.abs().compareTo(LIMITE_MONTANT) >= 0) {
            throw new SaisieInvalide(
                    "Les valeurs monétaires acceptent 13 chiffres entiers et 2 décimales au maximum."
            );
        }

        return montant.setScale(2);
    }

    private static LocalDate lireDate(String date) {
        DateTimeFormatter format = date.contains("/") ? FORMAT_AVEC_BARRES : DateTimeFormatter.ISO_LOCAL_DATE;

        try {
            return LocalDate.parse(date, format);
        } catch (DateTimeParseException ex) {
            throw new SaisieInvalide("Date invalide. Utilisez AAAA-MM-JJ ou AAAA/MM/JJ.");
        }
    }

    public record CompteRequest(double solde, String dateCreation, TypeCompte type) {
    }

    public record TransactionRequest(long compteId, double montant, String date, TypeTransaction type) {
    }

    static final class SaisieInvalide extends RuntimeException {
        SaisieInvalide(String message) {
            super(message);
        }
    }

    static final class CompteIntrouvable extends RuntimeException {
        CompteIntrouvable(long id) {
            super("Compte " + id + " introuvable.");
        }
    }
}
