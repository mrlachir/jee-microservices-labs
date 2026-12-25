package ma.micro.voiture;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/voiture")
public class VoitureController {
    private final VoitureRepository repository;
    private final RestTemplate rest;

    public VoitureController(VoitureRepository repository, RestTemplate rest) {
        this.repository = repository;
        this.rest = rest;
    }

    public record Client(Long id, String nom, int age) {}
    public record VoitureView(Long id, String marque, String modele, Client client) {}

    @GetMapping
    public List<VoitureView> all() {
        return repository.findAll().stream().map(this::enrich).toList();
    }

    @GetMapping("/{id}")
    public VoitureView get(@PathVariable Long id) {
        return enrich(repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    private VoitureView enrich(Voiture voiture) {
        try {
            Client client = rest.getForObject("http://service-client/api/client/{id}", Client.class, voiture.getClientId());
            return new VoitureView(voiture.getId(), voiture.getMarque(), voiture.getModele(), client);
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service client inaccessible", error);
        }
    }
}
