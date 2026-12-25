package ma.benchmark;
import ma.benchmark.model.*;
import ma.benchmark.standard.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
@Service @Profile("!data-rest") @Transactional
public class CatalogService {
    private final CategoryRepository categories;
    private final ItemRepository items;
    public CatalogService(CategoryRepository categories, ItemRepository items) {
        this.categories=categories; this.items=items;
    }
    public record CategoryInput(@NotBlank String code,@NotBlank String name) {}
    public record ItemInput(@NotBlank String sku,@NotBlank String name,@Size(max=8192) String description,
        @NotNull @DecimalMin("0") BigDecimal price,@PositiveOrZero int stock,@NotNull Long categoryId) {}
    private static <T> T found(java.util.Optional<T> value) {
        return value.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Resource not found"));
    }
    @Transactional(readOnly=true) public Page<Category> categories(Pageable page){return categories.findAll(page);}
    @Transactional(readOnly=true) public Category category(long id){return found(categories.findById(id));}
    public Category saveCategory(Long id,@Valid CategoryInput input){
        Category c=id==null?new Category():category(id);
        c.setCode(input.code()); c.setName(input.name()); return categories.save(c);
    }
    public void deleteCategory(long id){categories.delete(category(id));}
    @Transactional(readOnly=true) public Page<Item> items(Long categoryId,Pageable page){
        return categoryId==null?items.findAll(page):items.findByCategoryId(categoryId,page);
    }
    @Transactional(readOnly=true) public Item item(long id){return found(items.findById(id));}
    public Item saveItem(Long id,@Valid ItemInput input){
        Item i=id==null?new Item():item(id);
        i.setSku(input.sku()); i.setName(input.name()); i.setDescription(input.description());
        i.setPrice(input.price()); i.setStock(input.stock()); i.setCategory(category(input.categoryId()));
        return items.save(i);
    }
    public void deleteItem(long id){items.delete(item(id));}
}
