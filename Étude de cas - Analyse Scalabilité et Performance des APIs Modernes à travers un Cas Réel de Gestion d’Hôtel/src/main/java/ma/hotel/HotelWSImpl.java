package ma.hotel;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;
import java.util.List;
@Component
@WebService(endpointInterface="ma.hotel.HotelWS",serviceName="HotelService",targetNamespace="http://hotel.ma/")
public class HotelWSImpl implements HotelWS {
    private final HotelService service;
    public HotelWSImpl(HotelService service){this.service=service;}
    public List<Client> listClient(){return service.list("clients").stream().map(Client.class::cast).toList();}
    public Client getClient(long id){return (Client)service.get("clients",id);}
    public Client saveClient(Long id,Client value){return (Client)service.save("clients",id,value);}
    public void deleteClient(long id){service.delete("clients",id);}
    public List<Chambre> listChambre(){return service.list("chambres").stream().map(Chambre.class::cast).toList();}
    public Chambre getChambre(long id){return (Chambre)service.get("chambres",id);}
    public Chambre saveChambre(Long id,Chambre value){return (Chambre)service.save("chambres",id,value);}
    public void deleteChambre(long id){service.delete("chambres",id);}
    public List<Reservation> listReservation(){return service.list("reservations").stream().map(Reservation.class::cast).toList();}
    public Reservation getReservation(long id){return (Reservation)service.get("reservations",id);}
    public Reservation saveReservation(Long id,Reservation value){return (Reservation)service.save("reservations",id,value);}
    public void deleteReservation(long id){service.delete("reservations",id);}
}
