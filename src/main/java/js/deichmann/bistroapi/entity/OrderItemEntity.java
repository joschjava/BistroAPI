package js.deichmann.bistroapi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Table(name = "order_items")
@Getter
@AllArgsConstructor
public class OrderItemEntity {

    public OrderItemEntity(long orderId, int quantity, long productId) {
        this.orderId = orderId;
        this.quantity = quantity;
        this.productId = productId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private Integer quantity;
    private Long productId;

}
