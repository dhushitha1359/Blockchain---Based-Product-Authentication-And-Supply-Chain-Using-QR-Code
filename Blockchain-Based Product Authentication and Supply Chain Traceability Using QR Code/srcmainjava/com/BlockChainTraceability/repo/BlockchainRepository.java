package com.BlockChainTraceability.repo;

import com.BlockChainTraceability.model.BlockchainRecord;
import com.BlockChainTraceability.model.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BlockchainRepository extends JpaRepository<BlockchainRecord, Long> {

    // Fetch all blockchain records for a product, ordered by newest first
    List<BlockchainRecord> findByProductIdOrderByIdDesc(Long productId);
    
    List<BlockchainRecord> findByProductIdOrderByTimestampAsc(Long productId);
    List<BlockchainRecord> findByProductIdOrderByIdAsc(Long productId);
    BlockchainRecord findTopByProductIdOrderByIdDesc(Long productId);
    
    BlockchainRecord findTopByProductOrderByIdDesc(Product product);


//    List<BlockchainRecord> findByProductIdOrderByIdAsc(Long productId);




}
