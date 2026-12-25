package ma.banque.config;

import ma.banque.resource.CompteResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(CompteResource.class);
    }
}
