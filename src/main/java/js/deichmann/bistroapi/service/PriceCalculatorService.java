package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.model.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

@Service
@AllArgsConstructor
public class PriceCalculatorService {

    private ProductService productService;

    private static final LocalTime HAPPY_HOUR_START = LocalTime.of(17, 0);
    private static final LocalTime HAPPY_HOUR_END = LocalTime.of(19, 0);

    public PriceCalculation calculatePrice(Order order) {
        PriceCalculation priceCalculation = new PriceCalculation();
        priceCalculation.setOrderId(order.getId());
        boolean happyHour = isHappyHour(order);
        for (OrderItem orderItem : order.getOrderItems()) {
            int quantity = orderItem.getQuantity();
            Product product = productService.getProductById(orderItem.getProductId());
            PriceCalculationItem priceCalculationItem = calculateItem(product, quantity, happyHour);
            accumulateTotals(priceCalculation, priceCalculationItem);
        }

        BigDecimal discountPercent = priceCalculation.getDiscount().divide(priceCalculation.getSubtotal(), 2, RoundingMode.HALF_UP);
        priceCalculation.setDiscountPercent(discountPercent);
        return priceCalculation;
    }

    private boolean isHappyHour(Order order) {
        LocalTime orderTime = order.getOrderTime().toLocalTime();
        return (orderTime.isAfter(HAPPY_HOUR_START) || orderTime.equals(HAPPY_HOUR_START)) &&
                (orderTime.isBefore(HAPPY_HOUR_END) || orderTime.equals(HAPPY_HOUR_END));
    }

    private PriceCalculationItem calculateItem(Product product, int quantity, boolean happyHour) {
        BigDecimal unitPrice = product.getPrice();
        BigDecimal subtotal = unitPrice.multiply(new BigDecimal(quantity));

        BigDecimal discount = calculateDiscount(product, quantity, happyHour);
        return new PriceCalculationItem(product, quantity, subtotal, discount);
    }

    private BigDecimal calculateDiscount(Product product, int quantity, boolean happyHour) {
        if (!happyHour || product.getCategory() != ProductCategory.Pizza || quantity <= 1) {
            return BigDecimal.ZERO;
        }

        int discountedPizzas = quantity / 2;
        return new BigDecimal(discountedPizzas).multiply(product.getPrice());
    }

    private void accumulateTotals(PriceCalculation priceCalculation, PriceCalculationItem item) {
        priceCalculation.addOrderCalculationItem(item);
        priceCalculation.addDiscount(item.getDiscount());
        priceCalculation.addSubtotal(item.getSubtotal());

        BigDecimal discountedLineTotal = item.getSubtotal().subtract(item.getDiscount());
        priceCalculation.addTotalPrice(discountedLineTotal);
    }
}
