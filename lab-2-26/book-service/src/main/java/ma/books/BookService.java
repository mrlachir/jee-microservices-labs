package ma.books;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
    private final BookRepository repository;
    private final PricingClient pricing;

    public BookService(BookRepository repository, PricingClient pricing) {
        this.repository = repository;
        this.pricing = pricing;
    }

    public record BorrowResult(Long id, String title, int stockLeft, double price) {}

    @Transactional
    public BorrowResult borrow(long id) {
        Book book = repository.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        try {
            book.borrow();
        } catch (Book.OutOfStock error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Out of stock");
        }
        return new BorrowResult(book.getId(), book.getTitle(), book.getStock(), pricing.price(id));
    }
}
