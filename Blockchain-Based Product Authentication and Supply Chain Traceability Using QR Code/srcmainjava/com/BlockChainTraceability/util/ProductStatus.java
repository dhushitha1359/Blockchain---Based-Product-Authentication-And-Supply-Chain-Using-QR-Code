package com.BlockChainTraceability.util;

public class ProductStatus {

    // ================= MANUFACTURER =================
    public static final String MANUFACTURED = "MANUFACTURED";
    public static final String IN_TRANSIT = "IN_TRANSIT";

    // ================= RETAILER =================
    public static final String RETAILER_STOCK = "RETAILER_STOCK";
    public static final String HOLD = "HOLD";

    // ================= ADMIN =================
    public static final String APPROVED_BY_ADMIN = "APPROVED_BY_ADMIN";

    // ================= CUSTOMER =================
    public static final String AVAILABLE_FOR_CUSTOMER = "AVAILABLE_FOR_CUSTOMER";
    public static final String DELIVERED_TO_CUSTOMER = "DELIVERED_TO_CUSTOMER";

    // ================= SECURITY =================
    public static final String FAKE = "FAKE";

    private ProductStatus() {
        // prevent object creation
    }
}
