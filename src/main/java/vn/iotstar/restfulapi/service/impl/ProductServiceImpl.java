package vn.iotstar.restfulapi.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.iotstar.restfulapi.entity.Product;
import vn.iotstar.restfulapi.model.ProductModel;
import vn.iotstar.restfulapi.model.ProductView;
import vn.iotstar.restfulapi.repository.ProductRepository;
import vn.iotstar.restfulapi.service.ICategoryService;
import vn.iotstar.restfulapi.service.IProductService;
import vn.iotstar.restfulapi.storage.StoredImages;

@Service
@Transactional
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {
    private final ProductRepository products;
    private final ICategoryService categories;
    private final StoredImages images;

    @Override
    @Transactional(readOnly = true)
    public List<ProductView> findAll() {
        return products.findAll().stream().map(ProductView::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductView findById(Long id) {
        return products.findById(id).map(ProductView::from).orElseThrow(this::missingProduct);
    }

    @Override
    public ProductView create(ProductModel model) {
        Product product = new Product();
        product.setCreateDate(new Date());
        return save(product, model);
    }

    @Override
    public ProductView update(Long id, ProductModel model) {
        return save(requireForUpdate(id), model);
    }

    @Override
    public ProductView delete(Long id) {
        Product product = requireForUpdate(id);
        ProductView deleted = ProductView.from(product);
        products.delete(product);
        images.deleteAfterCommit(product.getImages());
        return deleted;
    }

    private Product requireForUpdate(Long id) {
        return products.findForUpdate(id).orElseThrow(this::missingProduct);
    }

    private ResponseStatusException missingProduct() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm.");
    }

    private ProductView save(Product product, ProductModel model) {
        String name = model.getProductName().strip();
        if (!Objects.equals(product.getProductName(), name) && products.existsByProductName(name)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sản phẩm này đã tồn tại trong hệ thống.");
        }
        var category = categories.findById(model.getCategoryId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy Category."));
        product.setProductName(name);
        product.setUnitPrice(model.getUnitPrice().doubleValue());
        product.setDiscount(model.getDiscount().doubleValue());
        product.setDescription(model.getDescription());
        product.setCategory(category);
        product.setQuantity(model.getQuantity());
        product.setStatus(model.getStatus());
        product.setImages(images.replace(product.getImages(), model.getImageFile()));
        return ProductView.from(products.save(product));
    }
}
