package com.BlockChainTraceability.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import com.BlockChainTraceability.service.BlockchainService;

@Controller
@RequestMapping("/verify")
public class VerifyController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/product/{id}")
    public String verifyProduct(@PathVariable Long id,
                                Model model,
                                Principal principal) {

        // 🔐 USER LOGGED IN
        if (principal != null) {

            Optional<User> userOpt = userRepository.findByUsername(principal.getName());

            if (userOpt.isPresent()) {
                String role = userOpt.get().getRole();

                // ✅ ADMIN → FULL ADMIN HISTORY
                if ("ROLE_ADMIN".equalsIgnoreCase(role)) {
                    return "redirect:/admin/blockchain/history/" + id;
                }

                // ✅ MANUFACTURER
                if ("ROLE_MANUFACTURER".equalsIgnoreCase(role)) {
                    return "redirect:/manufacturer/blockchain/history/" + id;
                }

                // ✅ DISTRIBUTOR
                if ("ROLE_DISTRIBUTOR".equalsIgnoreCase(role)) {
                    return "redirect:/distributor/blockchain/history/" + id;
                }
            }
        }

        // 🌍 PUBLIC / CUSTOMER FLOW
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        model.addAttribute("product", product);
        model.addAttribute("blocks", blockchainService.getProductHistory(id));
        model.addAttribute("tamperMap", blockchainService.checkTamperStatus(id));
        model.addAttribute("role", "PUBLIC");

        return "productblockchain";
    }
}
