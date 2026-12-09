package vn.iotstar.restfulapi.service;

import java.util.List;
import vn.iotstar.restfulapi.model.ProductModel;
import vn.iotstar.restfulapi.model.ProductView;

public interface IProductService {
    List<ProductView> findAll();
    ProductView findById(Long id);
    ProductView create(ProductModel model);
    ProductView update(Long id, ProductModel model);
    ProductView delete(Long id);
}
