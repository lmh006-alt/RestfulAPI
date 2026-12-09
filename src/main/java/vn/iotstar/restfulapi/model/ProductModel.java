package vn.iotstar.restfulapi.model;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Data
public class ProductModel {
    @NotBlank @Size(max = 500)
    private String productName;
    private MultipartFile imageFile;
    @NotNull @DecimalMin("0") @DecimalMax("1.7976931348623157E+308")
    private BigDecimal unitPrice;
    @NotNull @DecimalMin("0") @DecimalMax("100")
    private BigDecimal discount;
    @NotNull @Size(max = 500)
    private String description;
    @NotNull @Positive
    private Long categoryId;
    @NotNull @Min(0)
    private Integer quantity;
    @NotNull
    private Short status;
}
