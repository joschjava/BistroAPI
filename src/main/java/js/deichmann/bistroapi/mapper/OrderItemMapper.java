package js.deichmann.bistroapi.mapper;

import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.model.OrderItem;

public class OrderItemMapper {
    
    public static OrderItem toDto(OrderItemEntity entity) {
        return new OrderItem(
            entity.getId(),
            entity.getQuantity(),
            entity.getProductId()
        );
    }

}
