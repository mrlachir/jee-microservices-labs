package ma.hotel;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
@Service @Transactional
public class HotelService {
    private final ClientRepository clients;
    private final ChambreRepository chambres;
    private final ReservationRepository reservations;
    private final Validator validator;
    public HotelService(ClientRepository clients,ChambreRepository chambres,ReservationRepository reservations,Validator validator){
        this.clients=clients;this.chambres=chambres;this.reservations=reservations;this.validator=validator;
    }
    private JpaRepository<?,Long> repo(String type){
        return switch(type){
            case "clients" -> clients;
            case "chambres" -> chambres;
            case "reservations" -> reservations;
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unknown resource");
        };
    }
    @Transactional(readOnly=true) public List<?> list(String type){return repo(type).findAll();}
    @Transactional(readOnly=true) public Object get(String type,long id){
        return repo(type).findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Resource not found"));
    }
    public Object save(String type,Long id,Object value){
        var violations=validator.validate(value);
        if(!violations.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,violations.iterator().next().getMessage());
        if(id!=null) get(type,id);
        if(value instanceof Client c){c.id=id;return clients.save(c);}
        if(value instanceof Chambre c){if(c.disponible==null)c.disponible=true;c.id=id;return chambres.save(c);}
        if(value instanceof Reservation r){
            try {
                if(!LocalDate.parse(r.fin).isAfter(LocalDate.parse(r.debut))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"fin must follow debut");
            } catch(DateTimeParseException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dates must use YYYY-MM-DD");}
            get("clients",r.clientId);get("chambres",r.chambreId);
            r.id=id;return reservations.save(r);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown resource");
    }
    public void delete(String type,long id){
        get(type,id);
        if(type.equals("clients") && reservations.findAll().stream().anyMatch(r->r.clientId==id)
            || type.equals("chambres") && reservations.findAll().stream().anyMatch(r->r.chambreId==id))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Resource has reservations");
        repo(type).deleteById(id);
    }
}
