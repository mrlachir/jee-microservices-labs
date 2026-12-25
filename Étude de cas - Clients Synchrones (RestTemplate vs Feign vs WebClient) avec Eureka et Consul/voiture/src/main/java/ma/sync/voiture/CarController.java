package ma.sync.voiture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/cars")
public class CarController {
    public record Car(long id,String marque,String modele,long clientId) {}
    private final long delay;
    private final List<Car> cars=List.of(new Car(1,"Renault","Clio",1),new Car(2,"Dacia","Sandero",2),new Car(3,"Peugeot","208",1));
    public CarController(@Value("${car.delay-ms}") long delay){
        if(delay<0 || delay>2500) throw new IllegalArgumentException("car.delay-ms must be 0..2500");
        this.delay=delay;
    }
    @GetMapping("/byClient/{id}") public List<Car> byClient(@PathVariable long id){
        if(id<1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid client id");
        try {Thread.sleep(delay);} catch(InterruptedException e){
            Thread.currentThread().interrupt();throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Interrupted",e);
        }
        return cars.stream().filter(c->c.clientId()==id).toList();
    }
}
