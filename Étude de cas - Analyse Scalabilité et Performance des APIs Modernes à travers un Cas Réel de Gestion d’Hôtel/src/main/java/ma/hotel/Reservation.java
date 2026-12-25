package ma.hotel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;
@Entity @Table(name="reservation") @XmlRootElement
public class Reservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @NotNull public Long clientId;
    @NotNull public Long chambreId;
    @NotBlank public String debut;
    @NotBlank public String fin;
    @Column(columnDefinition="text") public String notes;
}
