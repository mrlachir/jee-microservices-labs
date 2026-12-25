package ma.books;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PricingClient {
    private final RestTemplate rest;
    private final String url;

    public PricingClient(RestTemplate rest, @Value("${pricing.url}") String url) {
        this.rest = rest;
        this.url = url;
    }

    public record Price(long bookId, double price) {}

    @CircuitBreaker(name = "pricing", fallbackMethod = "fallback")
    @Retry(name = "pricing")
    public double price(long id) {
        Price result = rest.getForObject(url + "/api/prices/{id}?fail=true", Price.class, id);
        if (result == null) throw new IllegalStateException("Empty pricing response");
        return result.price();
    }

    public double fallback(long id, Throwable error) {
        return 0;
    }
}
