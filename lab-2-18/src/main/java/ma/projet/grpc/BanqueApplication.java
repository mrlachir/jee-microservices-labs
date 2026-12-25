package ma.projet.grpc;

import java.time.LocalDate;
import ma.projet.grpc.model.CompteEntity;
import ma.projet.grpc.model.CompteRepository;
import ma.projet.grpc.stubs.TypeCompte;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BanqueApplication {
    public static void main(String[] args) throws InterruptedException {
        var context = SpringApplication.run(BanqueApplication.class, args);
        context.getBean(GrpcServer.class).awaitTermination();
    }

    @Bean
    CommandLineRunner seed(CompteRepository repository) {
        return args -> {
            repository.save(new CompteEntity(1200, LocalDate.of(2025, 1, 10), TypeCompte.COURANT));
            repository.save(new CompteEntity(3500, LocalDate.of(2025, 2, 15), TypeCompte.EPARGNE));
        };
    }
}
