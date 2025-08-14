package js.deichmann.bistroapi.mapper;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.model.Order;
import js.deichmann.bistroapi.model.OrderItem;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OrderMapper {

    public static Order toDto(OrderEntity orderEntity) {
        List<OrderItem> orderItems = orderEntity.getItems().stream()
                .map(OrderItemMapper::toDto)
                .collect(Collectors.toList());

        return Order.builder()
                .id(orderEntity.getId())
                .orderTime(orderEntity.getTimestamp())
                .orderItems(orderItems)
                .build();
    }

    public static OrderEntity toEntity(Order orderDto) {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setTimestamp(orderDto.getOrderTime());
        orderEntity.setId(orderDto.getId());
        Set<OrderItemEntity> orderItemEntities = orderDto.getOrderItems().stream()
                .map(orderItem -> OrderItemMapper.toEntity(orderItem, orderEntity))
                .collect(Collectors.toSet());
        orderEntity.setItems(orderItemEntities);
        return orderEntity;
    }
}