package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("PriceCalculator Unit Tests")
public class PriceCalculatorServiceUnitTest {

    @Mock(lenient = true)
    private ProductService productService;


    @InjectMocks
    PriceCalculatorService priceCalculatorService;


    private static final LocalDateTime BASE_DATE_TIME = LocalDateTime.of(2025, 6, 25, 12, 0);
    private static final Long MARGHERITA_ID = 1L;
    private static final Long PEPPERONI_ID = 2L;
    private static final Long COKE_ID = 3L;
    private static final BigDecimal MARGHERITA_PRICE = new BigDecimal("8.00");
    private static final BigDecimal PEPPERONI_PRICE = new BigDecimal("9.00");
    private static final BigDecimal COKE_PRICE = new BigDecimal("2.00");

    private static final Product MARGHERITA = new Product(MARGHERITA_ID, "Margherita", MARGHERITA_PRICE, ProductCategory.Pizza);
    private static final Product PEPPERONI = new Product(PEPPERONI_ID, "Pepperoni", PEPPERONI_PRICE, ProductCategory.Pizza);
    private static final Product COKE = new Product(COKE_ID, "Coke", COKE_PRICE, ProductCategory.Drink);


    @BeforeEach
    void setUp() {
        Mockito.when(productService.getProductById(MARGHERITA_ID)).thenReturn(MARGHERITA);
        Mockito.when(productService.getProductById(PEPPERONI_ID)).thenReturn(PEPPERONI);
        Mockito.when(productService.getProductById(COKE_ID)).thenReturn(COKE);
    }

    private Order createOrderAtTime(int hour, int minute, OrderItem... orderItems) {
        return Order.builder()
                .id(1L)
                .orderTime(BASE_DATE_TIME.withHour(hour).withMinute(minute))
                .orderItems(List.of(orderItems))
                .build();
    }

    private OrderItem createOrderItem(Long productId, int quantity, Product product) {
        return OrderItem.builder()
                .id(1L)
                .quantity(quantity)
                .productId(productId)
                .product(product)
                .build();
    }

    private OrderItem margheritaOrder(int quantity) {
        return createOrderItem(MARGHERITA_ID, quantity, MARGHERITA);
    }

    private OrderItem pepperaoniOrder(int quantity) {
        return createOrderItem(MARGHERITA_ID, quantity, PEPPERONI);
    }

    private OrderItem cokeOrder(int quantity) {
        return createOrderItem(COKE_ID, quantity, COKE);
    }

    @ParameterizedTest
    @DisplayName("Should correctly identify happy hour times")
    @CsvSource({
            "16, 59, false, 'just before happy hour'",
            "17, 0, true, 'start of happy hour'",
            "18, 30, true, 'middle of happy hour'",
            "18, 59, true, 'end of happy hour'",
            "19, 0, true, 'exactly at happy hour end'",
            "19, 1, false, 'shortly after happy hour end'"
    })
    void shouldCorrectlyIdentifyHappyHour(int hour, int minute, boolean expectedDiscount, String description) {
        Order order = createOrderAtTime(hour, minute, margheritaOrder(2));
        PriceCalculation result = priceCalculatorService.calculatePrice(order);

        if (expectedDiscount) {
            assertThat(result.getDiscount()).as(description).isGreaterThan(BigDecimal.ZERO);
        } else {
            assertThat(result.getDiscount()).as(description).isEqualTo(BigDecimal.ZERO);
        }
    }

    @ParameterizedTest
    @DisplayName("Should correctly identify happy hour times")
    @CsvSource({
            "1, 0, 'no discount for 1 pizza'",
            "2, 8.00, 'one pizza free for 2 pizzas'",
            "3, 8.00, 'one pizza free for 3 pizzas'",
            "4, 16.00, 'two pizzas free for 4 pizzas'",
            "5, 16.00, 'two pizzas free for 5 pizzas'"
    })    void shouldApplyCorrectDiscountForXPizzasDuringHappyHour(int quantity, BigDecimal expectedDiscount, String description) {
        Order order = createOrderAtTime(18, 0, margheritaOrder(quantity));
        PriceCalculation result = priceCalculatorService.calculatePrice(order);
        assertThat(result.getDiscount()).isEqualTo(expectedDiscount);
    }

    @Test
    void shouldNotApplyDiscountForNonPizzaDuringHappyHour(){
        Order order = createOrderAtTime(18, 0, cokeOrder(2));
        PriceCalculation result = priceCalculatorService.calculatePrice(order);
        assertThat(result.getDiscount()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void shouldCalculateCorrectTotalForBigOrderDuringHappyHour(){
        Order order = Order.builder()
                .id(1L)
                .orderTime(BASE_DATE_TIME.withHour(18).withMinute(30))
                .orderItems(List.of(
                        margheritaOrder(3),
                        pepperaoniOrder(4),
                        cokeOrder(2)
                ))
                .build();

        PriceCalculation result = priceCalculatorService.calculatePrice(order);

        assertThat(result.getSubtotal()).isEqualTo(new BigDecimal("64.00"));
        assertThat(result.getDiscount()).isEqualTo(new BigDecimal("26.00"));
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("38.00"));
        assertThat(result.getDiscountPercent()).isEqualTo(new BigDecimal("0.41"));
        assertThat(result.getOrderId()).isEqualTo(1L);
        assertThat(result.getPriceCalculationItems()).hasSize(3);
    }

    @Test
    void shouldCalculateCorrectTotalForBigOrderOutsideHappyHour(){
        Order order = Order.builder()
                .id(1L)
                .orderTime(BASE_DATE_TIME.withHour(22).withMinute(30))
                .orderItems(List.of(
                        margheritaOrder(3),
                        pepperaoniOrder(4),
                        cokeOrder(2)
                ))
                .build();

        PriceCalculation result = priceCalculatorService.calculatePrice(order);

        assertThat(result.getSubtotal()).isEqualTo(new BigDecimal("64.00"));
        assertThat(result.getDiscount()).isEqualTo(new BigDecimal("0"));
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("64.00"));
        assertThat(result.getDiscountPercent()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.getOrderId()).isEqualTo(1L);
        assertThat(result.getPriceCalculationItems()).hasSize(3);
    }

}
