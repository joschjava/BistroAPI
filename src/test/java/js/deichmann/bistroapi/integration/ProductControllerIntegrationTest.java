package js.deichmann.bistroapi.integration;

import js.deichmann.bistroapi.entity.ProductEntity;
import js.deichmann.bistroapi.model.ProductCategory;
import js.deichmann.bistroapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("ProductController Integration Tests")
@SpringBootTest(properties = {"spring.cache.type=none"})
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        Mockito.reset(productRepository);
    }

    @Test
    @DisplayName("getProducts should return all products")
    void shouldGetAllProducts() throws Exception {
        List<ProductEntity> products = List.of(
                new ProductEntity(1L, "Margherita", new BigDecimal("8.99"), ProductCategory.Pizza),
                new ProductEntity(2L, "Coke", new BigDecimal("2.50"), ProductCategory.Drink)
        );

        Mockito.when(productRepository.findAll()).thenReturn(products);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].name").value("Margherita"))
                .andExpect(jsonPath("$[0].price").value("8.99"))
                .andExpect(jsonPath("$[0].category").value("Pizza"))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].name").value("Coke"))
                .andExpect(jsonPath("$[1].price").value("2.5"))
                .andExpect(jsonPath("$[1].category").value("Drink"));


        verify(productRepository).findAll();
    }

    @Test
    @DisplayName("getProducts should return product by id")
    void shouldGetProductById() throws Exception {
        Long productId = 1L;
        String name = "Margherita";
        ProductEntity product = new ProductEntity(productId, name, new BigDecimal("8.99"), ProductCategory.Pizza);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.price").value(8.99))
                .andExpect(jsonPath("$.category").value("Pizza"));

        verify(productRepository).findById(productId);
    }

    @Test
    @DisplayName("getProducts should return 404 when product not found")
    void shouldReturn404WhenProductNotFound() throws Exception {
        long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product with id: " + productId + " not found"));

        verify(productRepository).findById(productId);
    }
}