package js.deichmann.bistroapi.model.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import js.deichmann.bistroapi.model.Order;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Schema(
        name = "OrderDetailsResponse",
        description = "Complete order information with formatted receipt",
        example = """
        {
          "order": {
            "id": 123,
            "orderTime": "2024-01-15T18:30:00",
            "orderItems": [...]
          },
          "receiptString": "-------------------------\\nTable Nr. 123\\n-------------------------\\n2 x Pizza @ 8.99 = 17.98\\n-------------------------\\nSubtotal: 17.98\\nDiscount: 50%\\nTotal: 8.99\\n"
        }
        """
)
public class OrderDetailsResponse {
    @Schema(description = "Order details")
    Order order;
    @Schema(description = "Formatted receipt with pricing breakdown",
            example = "-------------------------\\n" +
                    "Table Nr. 123\\n" +
                    "-------------------------\\n" +
                    "2 x Pizza @ 8.99 = 17.98\\n" +
                    "-------------------------\\n" +
                    "Subtotal: 17.98\\n" +
                    "Discount: 50%\\n" +
                    "Total: 8.99\\n")
    String receiptString;
}