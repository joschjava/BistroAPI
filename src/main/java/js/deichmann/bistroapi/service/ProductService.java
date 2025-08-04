package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.entity.ProductEntity;
import js.deichmann.bistroapi.exception.ProductNotFoundException;
import js.deichmann.bistroapi.mapper.ProductMapper;
import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toDto)
                .toList();
    }

    @Cacheable("products")
    public Product getProductById(long id) {
        return productRepository.findById(id)
                .map(ProductMapper::toDto)
                .orElseThrow(() -> new ProductNotFoundException("Product with id: " + id + " not found"));
    }

    @Cacheable("products-existence")
    public boolean existsById(long id) {
        return productRepository.existsById(id);
    }

    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "products-existence", allEntries = true)
    })
    @Transactional
    public void bulkCreateProducts(Collection<Product> products) {
        List<ProductEntity> entities = products.stream()
                .map(ProductMapper::toEntity)
                .toList();
        productRepository.saveAll(entities);
    }

}
