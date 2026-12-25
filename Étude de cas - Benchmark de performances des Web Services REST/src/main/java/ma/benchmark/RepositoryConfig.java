package ma.benchmark;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@Configuration
public class RepositoryConfig {
    @Configuration @Profile("!data-rest") @EnableJpaRepositories("ma.benchmark.standard")
    static class Standard {}
    @Configuration @Profile("data-rest") @EnableJpaRepositories("ma.benchmark.rest")
    static class Rest {}
}
