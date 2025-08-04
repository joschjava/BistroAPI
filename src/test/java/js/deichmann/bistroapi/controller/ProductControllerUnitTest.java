package js.deichmann.bistroapi.controller;

import js.deichmann.bistroapi.exception.GlobalExceptionHandler;
import js.deichmann.bistroapi.exception.ProductNotFoundException;
import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.model.ProductCategory;
import js.deichmann.bistroapi.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("ProductController Unit Tests")
@ExtendWith(MockitoExtension.class)
class ProductControllerUnitTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /products should return 200 and list of products")
    void shouldGetAllProductsSuccessfully() throws Exception {
        List<Product> products = List.of(
                new Product(1L, "Margherita", new BigDecimal("8.99"), ProductCategory.Pizza),
                new Product(2L, "Coke", new BigDecimal("2.50"), ProductCategory.Drink)
        );

        when(productService.getAllProducts()).thenReturn(products);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Margherita"))
                .andExpect(jsonPath("$[0].price").value(8.99))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Coke"))
                .andExpect(jsonPath("$[1].price").value(2.50));

        verify(productService).getAllProducts();
    }

    @Test
    @DisplayName("getProducts should return empty list when no products exist")
    void shouldReturnEmptyListWhenNoProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(productService).getAllProducts();
    }

    @Test
    @DisplayName("getProducts should return 200")
    void shouldGetProductByIdSuccessfully() throws Exception {
        Long productId = 1L;
        Product product = new Product(productId, "Margherita", new BigDecimal("8.99"), ProductCategory.Pizza);

        when(productService.getProductById(productId)).thenReturn(product);

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("Margherita"))
                .andExpect(jsonPath("$.price").value(8.99))
                .andExpect(jsonPath("$.category").value("Pizza"));

        verify(productService).getProductById(productId);
    }

    @Test
    @DisplayName("getProductById should return 404 when product not found")
    void shouldReturn404WhenProductNotFound() throws Exception {
        long productId = 999L;
        when(productService.getProductById(productId))
                .thenThrow(new ProductNotFoundException("Product with id: " + productId + " not found"));

        mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Product with id: " + productId + " not found"))
                .andExpect(jsonPath("$.status").value(404));

        verify(productService).getProductById(productId);
    }
}