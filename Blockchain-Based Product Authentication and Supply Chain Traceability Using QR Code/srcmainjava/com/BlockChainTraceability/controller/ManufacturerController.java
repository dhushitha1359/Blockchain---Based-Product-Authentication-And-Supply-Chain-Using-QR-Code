package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import com.BlockChainTraceability.service.BlockchainService;
import com.BlockChainTraceability.util.QRCodeGenerator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/manufacturer")
public class ManufacturerController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockchainService blockchainService;

    private static final String UPLOAD_DIR =
            "src/main/resources/static/uploads/images/";

    // ================= SHOW CREATE PRODUCT PAGE =================
    @GetMapping("/create-product")
    public String showCreateProductPage(Model model, Principal principal) {

        model.addAttribute("product", new Product());

        List<User> distributors = userRepository.findByRole("ROLE_DISTRIBUTOR");
        model.addAttribute("distributors", distributors);

        // ✅ FIX: send manufacturer name
        model.addAttribute("manufacturerName", principal.getName());

        // ✅ FIX: send created date/time
        String createdAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        model.addAttribute("createdAt", createdAt);

        return "create-product";
    }

    // ================= HANDLE CREATE PRODUCT =================
    @PostMapping("/create-product")
    public String createProduct(@ModelAttribute Product product,
                                @RequestParam("image") MultipartFile image,
                                Principal principal) throws Exception {

        User manufacturer = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));

        product.setManufacturer(manufacturer);
        product.setCurrentStatus("Manufactured");

        if (!image.isEmpty()) {
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIR, fileName);
            Files.write(path, image.getBytes());

            product.setImagePath("/uploads/images/" + fileName);
        }

        productRepository.save(product);

        // Blockchain entry
        blockchainService.addBlock(product.getId(), "Product Manufactured", principal.getName());

        return "redirect:/dashboard";
    }

    // ================= VIEW MY PRODUCTS =================
    @GetMapping("/my-products")
    public String viewMyProducts(Model model, Principal principal) {

        List<Product> products =
                productRepository.findByManufacturer_UsernameOrderByCreatedAtDesc(principal.getName());

        List<User> distributors = userRepository.findByRole("ROLE_DISTRIBUTOR");

        model.addAttribute("products", products);
        model.addAttribute("distributors", distributors);

        return "my-products";
    }

    // ================= ASSIGN PRODUCT TO DISTRIBUTOR =================
    @PostMapping("/assign-product")
    public String assignProductToDistributor(@RequestParam Long productId,
                                             @RequestParam String distributorUsername) throws Exception {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        User distributor = userRepository.findByUsername(distributorUsername)
                .orElseThrow(() -> new RuntimeException("Distributor not found"));

        product.setDistributor(distributor);
        product.setCurrentStatus("Assigned to Distributor");
        productRepository.save(product);

        blockchainService.addBlock(productId, "Assigned to Distributor", distributorUsername);

        return "redirect:/manufacturer/my-products";
    }

    // ================= VIEW PRODUCT BLOCKCHAIN =================
    @GetMapping("/product/{id}/blockchain")
    public String viewProductBlockchain(@PathVariable Long id, Model model) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        model.addAttribute("product", product);
        model.addAttribute("blocks", blockchainService.getProductHistory(id));

        return "productblockchain";
    }

    // ================= VIEW PRODUCT QR CODE =================
    @GetMapping("/product/{id}/qrcode")
    public String viewManufacturerProductQRCode(@PathVariable Long id,
                                                @RequestParam(required = false) String module,
                                                Model model) throws Exception {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String qrText = "http://192.168.1.32:8080/verify/product/" + product.getId();
        byte[] qrBytes = QRCodeGenerator.generateQRCodeBytes(qrText, 300, 300);
        String qrBase64 = Base64.getEncoder().encodeToString(qrBytes);

        model.addAttribute("product", product);
        model.addAttribute("qrBase64", qrBase64);

        if (module == null) module = "manufacturer";
        model.addAttribute("module", module);

        return "product-qrcode";
    }
}
