package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.service.BlockchainService;
import com.BlockChainTraceability.util.ProductStatus;
import com.BlockChainTraceability.util.QRCodeGenerator;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BlockchainService blockchainService;

    // ================= CUSTOMER DASHBOARD =================
    @GetMapping("/dashboard")
    public String dashboard() {
        return "customer-dashboard";
    }

    // ================= SCAN PRODUCT PAGE =================
    @GetMapping("/scan-product")
    public String scanProductPage(Model model) {

    	List<Product> products =
    	        productRepository.findByCurrentStatus(
    	                ProductStatus.AVAILABLE_FOR_CUSTOMER
    	        );


        model.addAttribute("products", products);
        return "customer-scan-product";
    }



    // ================= CHECK AUTHENTICITY =================
    @GetMapping("/check-authenticity")
    public String checkAuthenticity(
            @RequestParam(required = false) Long productId,
            Model model) {

        if (productId == null) {
            model.addAttribute("message", "No product scanned yet.");
            return "customer-check-authenticity";
        }

        Product product = productRepository.findById(productId)
                .orElseThrow();

        model.addAttribute("product", product);
        model.addAttribute("blocks",
                blockchainService.getProductHistory(productId));

        return "customer-check-authenticity";
    }

    // ================= SUPPLY CHAIN JOURNEY =================
    @GetMapping("/supply-chain-journey")
    public String supplyChainJourney(@RequestParam Long productId, Model model) {

        model.addAttribute("blocks",
                blockchainService.getProductHistory(productId));

        return "customer-supply-chain-journey";
    }

    // ================= VIEW QR CODE =================
    @GetMapping("/product/{id}/qrcode")
    public String viewCustomerProductQRCode(@PathVariable Long id,
                                           @RequestParam(required = false) String module,
                                           Model model) throws Exception {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String qrText = "http://192.168.1.32:8080/verify/product/" + product.getId();
        byte[] qrBytes = QRCodeGenerator.generateQRCodeBytes(qrText, 300, 300);
        String qrBase64 = Base64.getEncoder().encodeToString(qrBytes);

        model.addAttribute("product", product);
        model.addAttribute("qrBase64", qrBase64);

        if (module == null) module = "customer";
        model.addAttribute("module", module);

        return "product-qrcode";
    }

    // ================= VIEW BLOCKCHAIN =================
    @GetMapping("/product/{id}/blockchain")
    public String viewProductBlockchain(@PathVariable Long id,
                                        Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        model.addAttribute("product", product);
        model.addAttribute("blocks", blockchainService.getProductHistory(id));

        return "productblockchain";
    }

    // ================= VERIFY PRODUCT =================
    @GetMapping("/verify-product/{productId}")
    public String verifyProduct(@PathVariable Long productId, Model model) {

        Product product = productRepository.findById(productId)
                .orElseThrow();

        boolean isFake = blockchainService.isProductFake(productId);

        model.addAttribute("product", product);
        model.addAttribute("isFake", isFake);

        return "verify-product";
    }

    // ================= RECEIVE PRODUCT (NEW) =================
    @PostMapping("/receive-product")
    public String receiveProduct(@RequestParam Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow();

        // 🚫 BLOCK FAKE
        if (ProductStatus.FAKE.equals(product.getCurrentStatus())) {
            throw new RuntimeException("FAKE product cannot be received");
        }

        product.setCurrentStatus(ProductStatus.DELIVERED_TO_CUSTOMER);
        productRepository.save(product);

        blockchainService.addBlock(
                productId,
                "Product received by customer",
                "CUSTOMER"
        );

        return "redirect:/customer/scan-product";
    }




}
