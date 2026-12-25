package ma.sync.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@FeignClient(name="service-voiture")
public interface CarFeign {
    @GetMapping("/api/cars/byClient/{id}") List<Car> byClient(@PathVariable("id") long id);
}
