package com.BlockChainTraceability.repo;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // =================================================
    // MANUFACTURER
    // =================================================
	List<Product> findByManufacturer_UsernameOrderByCreatedAtDesc(String username);

    // =================================================
    // DISTRIBUTOR
    // =================================================
    List<Product> findByDistributorAndCurrentStatus(User distributor, String currentStatus);

    // Fetch all products with given status
    List<Product> findByCurrentStatus(String currentStatus);

    // ✅ NEW (for Track Products page fix)
    List<Product> findByDistributorAndCurrentStatusAndRetailerNameIsNull(
            User distributor,
            String currentStatus
    );

    Optional<Product> findByIdAndDistributor(Long id, User distributor);

    // =================================================
    // RETAILER
    // =================================================
    // Fetch products sent to retailer with specific status
    List<Product> findByRetailerNameAndCurrentStatus(String retailerName, String currentStatus);

    // Fetch all products for a retailer regardless of status
    List<Product> findByRetailerName(String retailerName);

    // =================================================
    // ADMIN: Fetch all products with distributor eagerly to avoid empty page
    // =================================================
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.distributor")
    List<Product> findAllWithDistributor();
    
 // ProductRepository.java
 // Fetch all products ready for retailer stock
    List<Product> findByCurrentStatusAndVerifiedByAdmin(String currentStatus, boolean verifiedByAdmin);
    
    
    

}
