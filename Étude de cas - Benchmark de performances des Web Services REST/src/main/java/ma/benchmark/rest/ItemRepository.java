package ma.benchmark.rest;
import ma.benchmark.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;
@RepositoryRestResource(path="items")
public interface ItemRepository extends JpaRepository<Item,Long> {
    @RestResource(path="byCategory",rel="byCategory")
    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);
}
