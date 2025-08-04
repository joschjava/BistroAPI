package js.deichmann.bistroapi.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Setter
@Getter
public class PriceCalculation {
    private long orderId;
    private List<PriceCalculationItem> priceCalculationItems = new ArrayList<>();
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal discountPercent = BigDecimal.ZERO;
    private BigDecimal totalPrice = BigDecimal.ZERO;

    public void addOrderCalculationItem(PriceCalculationItem item) {
        priceCalculationItems.add(item);
    }

    public void addSubtotal(BigDecimal subtotal) {
        this.subtotal = this.subtotal.add(subtotal);
    }

    public void addDiscount(BigDecimal discount) {
        this.discount = this.discount.add(discount);
    }

    public void addTotalPrice(BigDecimal totalUnitPrice) {
        this.totalPrice = this.totalPrice.add(totalUnitPrice);
    }

}
