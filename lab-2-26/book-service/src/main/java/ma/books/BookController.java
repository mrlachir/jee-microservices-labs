package ma.books;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BookController {
    private final BookRepository repository;
    private final BookService service;
    private final String instance;

    public BookController(BookRepository repository, BookService service, @Value("${app.instance}") String instance) {
        this.repository = repository;
        this.service = service;
        this.instance = instance;
    }

    public record BookRequest(String title, int stock) {}

    @GetMapping("/api/books")
    public List<Book> all() {
        return repository.findAll();
    }

    @PostMapping("/api/books")
    public ResponseEntity<Book> create(@RequestBody BookRequest request) {
        if (request.title() == null || request.title().isBlank() || request.stock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid title or stock");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(new Book(request.title(), request.stock())));
    }

    @PostMapping("/api/books/{id}/borrow")
    public BookService.BorrowResult borrow(@PathVariable long id) {
        return service.borrow(id);
    }

    @GetMapping("/api/debug/instance")
    public java.util.Map<String, String> instance() {
        return java.util.Map.of("instance", instance);
    }
}
