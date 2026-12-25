package ma.hotel;
import jakarta.jws.*;
import java.util.List;
@WebService(name="HotelWS",targetNamespace="http://hotel.ma/")
public interface HotelWS {
    @WebMethod List<Client> listClient();
    @WebMethod Client getClient(long id);
    @WebMethod Client saveClient(Long id,Client value);
    @WebMethod void deleteClient(long id);
    @WebMethod List<Chambre> listChambre();
    @WebMethod Chambre getChambre(long id);
    @WebMethod Chambre saveChambre(Long id,Chambre value);
    @WebMethod void deleteChambre(long id);
    @WebMethod List<Reservation> listReservation();
    @WebMethod Reservation getReservation(long id);
    @WebMethod Reservation saveReservation(Long id,Reservation value);
    @WebMethod void deleteReservation(long id);
}
