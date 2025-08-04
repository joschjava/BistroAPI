package js.deichmann.bistroapi.mapper;

import js.deichmann.bistroapi.entity.ProductEntity;
import js.deichmann.bistroapi.model.Product;

public class ProductMapper {
    public static Product toDto(ProductEntity entity) {
        return new Product(entity.getId(), entity.getName(), entity.getPrice(), entity.getCategory());
    }

    public static ProductEntity toEntity(Product dto) {
        return new ProductEntity(dto.getId(), dto.getName(), dto.getPrice(), dto.getCategory());
    }
}