package js.deichmann.bistroapi.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@ToString
@Schema(
        name = "Product",
        description = "Bistro product with pricing and category information",
        example = """
        {
          "id": 1,
          "name": "Margherita Pizza",
          "price": 8.99,
          "category": "Pizza"
        }
        """
)
public class Product {
    @Schema(description = "id", example = "1")
    private Long id;
    @Schema(description = "Product name", example = "Margherita Pizza")
    private String name;
    @Schema(description = "Product price", example = "8.99")
    private BigDecimal price;
    @Schema(description = "Product category (Pizza eligible for happy hour discounts)", example = "Pizza")
    private ProductCategory category;
}