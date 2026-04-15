package com.BlockChainTraceability.service;

import com.BlockChainTraceability.model.BlockchainRecord;
import com.BlockChainTraceability.repo.BlockchainRepository;
import com.BlockChainTraceability.repo.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private BlockchainRepository blockchainRepository;

    @Autowired
    private ProductRepository productRepository;

    public BlockchainRecord addBlock(Long productId, String action, String distributorName) {
        return blockchainService.addBlock(productId, action, distributorName);
    }

    public BlockchainRecord addFakeBlock(Long productId) {
        return blockchainService.addFakeBlock(productId);
    }

    public List<BlockchainRecord> getProductHistory(Long productId) {
        return blockchainService.getProductHistory(productId);
    }

    public boolean verifyBlockchainIntegrity(Long productId) {
        return blockchainService.verifyBlockchainIntegrity(productId);
    }

    public boolean verifySupplyChainFlow(Long productId) {
        return blockchainService.verifySupplyChainFlow(productId);
    }

    public String verifyProduct(Long productId) {
        return blockchainService.verifyProduct(productId);
    }

    public List<BlockchainRecord> getAllBlockchainRecords() {
        return blockchainRepository.findAll();
    }
}
