package ma.banque.retrofit;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

@Root(name = "compte", strict = false)
public class Compte {
    @Element(required = false)
    public Long id;
    @Element
    public double solde;
    @Element
    public String dateCreation;
    @Element
    public TypeCompte type;

    public Compte() {}

    public Compte(double solde, String dateCreation, TypeCompte type) {
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }
}
