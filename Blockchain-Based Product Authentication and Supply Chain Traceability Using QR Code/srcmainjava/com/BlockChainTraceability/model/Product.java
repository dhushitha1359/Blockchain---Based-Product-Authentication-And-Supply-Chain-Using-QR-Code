package com.BlockChainTraceability.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false, unique = true)
    private String batchNumber;

    @Column(nullable = false, columnDefinition = "DATE")
    private LocalDate manufactureDate;

    @ManyToOne
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private User manufacturer;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime createdAt;

    @Column
    private String imagePath;

    @Column(unique = true, nullable = false)
    private String qrCodeToken;

    @Column(nullable = false)
    private boolean verifiedByAdmin = false;

    // ✅ Distributor relationship with SET_NULL on delete
    @ManyToOne
    @JoinColumn(name = "distributor_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User distributor;

    @Column
    private String retailerName;

    @Column(nullable = false, length = 50)
    private String currentStatus;

    @Column(length = 255)
    private String shipmentDetails;

    @Column(columnDefinition = "DATETIME")
    private LocalDateTime distributorReceivedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.currentStatus == null) {
            this.currentStatus = "Manufactured";
        }
        if (this.qrCodeToken == null || this.qrCodeToken.isEmpty()) {
            this.qrCodeToken = generateQrCodeToken();
        }
    }

    private String generateQrCodeToken() {
        return "QR-" + java.util.UUID.randomUUID().toString();
    }

    // Getters & Setters
    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public LocalDate getManufactureDate() { return manufactureDate; }
    public void setManufactureDate(LocalDate manufactureDate) { this.manufactureDate = manufactureDate; }
    public User getManufacturer() { return manufacturer; }
    public void setManufacturer(User manufacturer) { this.manufacturer = manufacturer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getQrCodeToken() { return qrCodeToken; }
    public void setQrCodeToken(String qrCodeToken) { this.qrCodeToken = qrCodeToken; }
    public boolean isVerifiedByAdmin() { return verifiedByAdmin; }
    public void setVerifiedByAdmin(boolean verifiedByAdmin) { this.verifiedByAdmin = verifiedByAdmin; }
    public User getDistributor() { return distributor; }
    public void setDistributor(User distributor) { this.distributor = distributor; }
    public String getRetailerName() { return retailerName; }
    public void setRetailerName(String retailerName) { this.retailerName = retailerName; }
    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public String getShipmentDetails() { return shipmentDetails; }
    public void setShipmentDetails(String shipmentDetails) { this.shipmentDetails = shipmentDetails; }
    public LocalDateTime getDistributorReceivedAt() { return distributorReceivedAt; }
    public void setDistributorReceivedAt(LocalDateTime distributorReceivedAt) { this.distributorReceivedAt = distributorReceivedAt; }
}
