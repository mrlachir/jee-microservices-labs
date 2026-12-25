package ma.benchmark.standard;
import ma.benchmark.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
@RepositoryRestResource(exported=false)
public interface ItemRepository extends JpaRepository<Item,Long> {
    
    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);
}
