
-- ==========================================
-- WIREMIT SQL QUERIES
-- Database: PostgreSQL
-- ==========================================


-- ==========================================
-- A. PENDING TRANSFERS OLDER THAN ONE HOUR
-- Display customer and recipient names
-- ==========================================

SELECT
    t.id AS transfer_id,

    -- Combine customer first name and last name

    CONCAT(c.first_name, ' ', c.last_name) AS customer_name,

    -- Combine recipient first name and last name

    CONCAT(r.first_name, ' ', r.last_name) AS recipient_name,

    t.amount,
    t.fee,
    t.amount_total,
    t.status,
    t.created_at

FROM transfers t

-- Join customers to identify who initiated the transfer

         JOIN customers c
              ON t.customer_id = c.id

-- Join recipients to identify who receives the money

         JOIN recipients r
              ON t.recipient_id = r.id
                  AND t.customer_id = r.customer_id

-- Only retrieve pending transfers older than one hour

WHERE
    t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'

-- Display the oldest pending transfers first

ORDER BY t.created_at ASC;


-- ==========================================
-- B. TOTAL AMOUNTS AND FEES PER CUSTOMER
-- FOR THE CURRENT MONTH
-- Highest total amount first
-- ==========================================

SELECT
    c.id AS customer_id,

    -- Display the customer's full name

    CONCAT(c.first_name, ' ', c.last_name) AS customer_name,

    -- Calculate total amount transferred

    SUM(t.amount) AS total_amount,

    -- Calculate total fees charged

    SUM(t.fee) AS total_fees

FROM customers c

-- Join transfers to calculate customer totals

         JOIN transfers t
              ON c.id = t.customer_id

-- Only include transfers created during the current month

WHERE
    t.created_at >= DATE_TRUNC('month', CURRENT_TIMESTAMP)
  AND t.created_at < DATE_TRUNC('month', CURRENT_TIMESTAMP)
    + INTERVAL '1 month'

-- Group results by customer

GROUP BY
    c.id,
    c.first_name,
    c.last_name

-- Highest total amount first

ORDER BY total_amount DESC;


-- ==========================================
-- C. CUSTOMERS WHO HAVE NEVER SENT A TRANSFER
-- ==========================================

SELECT
    c.id AS customer_id,
    c.first_name,
    c.last_name,
    c.email,
    c.phone_number

FROM customers c

-- Check whether a customer has ever made a transfer

WHERE NOT EXISTS (

    SELECT 1
    FROM transfers t
    WHERE t.customer_id = c.id

);


