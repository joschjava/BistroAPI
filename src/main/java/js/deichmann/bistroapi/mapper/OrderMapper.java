package js.deichmann.bistroapi.mapper;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.model.Order;
import js.deichmann.bistroapi.model.OrderItem;

import java.util.List;
import java.util.stream.Collectors;

public class OrderMapper {

    public static Order toDto(OrderEntity orderEntity, List<OrderItemEntity> orderItemEntities) {
        List<OrderItem> orderItems = orderItemEntities.stream()
                .map(OrderItemMapper::toDto)
                .collect(Collectors.toList());

        return Order.builder()
                .id(orderEntity.getId())
                .orderTime(orderEntity.getTimestamp())
                .orderItems(orderItems)
                .build();
    }
}