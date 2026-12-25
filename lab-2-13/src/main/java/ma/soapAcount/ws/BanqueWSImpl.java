package ma.soapAcount.ws;

import jakarta.jws.WebService;
import java.util.Date;
import java.util.List;
import ma.soapAcount.model.Compte;
import ma.soapAcount.model.TypeCompte;
import ma.soapAcount.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@WebService(endpointInterface = "ma.soapAcount.ws.BanqueWS", targetNamespace = "http://ws.soapAcount/")
@Transactional
public class BanqueWSImpl implements BanqueWS {
    private final CompteRepository repository;

    public BanqueWSImpl(CompteRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compte> getComptes() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Compte getCompteById(Long id) {
        return id == null ? null : repository.findById(id).orElse(null);
    }

    @Override
    public Compte createCompte(double solde, TypeCompte type) {
        if (!Double.isFinite(solde) || solde < 0 || type == null) {
            throw new IllegalArgumentException("Solde ou type invalide");
        }
        return repository.save(new Compte(solde, new Date(), type));
    }

    @Override
    public boolean deleteCompte(Long id) {
        if (id == null || !repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
