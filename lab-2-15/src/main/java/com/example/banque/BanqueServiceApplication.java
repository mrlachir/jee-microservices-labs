package com.example.banque;

import java.sql.Date;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BanqueServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BanqueServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initialiserComptes(CompteRepository compteRepository) {
        return args -> {
            if (compteRepository.count() == 0) {
                Compte compteCourant = new Compte(null, 1500, Date.valueOf("2024-11-18"), TypeCompte.COURANT);
                Compte compteEpargne = new Compte(null, 3000, Date.valueOf("2024-11-17"), TypeCompte.EPARGNE);

                compteRepository.saveAll(List.of(compteCourant, compteEpargne));
            }
        };
    }
}
