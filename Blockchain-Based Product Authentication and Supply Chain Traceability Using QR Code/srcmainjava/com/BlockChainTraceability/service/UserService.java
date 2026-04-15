package com.BlockChainTraceability.service;

import com.BlockChainTraceability.model.User;
import com.BlockChainTraceability.repo.ProductRepository;
import com.BlockChainTraceability.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // ------------------- Existing registration logic -------------------
    public User registerUser(User user) throws Exception {
        Optional<User> existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser.isPresent()) {
            throw new Exception("Username already exists!");
        }

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new Exception("Password cannot be empty!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (!user.getRole().startsWith("ROLE_")) {
            user.setRole("ROLE_" + user.getRole().toUpperCase());
        }

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // ------------------- Admin Methods -------------------

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public void updateUser(User user) {
        Optional<User> existing = userRepository.findById(user.getId());
        if (existing.isPresent()) {
            User u = existing.get();
            u.setUsername(user.getUsername());
            u.setEmail(user.getEmail());
            u.setRole(user.getRole());
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                u.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            userRepository.save(u);
        }
    }

    /**
     * Delete user by ID
     * Throws exception if manufacturer has products
     */
    public void deleteUserById(Long id) throws Exception {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new Exception("User not found"));

        // Prevent deleting a manufacturer with products
        if (user.getRole().contains("MANUFACTURER")) {
            if (!productRepository.findByManufacturer_UsernameOrderByCreatedAtDesc(user.getUsername()).isEmpty()) {
                throw new Exception("Manufacturer cannot be deleted because they have products.");
            }
        }

        userRepository.deleteById(id);
    }
}
