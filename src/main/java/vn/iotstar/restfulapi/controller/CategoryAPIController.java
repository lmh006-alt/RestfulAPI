package vn.iotstar.restfulapi.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.restfulapi.entity.Category;
import vn.iotstar.restfulapi.model.Response;
import vn.iotstar.restfulapi.service.ICategoryService;
import vn.iotstar.restfulapi.storage.IStorageService;

import java.util.Optional;
import java.util.UUID;

@RestController
@Validated
@RequestMapping(path = "/api/category")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public ResponseEntity<Response> getAllCategory() {
        return new ResponseEntity<>(new Response(true, "Thành công", categoryService.findAll()), HttpStatus.OK);
    }

    @PostMapping(path = "/getCategory")
    public ResponseEntity<Response> getCategory(@Valid @RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Thất bại", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addCategory")
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> existingCategory = categoryService.findByCategoryName(categoryName);
        if (existingCategory.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Category đã tồn tại trong hệ thống", existingCategory.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = new Category();
        storeIconIfPresent(category, icon);
        category.setCategoryName(categoryName);
        categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Thêm Thành công", category), HttpStatus.OK);
    }

    @PutMapping(path = "/updateCategory")
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> existingCategory = categoryService.findById(categoryId);
        if (existingCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category", null),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = existingCategory.get();
        storeIconIfPresent(category, icon);
        category.setCategoryName(categoryName);
        categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Cập nhật Thành công", category), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> existingCategory = categoryService.findById(categoryId);
        if (existingCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category", null),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = existingCategory.get();
        categoryService.delete(category);
        return new ResponseEntity<>(new Response(true, "Xóa Thành công", category), HttpStatus.OK);
    }

    private void storeIconIfPresent(Category category, MultipartFile icon) {
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getSorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            category.setIcon(filename);
        }
    }
}
