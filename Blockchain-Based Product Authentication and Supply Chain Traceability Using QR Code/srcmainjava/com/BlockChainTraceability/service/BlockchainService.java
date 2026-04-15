package com.BlockChainTraceability.service;

import com.BlockChainTraceability.model.BlockchainRecord;
import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.repo.BlockchainRepository;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.util.ProductStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BlockchainService {

    @Autowired
    private BlockchainRepository blockchainRepository;

    @Autowired
    private ProductRepository productRepository;

    // Use consistent timestamp format for hash calculation
    private static final DateTimeFormatter HASH_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Add a normal block
    public BlockchainRecord addBlock(Long productId, String action, String distributorName) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 🚫 If product already FAKE, allow ONLY admin fake marking
        if (ProductStatus.FAKE.equals(product.getCurrentStatus())
                && !"Admin marked product as FAKE".equals(action)) {
            throw new RuntimeException("Product is FAKE. No further actions allowed.");
        }

        List<BlockchainRecord> history = getProductHistory(productId);
        String previousHash = history.isEmpty()
                ? "0"
                : history.get(history.size() - 1).getCurrentHash();

        BlockchainRecord block = new BlockchainRecord();
        block.setProduct(product);
        block.setAction(action);
        block.setDistributorName(distributorName);
        block.setPreviousHash(previousHash);
        block.setTimestamp(LocalDateTime.now().withNano(0));
        block.setCurrentHash(calculateHash(block));

        return blockchainRepository.save(block);
    }



    // Add a fake block for testing tamper
    public BlockchainRecord addFakeBlock(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        List<BlockchainRecord> history = getProductHistory(productId);
        String previousHash = history.isEmpty() ? "0" : history.get(history.size() - 1).getCurrentHash();

        BlockchainRecord block = new BlockchainRecord();
        block.setProduct(product);
        block.setAction("Fake Block");
        block.setDistributorName("—");
        block.setPreviousHash(previousHash);
        block.setTimestamp(LocalDateTime.now().withNano(0));
        block.setCurrentHash("FAKE_HASH_" + System.currentTimeMillis()); // intentionally wrong

        return blockchainRepository.save(block);
    }

    // Get product history
    public List<BlockchainRecord> getProductHistory(Long productId) {
        return blockchainRepository.findByProductIdOrderByIdAsc(productId);
    }

    // Check if product is tampered
    public boolean isProductFake(Long productId) {
        List<BlockchainRecord> blocks = getProductHistory(productId);
        if (blocks.isEmpty()) return false;

        BlockchainRecord prevBlock = null;

        for (BlockchainRecord block : blocks) {
            boolean tampered = false;
            String recalculatedHash = calculateHash(block);

            if (prevBlock == null) {
                if (!"0".equals(block.getPreviousHash()) || !recalculatedHash.equals(block.getCurrentHash())) {
                    return true;
                }
            } else {
                if (!block.getPreviousHash().equals(prevBlock.getCurrentHash()) ||
                    !recalculatedHash.equals(block.getCurrentHash())) {
                    return true;
                }
            }
            prevBlock = block;
        }

        return false;
    }

    // Verify blockchain integrity
    public boolean verifyBlockchainIntegrity(Long productId) {
        return !isProductFake(productId);
    }

    // Supply chain flow check
    public boolean verifySupplyChainFlow(Long productId) {
        List<BlockchainRecord> blocks = getProductHistory(productId);
        int stage = 0;

        for (BlockchainRecord block : blocks) {
            switch (block.getAction()) {
                case "Product Manufactured" -> stage = Math.max(stage, 1);
                case "Assigned to Distributor" -> { if(stage < 1) return false; stage = 2; }
                case "Product received by distributor" -> { if(stage < 2) return false; stage = 3; }
                case "Product shipped by distributor" -> { if(stage < 3) return false; stage = 4; }
                case "Product handed over for retailer delivery: retailer" -> { if(stage < 4) return false; stage = 5; }
                case "Product received by retailer" -> { if(stage < 5) return false; stage = 6; }
                case "Product added to retailer stock" -> { if(stage < 6) return false; stage = 7; }
            }
        }
        return stage == 7;
    }

    // Final product verdict
    public String verifyProduct(Long productId) {
        boolean hashValid = verifyBlockchainIntegrity(productId);
        boolean flowValid = verifySupplyChainFlow(productId);

        if (!hashValid) return "❌ FAKE PRODUCT (BLOCKCHAIN TAMPERED)";
        if (!flowValid) return "⚠ INCOMPLETE SUPPLY CHAIN";
        return "✅ AUTHENTIC PRODUCT";
    }

    // Hash calculation
    public String calculateHash(BlockchainRecord block) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Format timestamp consistently
            String timestampStr = block.getTimestamp().format(HASH_TIMESTAMP_FORMAT);

            String text = block.getPreviousHash() +
                          block.getAction() +
                          (block.getDistributorName() != null ? block.getDistributorName() : "") +
                          block.getProduct().getId() +
                          timestampStr;

            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException("Error calculating hash", e);
        }
    }

    // Return tamper status for each block (true = tampered, false = OK)
    public Map<Long, Boolean> checkTamperStatus(Long productId) {
        List<BlockchainRecord> blocks = getProductHistory(productId);
        Map<Long, Boolean> tamperMap = new HashMap<>();

        BlockchainRecord prevBlock = null;

        for (BlockchainRecord block : blocks) {
            boolean tampered = false;
            String recalculatedHash = calculateHash(block);

            if (prevBlock == null) {
                if (!"0".equals(block.getPreviousHash()) || !recalculatedHash.equals(block.getCurrentHash())) {
                    tampered = true;
                }
            } else {
                if (!block.getPreviousHash().equals(prevBlock.getCurrentHash()) ||
                    !recalculatedHash.equals(block.getCurrentHash())) {
                    tampered = true;
                }
            }

            tamperMap.put(block.getId(), tampered);
            prevBlock = block;
        }

        return tamperMap;
    }
    
 // Check if admin approved the product
    public boolean isAdminApproved(Long productId) {
        List<BlockchainRecord> blocks = getProductHistory(productId);

        return blocks.stream()
                .anyMatch(b ->
                        "Admin approved product as GENUINE"
                                .equals(b.getAction())
                );
    }
    
    


}
