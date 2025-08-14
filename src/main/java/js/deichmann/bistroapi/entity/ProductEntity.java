package js.deichmann.bistroapi.entity;

import jakarta.persistence.*;
import js.deichmann.bistroapi.model.ProductCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name="product")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductEntity {

    @Id
    private Long id;

    private String name;
    private BigDecimal price;
    private ProductCategory category;

}
