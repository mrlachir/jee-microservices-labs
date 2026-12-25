package ma.hotel;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class HotelServiceTest {
    @Test void rejectsReservationWhenEndDoesNotFollowStart(){
        var clients=mock(ClientRepository.class);
        var chambres=mock(ChambreRepository.class);
        var reservations=mock(ReservationRepository.class);
        var validator=mock(Validator.class);
        var reservation=new Reservation();
        reservation.clientId=1L;reservation.chambreId=1L;
        reservation.debut="2026-12-28";reservation.fin="2026-12-25";
        when(validator.validate(reservation)).thenReturn(Set.of());
        var service=new HotelService(clients,chambres,reservations,validator);
        var error=assertThrows(ResponseStatusException.class,()->service.save("reservations",null,reservation));
        assertEquals(400,error.getStatusCode().value());
        verifyNoInteractions(clients,chambres,reservations);
    }
}
