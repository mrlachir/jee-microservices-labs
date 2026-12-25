package ma.banque.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.GenericEntity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import ma.banque.model.Compte;
import ma.banque.repository.CompteRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Path("/banque/comptes")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Transactional
public class CompteResource {
    private final CompteRepository repository;

    public CompteResource(CompteRepository repository) {
        this.repository = repository;
    }

    @GET
    public GenericEntity<List<Compte>> all() {
        return new GenericEntity<List<Compte>>(repository.findAll()) {};
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return repository.findById(id)
                .map(compte -> Response.ok(compte).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Compte compte) {
        if (!valid(compte)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        compte.setId(null);
        Compte saved = repository.save(compte);
        return Response.created(URI.create("/banque/comptes/" + saved.getId())).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Compte compte) {
        if (!valid(compte)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        return repository.findById(id).map(existing -> {
            existing.setSolde(compte.getSolde());
            existing.setDateCreation(compte.getDateCreation());
            existing.setType(compte.getType());
            return Response.ok(repository.save(existing)).build();
        }).orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!repository.existsById(id)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        repository.deleteById(id);
        return Response.noContent().build();
    }

    private boolean valid(Compte compte) {
        return compte != null && Double.isFinite(compte.getSolde()) && compte.getSolde() >= 0
                && compte.getDateCreation() != null && compte.getType() != null;
    }
}
