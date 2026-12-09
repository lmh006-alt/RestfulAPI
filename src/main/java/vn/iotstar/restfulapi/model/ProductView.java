package vn.iotstar.restfulapi.model;

import java.time.Instant;
import vn.iotstar.restfulapi.entity.Product;

public record ProductView(Long productId, String productName, String images, double unitPrice,
                          double discount, String description, Long categoryId, String categoryName,
                          int quantity, short status, Instant createDate) {
    public static ProductView from(Product product) {
        var category = product.getCategory();
        return new ProductView(product.getProductId(), product.getProductName(), product.getImages(),
                product.getUnitPrice(), product.getDiscount(), product.getDescription(),
                category == null ? null : category.getCategoryId(),
                category == null ? null : category.getCategoryName(),
                product.getQuantity(), product.getStatus(),
                product.getCreateDate() == null ? null : product.getCreateDate().toInstant());
    }
}
