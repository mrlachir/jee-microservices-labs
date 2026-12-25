package ma.projet.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.stubs.*;
import org.springframework.stereotype.Component;

@Component
public class CompteGrpcController extends CompteServiceGrpc.CompteServiceImplBase {
    private final CompteGrpcService service;

    public CompteGrpcController(CompteGrpcService service) {
        this.service = service;
    }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> observer) {
        respond(observer, () -> GetAllComptesResponse.newBuilder().addAllComptes(service.all()).build());
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> observer) {
        respond(observer, () -> GetCompteByIdResponse.newBuilder().setCompte(service.find(request.getId())).build());
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> observer) {
        respond(observer, () -> GetTotalSoldeResponse.newBuilder().setStats(service.stats()).build());
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> observer) {
        respond(observer, () -> {
            if (!request.hasCompte()) throw Status.INVALID_ARGUMENT.withDescription("Compte requis").asRuntimeException();
            return SaveCompteResponse.newBuilder().setCompte(service.save(request.getCompte())).build();
        });
    }

    private <T> void respond(StreamObserver<T> observer, java.util.function.Supplier<T> action) {
        try {
            observer.onNext(action.get());
            observer.onCompleted();
        } catch (StatusRuntimeException error) {
            observer.onError(error);
        } catch (RuntimeException error) {
            observer.onError(Status.INTERNAL.withDescription("Erreur de persistance").withCause(error).asRuntimeException());
        }
    }
}
