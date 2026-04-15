# Blockchain-Based Product Authentication and Supply Chain Traceability Using QR Code

## 📌 Project Overview
This project is a blockchain-based product authentication system that ensures transparency and prevents counterfeiting in the supply chain. Each product is assigned a unique QR code linked to a private blockchain, enabling end-to-end traceability from manufacturer to customer.

---

## 🧩 System Modules

### 1. Manufacturer
**Actions:**
- Register and login to the system
- Create new product entries (product name, batch number, manufacture date)
- Generate a unique QR code for each product
- Initialize the first blockchain block for the product
- View all created products

---

### 2. Distributor
**Actions:**
- Login to the system
- Receive products from manufacturer
- Update shipping and movement details
- Add a new blockchain block for each shipment update
- Track product history during transportation

---

### 3. Retailer
**Actions:**
- Login to the system
- Confirm product arrival from distributor
- Update stock availability and retail status
- Add a blockchain block for product receipt

---

### 4. Customer
**Actions:**
- Login to the system
- Scan product QR code before purchase
- View product authenticity details
- Track full supply chain journey (Manufacturer → Distributor → Retailer)
- Identify whether the product is original or fake

---

### 5. Admin
**Actions:**
- Monitor overall system activities
- Manage system users (Manufacturer, Distributor, Retailer, Customer)
- Verify product registrations
- Detect duplicate or fake product entries
- Ensure blockchain integrity and system security

---

### 6. QR Code System
**Actions:**
- Generate unique QR code for each product
- Link QR code with blockchain product ID
- Enable scanning via mobile or web camera
- Fetch blockchain data using scanned QR code

---

## ⚙️ Tech Stack / Setup Environment

- **Backend:** Java, Spring Boot (Business logic & blockchain simulation)
- **Database:** MySQL (Users, products, blockchain records)
- **Frontend:** Thymeleaf (Web UI)
- **QR Code Generation:** Java QR Code Library
- **Storage:** Local system (QR images & logs)

---

## ⛓️ Blockchain Note
The blockchain is implemented as a **private blockchain simulation** using hashing and chaining logic within the backend to ensure data integrity and immutability.

---

## 🎯 Key Features
- End-to-end supply chain traceability
- QR-based product verification
- Blockchain-based tamper-proof records
- Multi-role system architecture
- Fake product detection and prevention

---