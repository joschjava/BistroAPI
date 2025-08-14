package js.deichmann.bistroapi.model;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor
@Builder
@Schema(
        name = "OrderItem",
        description = """
        Item that stores quantity and productId for an order
        """
)
public class OrderItem {
    @Schema(
            description = "The id is set after posting"
    )
    private long id;

    @Schema(
            description = """
            Number of products to order
            """
    )
    private int quantity;

    @Schema(
            description = """
            The product being order. Must be corresponding with id in provided csv
            """
    )
    private long productId;
    private Product product;
}
