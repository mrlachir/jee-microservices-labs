package ma.hotel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;
@Entity @Table(name="client") @XmlRootElement
public class Client {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @NotBlank public String nom;
    public String prenom;
    public String telephone;
    @NotBlank @Email public String email;
    @Column(columnDefinition="text") public String notes;
}
