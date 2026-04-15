package com.BlockChainTraceability.repo;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.model.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);  // Use Optional for safety
    
    List<User> findByRole(String role);
    List<User> findTop5ByOrderByIdDesc();
 // ProductRepository.java
//    List<Product> findByCurrentStatusAndVerifiedByAdmin(String status, boolean verifiedByAdmin);

    
    

}

