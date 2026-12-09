package vn.iotstar.restfulapi.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import vn.iotstar.restfulapi.entity.Category;
import vn.iotstar.restfulapi.model.Response;
import vn.iotstar.restfulapi.service.ICategoryService;
import vn.iotstar.restfulapi.storage.StoredImages;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryAPIController {
    private final ICategoryService categories;
    private final StoredImages images;

    @GetMapping
    public List<Category> getAllCategory() {
        return categories.findAll();
    }

    @PostMapping("/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        return categories.findById(id)
                .map(category -> ResponseEntity.ok(new Response(true, "Thành công", category)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Thất bại", null)));
    }

    @PostMapping("/addCategory")
    @Transactional
    public ResponseEntity<?> addCategory(@RequestParam("categoryName") String categoryName,
                                         @RequestParam(value = "icon", required = false) MultipartFile icon) {
        String name = requireName(categoryName);
        if (categories.findByCategoryName(name).isPresent()) {
            return ResponseEntity.badRequest().body("Category đã tồn tại trong hệ thống");
        }
        Category saved = save(new Category(), name, icon);
        return ResponseEntity.ok(new Response(true, "Thêm thành công", saved));
    }

    @PutMapping("/updateCategory")
    @Transactional
    public Response updateCategory(@RequestParam("categoryId") Long id,
                                   @RequestParam("categoryName") String name,
                                   @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Category category = requireCategory(id);
        return new Response(true, "Cập nhật thành công", save(category, requireName(name), icon));
    }

    @DeleteMapping("/deleteCategory")
    @Transactional
    public Category deleteCategory(@RequestParam("categoryId") Long id) {
        Category category = requireCategory(id);
        categories.delete(category);
        images.deleteAfterCommit(category.getIcon());
        return category;
    }

    private Category requireCategory(Long id) {
        return categories.findForUpdate(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy Category"));
    }

    private String requireName(String value) {
        String name = value.strip();
        if (name.isEmpty() || name.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên Category phải từ 1 đến 255 ký tự.");
        }
        return name;
    }

    private Category save(Category category, String name, MultipartFile icon) {
        category.setCategoryName(name);
        category.setIcon(images.replace(category.getIcon(), icon));
        return categories.save(category);
    }
}
