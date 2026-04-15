package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.BlockchainRecord;
import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import com.BlockChainTraceability.service.BlockchainService;
import com.BlockChainTraceability.service.UserService;
import com.BlockChainTraceability.util.ProductStatus;
import com.BlockChainTraceability.util.QRCodeGenerator;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
	
	@Autowired
	private UserService userService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockchainService blockchainService;

    // ===================== DASHBOARD =====================
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalProducts", productRepository.count());

        List<Product> products = productRepository.findAll();
        Map<Long, Boolean> productIntegrityMap = new HashMap<>();
        boolean systemIntegrity = true;

        for (Product product : products) {
            boolean tampered = blockchainService.isProductFake(product.getId());
            productIntegrityMap.put(product.getId(), tampered);
            if (tampered) systemIntegrity = false;
        }

        model.addAttribute("products", products);
        model.addAttribute("productIntegrityMap", productIntegrityMap);
        model.addAttribute("systemIntegrity", systemIntegrity);

        return "monitor-system";
    }
    
    
    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "manage-users";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable("id") Long id, Model model) {
        User user = userService.getUserById(id);
        if (user == null) return "redirect:/admin/users";
        model.addAttribute("user", user);
        return "edit-user";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute("user") User updatedUser) {
        userService.updateUser(updatedUser);
        return "redirect:/admin/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, Model model) {
        try {
            userService.deleteUserById(id);
        } catch (Exception e) {
            // Pass the error message to the UI
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("users", userService.getAllUsers());
            return "manage-users"; // Make sure your template shows the error
        }
        return "redirect:/admin/users";
    }


    

    // ===================== ADD NORMAL BLOCK =====================
    @PostMapping("/blockchain/add")
    public String addBlock(@RequestParam Long productId,
                           @RequestParam String action,
                           @RequestParam(required = false) String distributorName) {

        // ✅ List of valid actions (WHITELIST)
        List<String> validActions = List.of(
        		 "Product Manufactured",
        	        "Assigned to Distributor",
        	        "Product received by distributor",
        	        "Product shipped by distributor",
        	        "Product handed over for retailer delivery",
        	        "Product received by retailer",
        	        "Product added to retailer stock",
        	        "Product HOLD for admin verification",
        	        "Admin approved product as GENUINE",
        	        "Admin marked product as FAKE",
        	        "Product delivered to customer",
        	        "Integrity check verified by admin"
        );

        if (!validActions.contains(action)) {
            // 🚨 ANY unknown action = FAKE BLOCK
            blockchainService.addFakeBlock(productId);
        } else {
            blockchainService.addBlock(productId, action, distributorName);
        }

        return "redirect:/admin/blockchain/history/" + productId;
    }


    // ===================== ADD FAKE BLOCK =====================
    @PostMapping("/blockchain/add-fake")
    public String addFakeBlock(@RequestParam Long productId) {
        blockchainService.addFakeBlock(productId);
        return "redirect:/admin/blockchain/history/" + productId;
    }

    // ===================== BLOCKCHAIN INTEGRITY PAGE =====================
    @GetMapping("/blockchain/integrity")
    public String blockchainIntegrity(Model model) {
        List<Product> products = productRepository.findAll();
        Map<Long, Boolean> productIntegrityMap = new HashMap<>();
        boolean systemIntegrity = true;

        for (Product product : products) {
            boolean tampered = blockchainService.isProductFake(product.getId());
            if (tampered) systemIntegrity = false;
            productIntegrityMap.put(product.getId(), tampered);
        }

        model.addAttribute("products", products);
        model.addAttribute("productIntegrityMap", productIntegrityMap);
        model.addAttribute("systemIntegrity", systemIntegrity);

        return "blockchain-integrity";
    }

    // ===================== VIEW BLOCKCHAIN HISTORY =====================
    @GetMapping("/blockchain/history/{productId}")
    public String viewProductHistory(@PathVariable Long productId, Model model, Principal principal) {

        // ✅ Get product
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            model.addAttribute("error", "Product not found");
            return "error-page"; // create a simple error page
        }

        // ✅ Get blockchain history
        List<BlockchainRecord> blocks = blockchainService.getProductHistory(productId);

        // ✅ Get per-block tamper status
        Map<Long, Boolean> tamperMap = blockchainService.checkTamperStatus(productId);

        // ✅ Determine user role
        String role = "MANUFACTURER"; // default fallback
        if (principal != null) {
            Optional<User> userOpt = userRepository.findByUsername(principal.getName());
            if (userOpt.isPresent() && userOpt.get().getRole() != null) {
                role = userOpt.get().getRole().toUpperCase();
            }
        }

        // ✅ Add attributes for frontend
        model.addAttribute("product", product);
        model.addAttribute("blocks", blocks);
        model.addAttribute("tamperMap", tamperMap);
        model.addAttribute("role", role);

        return "productblockchain";
    }
    
    
 // QR Code for Admin
    @GetMapping("/product/{id}/qrcode")
    public String viewAdminProductQRCode(@PathVariable Long id,
                                         @RequestParam(required = false) String module,
                                         Model model) throws Exception {

        // Fetch product
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Generate QR code pointing to admin blockchain history URL
        String qrText = "http://10.130.162.227:8080/verify/product/" + product.getId();

        byte[] qrBytes = QRCodeGenerator.generateQRCodeBytes(qrText, 300, 300);
        String qrBase64 = Base64.getEncoder().encodeToString(qrBytes);

        model.addAttribute("product", product);
        model.addAttribute("qrBase64", qrBase64);

        if (module == null) module = "admin";
        model.addAttribute("module", module);

        return "product-qrcode";
    }
    
    
 // ===================== ADMIN APPROVE GENUINE =====================
 // ===================== ADMIN APPROVE GENUINE =====================
 // AdminController.java - approveGenuine
    @PostMapping("/verify/genuine")
    public String approveGenuine(@RequestParam Long productId) {

        Product product = productRepository.findById(productId).orElseThrow();

        if (ProductStatus.FAKE.equals(product.getCurrentStatus())) {
            throw new RuntimeException("FAKE product cannot be approved");
        }

        product.setVerifiedByAdmin(true);
        product.setCurrentStatus(ProductStatus.AVAILABLE_FOR_CUSTOMER);
        productRepository.save(product);

        blockchainService.addBlock(
                productId,
                "Admin approved product as GENUINE",
                "ADMIN"
        );

        return "redirect:/admin/blockchain/history/" + productId;
    }





    // ===================== ADMIN MARK FAKE =====================
    @PostMapping("/verify/fake")
    public String markFake(@RequestParam Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // ✅ If already FAKE → do nothing (prevents double-click crash)
        if ("FAKE".equals(product.getCurrentStatus())) {
            return "redirect:/admin/blockchain/history/" + productId;
        }

        // ✅ LAST blockchain entry (allowed)
        blockchainService.addBlock(
                productId,
                "Admin marked product as FAKE",
                null
        );

        // 🔒 LOCK PRODUCT FOREVER
        product.setCurrentStatus("FAKE");
        productRepository.save(product);

        return "redirect:/admin/blockchain/history/" + productId;
    }








}
