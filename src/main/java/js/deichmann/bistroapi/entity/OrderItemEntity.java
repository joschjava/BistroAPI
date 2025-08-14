package js.deichmann.bistroapi.entity;

import jakarta.persistence.*;
import js.deichmann.bistroapi.model.Product;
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
    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private ProductEntity product;

}
