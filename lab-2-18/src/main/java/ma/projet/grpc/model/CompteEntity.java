package ma.projet.grpc.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.time.LocalDate;
import java.util.UUID;
import ma.projet.grpc.stubs.TypeCompte;

@Entity
public class CompteEntity {
    @Id
    private String id;
    private float solde;
    private LocalDate dateCreation;
    @Enumerated(EnumType.STRING)
    private TypeCompte type;

    protected CompteEntity() {}

    public CompteEntity(float solde, LocalDate dateCreation, TypeCompte type) {
        this.id = UUID.randomUUID().toString();
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }

    public String getId() { return id; }
    public float getSolde() { return solde; }
    public LocalDate getDateCreation() { return dateCreation; }
    public TypeCompte getType() { return type; }
}
