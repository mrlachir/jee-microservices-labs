package ma.books;

import java.util.ArrayList;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@SpringBootTest
class ConcurrentBorrowTest {
    @Autowired BookRepository repository;
    @Autowired BookService service;
    @MockitoBean PricingClient pricing;

    @Test
    void concurrentBorrowNeverMakesStockNegative() throws Exception {
        when(pricing.price(anyLong())).thenReturn(50.0);
        Long id = repository.save(new Book("Concurrent", 10)).getId();
        ExecutorService pool = Executors.newFixedThreadPool(12);
        try {
            var tasks = new ArrayList<Callable<Boolean>>();
            for (int i = 0; i < 50; i++) {
                tasks.add(() -> {
                    try {
                        service.borrow(id);
                        return true;
                    } catch (ResponseStatusException error) {
                        assertEquals(409, error.getStatusCode().value());
                        return false;
                    }
                });
            }
            int successes = 0;
            for (Future<Boolean> result : pool.invokeAll(tasks)) if (result.get()) successes++;
            assertEquals(10, successes);
            assertEquals(0, repository.findById(id).orElseThrow().getStock());
        } finally {
            pool.shutdownNow();
        }
    }
}
