package ma.micro.client;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientRepository repository;

    public ClientController(ClientRepository repository) {
        this.repository = repository;
    }

    public record ClientRequest(String nom, int age) {}

    @GetMapping
    public List<Client> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Client get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Client> create(@RequestBody ClientRequest request) {
        if (request.nom() == null || request.nom().isBlank() || request.age() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom ou âge invalide");
        }
        Client client = repository.save(new Client(request.nom(), request.age()));
        return ResponseEntity.created(URI.create("/api/clients/" + client.getId())).body(client);
    }
}
