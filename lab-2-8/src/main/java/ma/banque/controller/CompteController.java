package ma.banque.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import ma.banque.model.Compte;
import ma.banque.repository.CompteRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/banque/comptes", "/api/comptes"})
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class CompteController {
    private final CompteRepository repository;

    public CompteController(CompteRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Lister les comptes")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Compte> all() {
        return repository.findAll();
    }

    @GetMapping(produces = MediaType.APPLICATION_XML_VALUE)
    public CompteList allXml() {
        return new CompteList(repository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compte> get(@PathVariable Long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @PostMapping
    public ResponseEntity<Compte> create(@Valid @RequestBody Compte compte) {
        compte.setId(null);
        Compte saved = repository.save(compte);
        return ResponseEntity.created(URI.create("/api/comptes/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Compte> update(@PathVariable Long id, @Valid @RequestBody Compte compte) {
        return repository.findById(id).map(existing -> {
            existing.setSolde(compte.getSolde());
            existing.setDateCreation(compte.getDateCreation());
            existing.setType(compte.getType());
            return ResponseEntity.ok(repository.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
