package js.deichmann.bistroapi.repository;

import js.deichmann.bistroapi.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

}
