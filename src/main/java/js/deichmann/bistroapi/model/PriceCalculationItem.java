package js.deichmann.bistroapi.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class PriceCalculationItem {

    Product product;
    private int quantity;
    private BigDecimal subtotal;
    private BigDecimal discount;

}
