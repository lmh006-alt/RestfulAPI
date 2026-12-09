package vn.iotstar.restfulapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import vn.iotstar.restfulapi.model.ProductModel;
import vn.iotstar.restfulapi.model.Response;
import vn.iotstar.restfulapi.service.IProductService;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductApiController {
    private final IProductService products;

    @GetMapping
    public Response getAllProduct() {
        return new Response(true, "Thành công", products.findAll());
    }

    @PostMapping("/getProduct")
    public Response getProduct(@RequestParam("id") Long id) {
        return new Response(true, "Thành công", products.findById(id));
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response addProduct(@Valid @ModelAttribute ProductModel model) {
        return new Response(true, "Thêm thành công", products.create(model));
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response updateProduct(@RequestParam("productId") Long id, @Valid @ModelAttribute ProductModel model) {
        return new Response(true, "Cập nhật thành công", products.update(id, model));
    }

    @DeleteMapping("/deleteProduct")
    public Response deleteProduct(@RequestParam("productId") Long id) {
        return new Response(true, "Xóa thành công", products.delete(id));
    }
}
