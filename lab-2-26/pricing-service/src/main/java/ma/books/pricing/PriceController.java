package ma.books.pricing;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PriceController {
    public record Price(long bookId, double price) {}

    @GetMapping("/api/prices/{bookId}")
    public Price price(@PathVariable long bookId, @RequestParam(defaultValue = "false") boolean fail) {
        if (bookId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid book ID");
        if (fail && ThreadLocalRandom.current().nextDouble() < 0.30) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated pricing failure");
        }
        return new Price(bookId, 50 + (bookId % 10) * 5);
    }
}
