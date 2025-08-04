package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.entity.ProductEntity;
import js.deichmann.bistroapi.exception.ProductNotFoundException;
import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.model.ProductCategory;
import js.deichmann.bistroapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;


@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
public class ProductServiceUnitTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;


    @BeforeEach
    void setUp() {
        Mockito.reset(productRepository);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product id doesn't exist")
    void getProductById_WhenProductIdDoesNotExist_ShouldThrowProductNotFoundException() {
        long nonExistentProductId = 999L;
        Mockito.when(productRepository.findById(nonExistentProductId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(nonExistentProductId))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product with id: " + nonExistentProductId + " not found");
    }

    @Test
    @DisplayName("Should return correctly mapped products")
    void getAllProducts_ShouldReturnCorrectProducts() {
        List<ProductEntity> productEntities = List.of(
                new ProductEntity(12L, "Pizza Margarita", new BigDecimal("9.29"), ProductCategory.Pizza),
                new ProductEntity(3L, "Coke", new BigDecimal("1.99"), ProductCategory.Drink)
        );
        List<Product> expectedProducts = List.of(
                new Product(12L, "Pizza Margarita", new BigDecimal("9.29"), ProductCategory.Pizza),
                new Product(3L, "Coke", new BigDecimal("1.99"), ProductCategory.Drink)
        );

        Mockito.when(productRepository.findAll()).thenReturn(productEntities);
        List<Product> actualProducts = productService.getAllProducts();
        assertThat(actualProducts, containsInAnyOrder(expectedProducts.toArray()));
    }


}
