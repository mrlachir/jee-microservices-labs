package ma.benchmark.standard;
import ma.benchmark.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
@RepositoryRestResource(exported=false)
public interface CategoryRepository extends JpaRepository<Category,Long> {}
