package ma.projet.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import ma.projet.grpc.stubs.*;

public class GrpcClient {
    public static void main(String[] args) {
        int port = args.length == 0 ? 9090 : Integer.parseInt(args[0]);
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", port).usePlaintext().build();
        try {
            var service = CompteServiceGrpc.newBlockingStub(channel);
            var saved = service.saveCompte(SaveCompteRequest.newBuilder().setCompte(
                    CompteRequest.newBuilder().setSolde(42).setDateCreation("2025-01-01")
                            .setType(TypeCompte.COURANT)).build()).getCompte();
            System.out.println("Saved: " + saved);
            System.out.println("By id: " + service.compteById(
                    GetCompteByIdRequest.newBuilder().setId(saved.getId()).build()).getCompte());
            System.out.println("All: " + service.allComptes(GetAllComptesRequest.getDefaultInstance()));
            System.out.println("Stats: " + service.totalSolde(GetTotalSoldeRequest.getDefaultInstance()));
        } finally {
            channel.shutdown();
        }
    }
}
