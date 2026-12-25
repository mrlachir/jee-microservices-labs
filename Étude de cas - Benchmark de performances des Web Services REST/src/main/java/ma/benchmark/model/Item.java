package ma.benchmark.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.math.BigDecimal;
@Entity @Table(name="items")
public class Item {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(nullable=false,unique=true) private String sku;
    @NotBlank @Column(nullable=false) private String name;
    @Column(length=8192) private String description;
    @NotNull @DecimalMin("0.0") @Column(nullable=false,precision=14,scale=2) private BigDecimal price;
    @PositiveOrZero @Column(nullable=false) private int stock;
    @NotNull @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="category_id",nullable=false) private Category category;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @PrePersist @PreUpdate public void touch(){updatedAt=Instant.now();}
    public Long getId(){return id;}
    public String getSku(){return sku;}
    public void setSku(String sku){this.sku=sku;}
    public String getName(){return name;}
    public void setName(String name){this.name=name;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description=description;}
    public BigDecimal getPrice(){return price;}
    public void setPrice(BigDecimal price){this.price=price;}
    public int getStock(){return stock;}
    public void setStock(int stock){this.stock=stock;}
    public Category getCategory(){return category;}
    public void setCategory(Category category){this.category=category;}
    public Instant getUpdatedAt(){return updatedAt;}
}
