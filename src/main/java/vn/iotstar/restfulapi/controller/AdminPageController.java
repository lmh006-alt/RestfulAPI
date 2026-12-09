package vn.iotstar.restfulapi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminPageController {
    @GetMapping("/admin/categories")
    public String categories() {
        return "categories";
    }

    @GetMapping("/admin/products")
    public String products() {
        return "products";
    }
}
