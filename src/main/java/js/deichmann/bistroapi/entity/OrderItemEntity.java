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

    public OrderItemEntity(OrderEntity orderEntity, int quantity, long productId) {
        this.orderEntity = orderEntity;
        this.quantity = quantity;
        this.productId = productId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="order_id", nullable=false)
    private OrderEntity orderEntity;
    private Integer quantity;
    private Long productId;

}
