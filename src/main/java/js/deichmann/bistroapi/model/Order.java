package js.deichmann.bistroapi.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@ToString
@Setter
@Getter
@Builder
@Schema(
        name = "Order",
        description = "An order that contains several items, use the product ids from the imported csv"
)
public class Order {

    @Schema(
            description = "The id is set after posting"
    )
    private Long id;
    @Schema(
            description = "List of items included in this order",
            implementation = OrderItem.class
    )
    private List<OrderItem> orderItems;

    @Schema(
            description = "Timestamp when the order was placed",
            example = "2025-01-15T18:30:00",
            accessMode = Schema.AccessMode.READ_ONLY,
            type = "string",
            format = "date-time"
    )
    private LocalDateTime orderTime;

}
