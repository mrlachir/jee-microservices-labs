package ma.micro.car;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CarController {
    private final CarRepository repository;
    private final WebClient.Builder web;

    public CarController(CarRepository repository, WebClient.Builder web) {
        this.repository = repository;
        this.web = web;
    }

    public record Client(Long id, String nom, int age) {}
    public record CarRequest(String marque, String modele, Long clientId) {}
    public record CarView(Long id, String marque, String modele, Long clientId, Client client) {}

    @GetMapping("/api/cars")
    public List<CarView> all() {
        return repository.findAll().stream().map(this::enrich).toList();
    }

    @GetMapping("/api/cars/byClient/{id}")
    public List<CarView> byClient(@PathVariable Long id) {
        return repository.findByClientId(id).stream().map(this::enrich).toList();
    }

    @PostMapping("/api/cars")
    public ResponseEntity<CarView> create(@RequestBody CarRequest request) {
        if (request.marque() == null || request.marque().isBlank()
                || request.modele() == null || request.modele().isBlank()
                || request.clientId() == null || request.clientId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Voiture invalide");
        }
        Client client = client(request.clientId());
        Car saved = repository.save(new Car(request.marque(), request.modele(), request.clientId()));
        return ResponseEntity.created(URI.create("/api/cars/" + saved.getId()))
                .body(new CarView(saved.getId(), saved.getMarque(), saved.getModele(), saved.getClientId(), client));
    }

    @GetMapping("/api/test/client/{id}")
    public Client client(@PathVariable Long id) {
        try {
            return web.build().get().uri("http://service-client/api/clients/{id}", id)
                    .retrieve().bodyToMono(Client.class).timeout(Duration.ofSeconds(4)).block();
        } catch (WebClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service client inaccessible", error);
        } catch (RuntimeException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service client inaccessible", error);
        }
    }

    private CarView enrich(Car car) {
        return new CarView(car.getId(), car.getMarque(), car.getModele(), car.getClientId(), client(car.getClientId()));
    }
}
