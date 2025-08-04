package js.deichmann.bistroapi.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProductCategory {
    Pizza(0),
    Drink(1);

    private final int code;

    public static ProductCategory fromInt(int code) {
        for (ProductCategory c : ProductCategory.values()) {
            if (c.getCode() == code) {
                return c;
            }
        }
        throw new IllegalArgumentException("Invalid Category code: " + code);
    }
}