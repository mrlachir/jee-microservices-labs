package ma.hotel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;
@Entity @Table(name="chambre") @XmlRootElement
public class Chambre {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @NotBlank public String numero;
    @NotBlank public String type;
    @Column(columnDefinition="boolean default true") public Boolean disponible=true;
    @NotNull @DecimalMin("0") public BigDecimal prix;
    @Column(columnDefinition="text") public String notes;
}
