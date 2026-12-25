package ma.benchmark;
import ma.benchmark.model.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
@RestController @Profile("mvc")
public class MvcCatalog {
    private final CatalogService service;
    public MvcCatalog(CatalogService service){this.service=service;}
    @GetMapping("/categories") public Page<Category> categories(Pageable page){return service.categories(page);}
    @GetMapping("/categories/{id}") public Category category(@PathVariable long id){return service.category(id);}
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED) public Category createCategory(@Valid @RequestBody CatalogService.CategoryInput body){return service.saveCategory(null,body);}
    @PutMapping("/categories/{id}") public Category updateCategory(@PathVariable long id,@Valid @RequestBody CatalogService.CategoryInput body){return service.saveCategory(id,body);}
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCategory(@PathVariable long id){service.deleteCategory(id);}
    @GetMapping("/items") public Page<Item> items(@RequestParam(required=false) Long categoryId,Pageable page){return service.items(categoryId,page);}
    @GetMapping("/categories/{id}/items") public Page<Item> categoryItems(@PathVariable long id,Pageable page){return service.items(id,page);}
    @GetMapping("/items/{id}") public Item item(@PathVariable long id){return service.item(id);}
    @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED) public Item createItem(@Valid @RequestBody CatalogService.ItemInput body){return service.saveItem(null,body);}
    @PutMapping("/items/{id}") public Item updateItem(@PathVariable long id,@Valid @RequestBody CatalogService.ItemInput body){return service.saveItem(id,body);}
    @DeleteMapping("/items/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteItem(@PathVariable long id){service.deleteItem(id);}
}
