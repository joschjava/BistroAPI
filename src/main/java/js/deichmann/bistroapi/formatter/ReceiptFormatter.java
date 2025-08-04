package js.deichmann.bistroapi.formatter;

import js.deichmann.bistroapi.model.PriceCalculation;
import js.deichmann.bistroapi.model.PriceCalculationItem;
import js.deichmann.bistroapi.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReceiptFormatter {

    public static String generateReceipt(PriceCalculation priceCalculation) {
        BigDecimal discount = priceCalculation.getDiscountPercent();
        String percentRounded = discount.multiply(new BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP).toString();
        return generateReceiptLine() +
                "Table Nr. " + priceCalculation.getOrderId() + "\n" +
                generateReceiptLine() +
                generateItemLines(priceCalculation) +
                generateReceiptLine() +
                "Subtotal: " + priceCalculation.getSubtotal() + "\n" +
                "Discount: " + percentRounded + "%\n" +
                "Total: " + priceCalculation.getTotalPrice() + "\n";
    }

    private static String generateItemLines(PriceCalculation priceCalculation) {
        StringBuilder builder = new StringBuilder();
        for (PriceCalculationItem priceCalculationItem : priceCalculation.getPriceCalculationItems()) {
            Product product = priceCalculationItem.getProduct();
            builder.append(priceCalculationItem.getQuantity())
                    .append(" x ").append(product.getName())
                    .append(" @ ").append(product.getPrice())
                    .append(" = ").append(priceCalculationItem.getSubtotal())
                    .append("\n");
        }
        return builder.toString();
    }

    private static String generateReceiptLine() {
        return "-------------------------\n";
    }


}
