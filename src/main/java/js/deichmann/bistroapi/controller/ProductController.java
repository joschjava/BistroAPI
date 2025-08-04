package js.deichmann.bistroapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import js.deichmann.bistroapi.model.Product;
import js.deichmann.bistroapi.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@AllArgsConstructor
@Tag(name = "Product Catalog", description = "APIs for getting product information and listing all products")
public class ProductController {

    private final ProductService productService;

    @GetMapping("")
    @Operation(
            summary = "Get all products",
            description = "Get a list of all products including id, name, price and category"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved all products",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Product.class)),
                            examples = @ExampleObject(
                                    name = "Product List",
                                    value = """
                                            [
                                              {
                                                "id": 101,
                                                "name": "Margherita Pizza",
                                                "price": 8.99,
                                                "category": "Pizza"
                                              },
                                              {
                                                "id": 102,
                                                "name": "Meat Lovers Pizza",
                                                "price": 12.99,
                                                "category": "Pizza"
                                              },
                                              {
                                                "id": 201,
                                                "name": "Coca Cola",
                                                "price": 2.50,
                                                "category": "Drink"
                                              }
                                            ]
                                            """
                            )
                    )
            )
    })
    public List<Product> getProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get product by ID",
            description = "Retrieve detailed information about a specific product using its unique identifier."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product found and retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Product.class),
                            examples = @ExampleObject(
                                    name = "Single Product",
                                    value = """
                                            {
                                              "id": 101,
                                              "name": "Margherita Pizza",
                                              "price": 8.99,
                                              "category": "Pizza"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product not found - The specified product ID does not exist",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Product Not Found",
                                    value = """
                                            {
                                              "timestamp": "2024-01-15T14:30:45.123",
                                              "status": 404,
                                              "error": "Not Found",
                                              "message": "Product with id: 999 not found",
                                              "path": "/products/999"
                                            }
                                            """
                            )
                    )
            )
    })
    public Product getProduct(
            @Parameter(
                    description = "Unique identifier of the product to retrieve",
                    example = "10",
                    required = true
            )
            @PathVariable long id
    ) {
        return productService.getProductById(id);
    }

}