package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import com.BlockChainTraceability.service.BlockchainService;
import com.BlockChainTraceability.util.ProductStatus;
import com.BlockChainTraceability.util.QRCodeGenerator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/retailer")
public class RetailerController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockchainService blockchainService;

    // ===============================
    // CONFIRM ARRIVAL
    // ===============================
    @GetMapping("/confirm-arrival")
    public String confirmArrivalPage(Model model, Principal principal) {
        User retailer = userRepository.findByUsername(principal.getName())
                .orElseThrow();

        List<Product> products =
                productRepository.findByRetailerNameAndCurrentStatus(
                        retailer.getUsername(), "In Transit"
                );

        model.addAttribute("products", products);
        return "confirm-arrival";
    }

    @PostMapping("/confirm-arrival")
    @Transactional
    public String confirmArrival(@RequestParam Long productId,
                                 Principal principal) {

        User retailer = userRepository.findByUsername(principal.getName())
                .orElseThrow();

        Product product = productRepository.findById(productId)
                .orElseThrow();

        if (!retailer.getUsername().equals(product.getRetailerName())) {
            throw new RuntimeException("Unauthorized");
        }

        // ✅ FIX: Set status to RETAILER_STOCK so it appears in Update Stock
        product.setCurrentStatus("RETAILER_STOCK");
        productRepository.save(product);

        blockchainService.addBlock(productId,
                "Product received by retailer",
                retailer.getUsername());

        return "redirect:/retailer/update-stock"; // redirect to update-stock directly
    }

    // ===============================
    // UPDATE STOCK - RETAILER
    // ===============================
    @GetMapping("/update-stock")
    public String updateStockPage(Model model, Principal principal) {

        User retailer = userRepository.findByUsername(principal.getName())
                .orElseThrow();

        List<Product> products =
                productRepository.findByRetailerNameAndCurrentStatus(
                        retailer.getUsername(),
                        ProductStatus.RETAILER_STOCK
                );


        model.addAttribute("products", products);
        return "update-stock";
    }



    // ===============================
    // HOLD PRODUCT FOR ADMIN VERIFICATION
    // ===============================
    @PostMapping("/hold-product")
    public String holdProduct(@RequestParam Long productId, Principal principal) {

        Product product = productRepository.findById(productId)
                .orElseThrow();

        // 🚫 Block FAKE
        if (ProductStatus.FAKE.equals(product.getCurrentStatus())) {
            throw new RuntimeException("Cannot hold FAKE product");
        }

        product.setCurrentStatus(ProductStatus.HOLD);
        productRepository.save(product);

        blockchainService.addBlock(
                productId,
                "Product HOLD for admin verification",
                principal.getName()
        );

        return "redirect:/retailer/update-stock";
    }



    // ===============================
    // DELIVER TO CUSTOMER (AFTER ADMIN APPROVAL)
    // ===============================
//    @PostMapping("/deliver-to-customer")
//    public String deliverToCustomer(@RequestParam Long productId) {
//
//        Product product = productRepository.findById(productId)
//                .orElse(null);
//        if (product == null) return "redirect:/retailer/update-stock";
//
//        if ("APPROVED_BY_ADMIN".equals(product.getCurrentStatus())) {
//            product.setCurrentStatus("Delivered to Customer");
//            productRepository.save(product);
//
//            blockchainService.addBlock(
//                    productId,
//                    "Product delivered to customer",
//                    "retailer"
//            );
//        }
//
//        return "redirect:/retailer/update-stock";
//    }

    // ===============================
    // QR CODE & BLOCKCHAIN (unchanged)
    // ===============================
    @GetMapping("/product/{id}/qrcode")
    public String viewRetailerProductQRCode(@PathVariable Long id,
                                           @RequestParam(required = false) String module,
                                           Model model) throws Exception {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String qrText = "http://192.168.1.32:8080/verify/product/" + product.getId();
        byte[] qrBytes = QRCodeGenerator.generateQRCodeBytes(qrText, 300, 300);
        String qrBase64 = Base64.getEncoder().encodeToString(qrBytes);

        model.addAttribute("product", product);
        model.addAttribute("qrBase64", qrBase64);

        if (module == null) module = "retailer";
        model.addAttribute("module", module);

        return "product-qrcode";
    }

    @GetMapping("/product/{id}/blockchain")
    public String viewProductBlockchain(@PathVariable Long id,
                                        Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        model.addAttribute("product", product);
        model.addAttribute("blocks", blockchainService.getProductHistory(id));

        return "productblockchain";
    }
}
