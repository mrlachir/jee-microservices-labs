package ma.micro.voiture;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Voiture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String marque;
    private String modele;
    private Long clientId;

    protected Voiture() {}

    public Voiture(String marque, String modele, Long clientId) {
        this.marque = marque;
        this.modele = modele;
        this.clientId = clientId;
    }

    public Long getId() { return id; }
    public String getMarque() { return marque; }
    public String getModele() { return modele; }
    public Long getClientId() { return clientId; }
}
