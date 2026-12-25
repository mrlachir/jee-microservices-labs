package ma.books;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private int stock;

    protected Book() {}

    public Book(String title, int stock) {
        this.title = title;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getStock() { return stock; }

    public void borrow() {
        if (stock <= 0) throw new OutOfStock();
        stock--;
    }

    public static class OutOfStock extends RuntimeException {}
}
