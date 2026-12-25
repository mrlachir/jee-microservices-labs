package ma.projet.grpc;

import io.grpc.Status;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import ma.projet.grpc.model.CompteEntity;
import ma.projet.grpc.model.CompteRepository;
import ma.projet.grpc.stubs.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CompteGrpcService {
    private final CompteRepository repository;

    public CompteGrpcService(CompteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Compte> all() {
        return repository.findAll().stream().map(this::toMessage).toList();
    }

    @Transactional(readOnly = true)
    public Compte find(String id) {
        if (id.isBlank()) throw Status.INVALID_ARGUMENT.withDescription("id is required").asRuntimeException();
        CompteEntity entity = repository.findById(id).orElseThrow(() ->
                Status.NOT_FOUND.withDescription("Compte introuvable").asRuntimeException());
        return toMessage(entity);
    }

    @Transactional(readOnly = true)
    public SoldeStats stats() {
        List<CompteEntity> comptes = repository.findAll();
        double sum = comptes.stream().mapToDouble(CompteEntity::getSolde).sum();
        return SoldeStats.newBuilder().setCount(comptes.size()).setSum((float) sum)
                .setAverage(comptes.isEmpty() ? 0 : (float) (sum / comptes.size())).build();
    }

    public Compte save(CompteRequest request) {
        if (!Float.isFinite(request.getSolde()) || request.getSolde() < 0
                || request.getType() == TypeCompte.UNRECOGNIZED) {
            throw Status.INVALID_ARGUMENT.withDescription("Solde ou type invalide").asRuntimeException();
        }
        LocalDate date;
        try {
            date = LocalDate.parse(request.getDateCreation());
        } catch (DateTimeParseException error) {
            throw Status.INVALID_ARGUMENT.withDescription("Date attendue au format YYYY-MM-DD").asRuntimeException();
        }
        return toMessage(repository.save(new CompteEntity(request.getSolde(), date, request.getType())));
    }

    private Compte toMessage(CompteEntity entity) {
        return Compte.newBuilder().setId(entity.getId()).setSolde(entity.getSolde())
                .setDateCreation(entity.getDateCreation().toString()).setType(entity.getType()).build();
    }
}
