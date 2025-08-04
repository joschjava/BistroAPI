package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.exception.OrderNotFoundException;
import js.deichmann.bistroapi.exception.OrderValidationException;
import js.deichmann.bistroapi.formatter.ReceiptFormatter;
import js.deichmann.bistroapi.mapper.OrderMapper;
import js.deichmann.bistroapi.model.Order;
import js.deichmann.bistroapi.model.OrderItem;
import js.deichmann.bistroapi.model.PriceCalculation;
import js.deichmann.bistroapi.model.responses.OrderDetailsResponse;
import js.deichmann.bistroapi.model.responses.OrderSuccess;
import js.deichmann.bistroapi.repository.OrderItemRepository;
import js.deichmann.bistroapi.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;
    private final PriceCalculatorService priceCalculatorService;

    public OrderDetailsResponse getOrderDetails(long id) {
        Optional<OrderEntity> allById = orderRepository.findById(id);
        if (allById.isEmpty()) {
            throw new OrderNotFoundException("Invalid order id: " + id);
        }
        List<OrderItemEntity> orderItems = orderItemRepository.findByOrderId(id);
        Order order = OrderMapper.toDto(allById.get(), orderItems);
        PriceCalculation priceCalculation = priceCalculatorService.calculatePrice(order);
        String receiptString = ReceiptFormatter.generateReceipt(priceCalculation);
        return new OrderDetailsResponse(order, receiptString);
    }

    public OrderSuccess createOrder(Order order) {
        validateInput(order);

        LocalDateTime now = LocalDateTime.now();
        order.setOrderTime(now);

        OrderEntity save = orderRepository.save(new OrderEntity(order.getOrderTime()));

        List<OrderItemEntity> orderItemEntityList = order.getOrderItems().stream().map(
                orderItemDto -> new OrderItemEntity(save.getId(), orderItemDto.getQuantity(), orderItemDto.getProductId())
        ).toList();
        orderItemRepository.saveAll(orderItemEntityList);

        return new OrderSuccess(
                save.getId(),
                "Order created successfully",
                now
        );
    }

    private void validateInput(Order order) {
        for (OrderItem orderItem : order.getOrderItems()) {
            if (!productService.existsById(orderItem.getProductId())) {
                throw new OrderValidationException(
                        "Product not found with ID: " + orderItem.getProductId()
                );
            }
            if (orderItem.getQuantity() <= 0) {
                throw new OrderValidationException(
                        "Invalid quantity " + orderItem.getQuantity() +
                                " for product ID: " + orderItem.getProductId() +
                                ". Quantity must be greater than 0"
                );
            }
        }
    }
}
