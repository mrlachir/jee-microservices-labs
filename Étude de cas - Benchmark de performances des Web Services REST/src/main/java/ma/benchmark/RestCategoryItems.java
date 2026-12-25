package ma.benchmark;
import ma.benchmark.model.Item;
import ma.benchmark.rest.ItemRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
@RestController @Profile("data-rest")
public class RestCategoryItems {
    private final ItemRepository items;
    public RestCategoryItems(ItemRepository items){this.items=items;}
    @GetMapping(value="/items",params="categoryId") public Page<Item> filtered(@RequestParam Long categoryId,Pageable page){return items.findByCategoryId(categoryId,page);}
    @GetMapping("/categories/{id}/items") public Page<Item> categoryItems(@PathVariable Long id,Pageable page){return items.findByCategoryId(id,page);}
}
