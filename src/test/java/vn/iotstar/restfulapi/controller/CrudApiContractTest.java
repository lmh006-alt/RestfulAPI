package vn.iotstar.restfulapi.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vn.iotstar.restfulapi.entity.Category;
import vn.iotstar.restfulapi.model.ProductModel;
import vn.iotstar.restfulapi.model.ProductView;
import vn.iotstar.restfulapi.service.ICategoryService;
import vn.iotstar.restfulapi.service.IProductService;
import vn.iotstar.restfulapi.storage.IStorageService;
import vn.iotstar.restfulapi.storage.StoredImages;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CrudApiContractTest {
    private final ICategoryService categories = mock(ICategoryService.class);
    private final IProductService products = mock(IProductService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new CategoryAPIController(categories, new StoredImages(mock(IStorageService.class))),
                        new ProductApiController(products))
                .setControllerAdvice(new CrudApiErrors()).build();
    }

    @Test
    void categoryListAndDeleteReturnUnwrappedJson() throws Exception {
        Category category = new Category();
        category.setCategoryId(4L);
        category.setCategoryName("Đồ gia dụng");
        when(categories.findAll()).thenReturn(List.of(category));
        when(categories.findForUpdate(4L)).thenReturn(Optional.of(category));

        mvc.perform(get("/api/category")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(4))
                .andExpect(jsonPath("$[0].categoryName").value("Đồ gia dụng"));

        mvc.perform(delete("/api/category/deleteCategory").param("categoryId", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(4))
                .andExpect(jsonPath("$.body").doesNotExist());
        verify(categories).delete(category);
    }

    @Test
    void productCreateBindsAllMultipartFields() throws Exception {
        when(products.create(any())).thenReturn(new ProductView(8L, "Đèn", "photo.png",
                125.25, 5, "Mô tả", 4L, "Đồ gia dụng", 7, (short) 1, null));

        mvc.perform(multipart("/api/product/addProduct")
                        .file(new MockMultipartFile("imageFile", "photo.png", "image/png", new byte[]{1}))
                        .param("productName", "Đèn").param("unitPrice", "125.25")
                        .param("discount", "5").param("description", "Mô tả")
                        .param("categoryId", "4").param("quantity", "7").param("status", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.body.productId").value(8))
                .andExpect(jsonPath("$.body.categoryId").value(4));

        ArgumentCaptor<ProductModel> model = ArgumentCaptor.forClass(ProductModel.class);
        verify(products).create(model.capture());
        ProductModel value = model.getValue();
        assertThat(value.getProductName()).isEqualTo("Đèn");
        assertThat(value.getImageFile().getOriginalFilename()).isEqualTo("photo.png");
        assertThat(value.getUnitPrice()).isEqualByComparingTo(new BigDecimal("125.25"));
        assertThat(value.getDiscount()).isEqualByComparingTo(new BigDecimal("5"));
        assertThat(value.getDescription()).isEqualTo("Mô tả");
        assertThat(value.getCategoryId()).isEqualTo(4L);
        assertThat(value.getQuantity()).isEqualTo(7);
        assertThat(value.getStatus()).isEqualTo((short) 1);
    }

    @Test
    void productCreateRejectsMissingRequiredFieldsBeforeCallingService() throws Exception {
        mvc.perform(multipart("/api/product/addProduct").param("productName", "Đèn"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(false));
        verifyNoInteractions(products);
    }
}
