# HMITTY BANK - Digital Management System

![Java](https://img.shields.io/badge/Java-Swing-blue)
![MySQL](https://img.shields.io/badge/MySQL-Database-green)
![OpenPDF](https://img.shields.io/badge/OpenPDF-PDF-orange)

**HMITTY BANK** is a premium banking management application developed in Java. It features a modern dark-themed dashboard for administrators and a functional portal for clients, including automated PDF receipt generation for every transaction.

## Key Features

- **Dual-Portal Architecture**:
  - **Admin Side**: Real-time financial analytics (System Health, Volumes), Client CRM (Add/Edit/Delete), System Audit Logs, and Service Management.
  - **Client Side**: Multi-account management (Checking, Savings, Business), internal money transfers, and bill payments.
- **Automated Transactions**:
  - Instant balance updates via JDBC.
  - Automatic PDF receipt generation using **OpenPDF**.
  - Auto-opening of receipts after successful transfers.
- **System Audit Logs**: Complete traceability of all operations (`TRANSFER_IN`, `TRANSFER_OUT`, `BILL_PAYMENT`) with color-coded status.
- **Modern UI**: Dark-themed, responsive Swing interface using **FlatLaf** for a professional look.

## Screenshots

![Login](screenshots/login.png)

![Admin Dashboard](screenshots/admin.png) 

![Client Portal](screenshots/client.png)

## Installation

### 1. Clone the repository

```bash
git clone [https://github.com/abdelhamiid20/Bankmanagement.git](https://github.com/abdelhamiid20/Bankmanagement.git)
cd HmittyBank
```
#### 2. MySQL Setup
-- Create the database
CREATE DATABASE bank_db;
USE bank_db;

-- Core tables example (See sql/database_schema.sql for full schema)
CREATE TABLE clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50),
    full_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(15)
);

CREATE TABLE accounts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT,
    account_number VARCHAR(20),
    balance DOUBLE,
    type ENUM('Checking', 'Savings', 'Business')
);

##### 3. Libraries
Ensure the following .jar files are placed inside the lib/ folder:

mysql-connector-j-9.x.x.jar

openpdf-1.3.x.jar

flatlaf-3.x.jar

###### 4. Compile and Run
Use the provided run.bat script to automate the build and execution.

###### Project Structure

├── lib/               # External dependencies (.jar)
├── receipts/          # Automatically generated PDF receipts
├── screenshots/       # Application images for README
├── sql/               # Database migration scripts
├── src/bank/
│   ├── dao/           # Data Access Objects (SQL)
│   ├── gui/           # Admin & Client User Interfaces
│   ├── service/       # Business Logic (Transactions, PDF)
│   └── model/         # Entity classes
└── run.bat            # Build and Run script

## Author

Abdelhamid   
GitHub: [@abdelhamiid20](https://github.com/abdelhamiid20) 