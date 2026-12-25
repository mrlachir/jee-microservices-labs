package ma.banque;

import java.time.LocalDate;
import ma.banque.model.Compte;
import ma.banque.model.TypeCompte;
import ma.banque.repository.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BanqueApplication {
    public static void main(String[] args) {
        SpringApplication.run(BanqueApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(CompteRepository repository) {
        return args -> {
            repository.save(new Compte(1200, LocalDate.of(2025, 1, 10), TypeCompte.COURANT));
            repository.save(new Compte(3500, LocalDate.of(2025, 2, 15), TypeCompte.EPARGNE));
            repository.save(new Compte(800, LocalDate.of(2025, 3, 20), TypeCompte.COURANT));
        };
    }
}
