package js.deichmann.bistroapi.mapper;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.model.OrderItem;

public class OrderItemMapper {

    public static OrderItemEntity toEntity(OrderItem dto, OrderEntity orderEntity){
        return new OrderItemEntity(orderEntity, dto.getQuantity(), dto.getProductId());
    }

    public static OrderItem toDto(OrderItemEntity entity) {
        return new OrderItem(
                entity.getId(),
                entity.getQuantity(),
                entity.getProductId(),
                ProductMapper.toDto(entity.getProduct())
        );
    }
}