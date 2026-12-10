
-- ==========================================
-- WIREMIT TRANSFERS DATABASE SCHEMA
-- Database: PostgreSQL
-- ==========================================


-- ==========================================
-- 1. CUSTOMERS TABLE
-- Stores customer personal and account details
-- ==========================================

CREATE TABLE IF NOT EXISTS customers (

    -- Unique identifier generated automatically
                           id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Customer personal information
                           first_name VARCHAR(100) NOT NULL,
                           last_name VARCHAR(100) NOT NULL,

    -- Contact information
                           email VARCHAR(150) NOT NULL UNIQUE,
                           phone_number VARCHAR(30) NOT NULL UNIQUE,

    -- National identification number
    -- Stored as VARCHAR to preserve possible leading zeros
                           national_id_number VARCHAR(50) NOT NULL UNIQUE,

    -- Customer physical residential address
                           physical_address TEXT NOT NULL,

    -- Store the hashed PIN, NEVER the original PIN
                           pin_hash VARCHAR(255) NOT NULL,

    -- Record when the customer account was created
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP

);


-- ==========================================
-- 2. RECIPIENTS TABLE
-- Each recipient belongs to one customer
-- ==========================================

CREATE TABLE IF NOT EXISTS recipients (

    -- Unique recipient identifier
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Customer who saved this recipient
                            customer_id BIGINT NOT NULL,

    -- Recipient personal information
                            first_name VARCHAR(100) NOT NULL,
                            last_name VARCHAR(100) NOT NULL,

    -- Recipient contact information
                            phone_number VARCHAR(30) NOT NULL,

    -- Recipient national ID used during withdrawal
                            national_id_number VARCHAR(50) NOT NULL,

    -- Record when recipient was added
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Establish relationship with customer
                            CONSTRAINT fk_recipient_customer
                                FOREIGN KEY (customer_id)
                                    REFERENCES customers(id)
                                    ON DELETE RESTRICT,

    -- Prevent duplicate recipient phone numbers
    -- under the same customer account
                            CONSTRAINT uq_recipient_customer_phone
                                UNIQUE (customer_id, phone_number),

    -- Required for composite foreign key in transfers
                            CONSTRAINT uq_recipient_customer_id
                                UNIQUE (customer_id, id)

);


-- ==========================================
-- 3. TRANSFERS TABLE
-- Stores money transfer transactions
-- ==========================================

CREATE TABLE IF NOT EXISTS transfers (

    -- Unique transfer identifier
                           id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Customer initiating the transfer
                           customer_id BIGINT NOT NULL,

    -- Recipient receiving the money
                           recipient_id BIGINT NOT NULL,

    -- Amount the customer wants to send
                           amount NUMERIC(12, 2) NOT NULL,

    -- Wiremit transaction fee
                           fee NUMERIC(12, 2) NOT NULL,

    -- Total amount payable by the customer
                           amount_total NUMERIC(12, 2) NOT NULL,

    -- Transfer status
    -- A transfer starts as PENDING
                           status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    -- Confirmation code generated when transfer becomes PAID
    -- The recipient uses this code to withdraw the money
    -- NULL until the transfer is successfully paid
                           confirmation_code VARCHAR(20) UNIQUE,

    -- Record when the transfer was created
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,


    -- ==========================================
    -- FOREIGN KEY CONSTRAINTS
    -- ==========================================

    -- Ensure the customer exists
                           CONSTRAINT fk_transfer_customer
                               FOREIGN KEY (customer_id)
                                   REFERENCES customers(id)
                                   ON DELETE RESTRICT,

    -- Ensure the recipient belongs to the customer
    -- initiating the transfer
                           CONSTRAINT fk_transfer_recipient
                               FOREIGN KEY (customer_id, recipient_id)
                                   REFERENCES recipients(customer_id, id)
                                   ON DELETE RESTRICT,


    -- ==========================================
    -- VALIDATION CONSTRAINTS
    -- ==========================================

    -- Transfer amount must be between USD 10 and USD 1,000
                           CONSTRAINT chk_transfer_amount
                               CHECK (amount >= 10.00 AND amount <= 1000.00),

    -- Fee must be at least 3% of the amount
    -- or USD 2.00, whichever is higher
                           CONSTRAINT chk_transfer_fee
                               CHECK (
                                   fee = GREATEST(ROUND(amount * 0.03, 2), 2.00)
                                   ),

    -- Total must equal amount plus fee
                           CONSTRAINT chk_transfer_total
                               CHECK (amount_total = amount + fee),

    -- Only allow the four permitted transfer statuses
                           CONSTRAINT chk_transfer_status
                               CHECK (
                                   status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')
                                   ),

    -- Confirmation code must exist when a transfer is PAID
    -- Confirmation code must be NULL for all other statuses
                           CONSTRAINT chk_transfer_confirmation_code
                               CHECK (
                                   (status = 'PAID' AND confirmation_code IS NOT NULL)
                                       OR
                                   (status <> 'PAID' AND confirmation_code IS NULL)
                                   )

);


-- ==========================================
-- 4. INDEXES
-- Improve performance of common database queries
-- ==========================================

-- Quickly retrieve transfers belonging to a customer
CREATE INDEX IF NOT EXISTS idx_transfers_customer
    ON transfers(customer_id);

-- Quickly retrieve transfers by status and creation date
-- Useful when identifying pending transfers older than 1 hour
CREATE INDEX IF NOT EXISTS idx_transfers_status_created
    ON transfers(status, created_at DESC);

-- Quickly retrieve recipients belonging to a customer
CREATE INDEX IF NOT EXISTS idx_recipients_customer
    ON recipients(customer_id);
