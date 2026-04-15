package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final ProductService productService;

    public DashboardController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {

        String email = auth.getName();
        String role = auth.getAuthorities().iterator().next().getAuthority();

        model.addAttribute("email", email);
        model.addAttribute("role", role);

        if ("ROLE_MANUFACTURER".equals(role)) {
            List<Product> products =
                    productService.getProductsByManufacturer(email);

            if (!products.isEmpty()) {
                // ✅ THIS is what you were missing
                model.addAttribute("selectedProductId", products.get(0).getId());
            }
        }

        return "dashboard";
    }

}
