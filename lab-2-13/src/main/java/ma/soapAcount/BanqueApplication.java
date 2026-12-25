package ma.soapAcount;

import java.util.Date;
import ma.soapAcount.model.Compte;
import ma.soapAcount.model.TypeCompte;
import ma.soapAcount.repository.CompteRepository;
import ma.soapAcount.ws.BanqueWS;
import ma.soapAcount.ws.BanqueWSImpl;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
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
    EndpointImpl banqueEndpoint(Bus bus, BanqueWSImpl service) {
        EndpointImpl endpoint = new EndpointImpl(bus, service);
        endpoint.publish("/ws");
        return endpoint;
    }

    @Bean
    CommandLineRunner seed(CompteRepository repository) {
        return args -> {
            repository.save(new Compte(1200, new Date(), TypeCompte.COURANT));
            repository.save(new Compte(3500, new Date(), TypeCompte.EPARGNE));
        };
    }
}
