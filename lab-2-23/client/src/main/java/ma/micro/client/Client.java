package ma.micro.client;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private int age;

    protected Client() {}

    public Client(String nom, int age) {
        this.nom = nom;
        this.age = age;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public int getAge() { return age; }
}
