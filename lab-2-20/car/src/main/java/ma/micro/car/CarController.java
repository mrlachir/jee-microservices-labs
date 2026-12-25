package ma.micro.car;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/car")
public class CarController {
    private final CarRepository repository;
    private final RestTemplate rest;

    public CarController(CarRepository repository, RestTemplate rest) {
        this.repository = repository;
        this.rest = rest;
    }

    public record Client(Long id, String nom, int age) {}
    public record CarView(Long id, String marque, String modele, Client client) {}

    @GetMapping
    public List<CarView> all() {
        return repository.findAll().stream().map(this::enrich).toList();
    }

    @GetMapping("/{id}")
    public CarView get(@PathVariable Long id) {
        return enrich(repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    private CarView enrich(Car car) {
        try {
            Client client = rest.getForObject("http://service-client/api/client/{id}", Client.class, car.getClientId());
            return new CarView(car.getId(), car.getMarque(), car.getModele(), client);
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service client inaccessible", error);
        }
    }
}
