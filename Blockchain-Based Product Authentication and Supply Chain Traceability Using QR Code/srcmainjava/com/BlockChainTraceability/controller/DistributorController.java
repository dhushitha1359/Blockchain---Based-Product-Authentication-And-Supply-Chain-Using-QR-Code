package com.BlockChainTraceability.controller;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import com.BlockChainTraceability.service.BlockchainService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/distributor")
public class DistributorController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockchainService blockchainService;

    // ===============================
    // RECEIVE PRODUCTS
    // ===============================
    @GetMapping("/receive-products")
    public String receiveProducts(Model model, Principal principal) {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        List<Product> products =
                productRepository.findByDistributorAndCurrentStatus(
                        distributor, "Assigned to Distributor"
                );

        model.addAttribute("productsToReceive", products);
        return "receive-products";
    }

    @PostMapping("/receive-product")
    public String receiveProduct(@RequestParam Long productId, Principal principal) throws Exception {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        Product product = productRepository
                .findByIdAndDistributor(productId, distributor)
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        product.setCurrentStatus("Received by Distributor");
        product.setDistributorReceivedAt(LocalDateTime.now());
        productRepository.save(product);

        blockchainService.addBlock(productId,
                "Product received by distributor",
                distributor.getUsername());

        return "redirect:/distributor/receive-products";
    }

    // ===============================
    // UPDATE SHIPMENT
    // ===============================
    @GetMapping("/update-shipment")
    public String updateShipment(Model model, Principal principal) {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        List<Product> products =
                productRepository.findByDistributorAndCurrentStatus(
                        distributor, "Received by Distributor"
                );

        model.addAttribute("productsToShip", products);
        return "update-shipment";
    }

    @PostMapping("/ship-product")
    public String shipProduct(@RequestParam Long productId,
                              @RequestParam String shipmentDetails,
                              Principal principal) throws Exception {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        Product product = productRepository
                .findByIdAndDistributor(productId, distributor)
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        product.setShipmentDetails(shipmentDetails);
        product.setRetailerName(null);
        product.setCurrentStatus("In Transit");
        productRepository.save(product);

        blockchainService.addBlock(productId,
                "Product shipped by distributor",
                distributor.getUsername());

        return "redirect:/distributor/update-shipment";
    }

    // ===============================
    // TRACK PRODUCTS
    // ===============================
    @GetMapping("/track-products")
    public String trackProducts(Model model, Principal principal) {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        // ONLY show products In Transit that have not been delivered to a retailer yet
        List<Product> products =
                productRepository.findByDistributorAndCurrentStatusAndRetailerNameIsNull(
                        distributor, "In Transit"
                );

        model.addAttribute("productsInTransit", products);
        model.addAttribute("retailers",
                userRepository.findByRole("ROLE_RETAILER"));

        return "track-products";
    }


    // ===============================
    // DELIVER TO RETAILER
    // ===============================
    @PostMapping("/deliver-to-retailer")
    public String deliverToRetailer(@RequestParam Long productId,
                                    @RequestParam String retailerName,
                                    Principal principal) throws Exception {

        User distributor = userRepository.findByUsername(principal.getName()).orElseThrow();

        Product product = productRepository
                .findByIdAndDistributor(productId, distributor)
                .orElseThrow(() -> new RuntimeException("Unauthorized"));

        product.setRetailerName(retailerName);
        product.setCurrentStatus("In Transit"); // ✅ STILL IN TRANSIT
        productRepository.save(product);

        blockchainService.addBlock(productId,
                "Product handed over for retailer delivery: " + retailerName,
                distributor.getUsername());

        return "redirect:/distributor/track-products";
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
