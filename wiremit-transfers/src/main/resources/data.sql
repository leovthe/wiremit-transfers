
-- ==========================================
-- WIREMIT SAMPLE DATA
-- Database: PostgreSQL
-- Safe to execute multiple times
-- ==========================================


-- ==========================================
-- 1. CUSTOMERS
-- Insert four sample customers
-- ==========================================

INSERT INTO customers (
    first_name,
    last_name,
    email,
    phone_number,
    national_id_number,
    physical_address,
    pin_hash
)
SELECT
    v.first_name,
    v.last_name,
    v.email,
    v.phone_number,
    v.national_id_number,
    v.physical_address,
    v.pin_hash
FROM (
         VALUES
             ('John', 'Banda', 'john@gmail.com', '+263771111111',
              '63-123456A12', 'Avondale, Harare, Zimbabwe', '$2a$12$sampleHashedPinJohn'),

             ('Mary', 'Ndlovu', 'mary@gmail.com', '+263772222222',
              '63-234567B23', 'Borrowdale, Harare, Zimbabwe', '$2a$12$sampleHashedPinMary'),

             ('Peter', 'Moyo', 'peter@gmail.com', '+263773333333',
              '63-345678C34', 'Mount Pleasant, Harare, Zimbabwe', '$2a$12$sampleHashedPinPeter'),

             ('Sarah', 'Dube', 'sarah@gmail.com', '+263774444444',
              '63-456789D45', 'Westgate, Harare, Zimbabwe', '$2a$12$sampleHashedPinSarah')
     ) AS v(first_name, last_name, email, phone_number, national_id_number, physical_address, pin_hash)
WHERE NOT EXISTS (
    SELECT 1
    FROM customers c
    WHERE c.email = v.email
);


-- ==========================================
-- 2. RECIPIENTS
-- Insert five sample recipients
-- ==========================================

INSERT INTO recipients (
    customer_id,
    first_name,
    last_name,
    phone_number,
    national_id_number
)
SELECT
    c.id,
    v.first_name,
    v.last_name,
    v.phone_number,
    v.national_id_number
FROM (
         VALUES
             ('john@gmail.com', 'James', 'Smith', '+263775111111', '63-567890E56'),
             ('john@gmail.com', 'Grace', 'Wilson', '+263775222222', '63-678901F67'),
             ('mary@gmail.com', 'David', 'Brown', '+263775333333', '63-789012G78'),
             ('peter@gmail.com', 'Michael', 'Johnson', '+263775444444', '63-890123H89'),
             ('peter@gmail.com', 'Linda', 'White', '+263775555555', '63-901234J90')
     ) AS v(customer_email, first_name, last_name, phone_number, national_id_number)
         JOIN customers c ON c.email = v.customer_email
WHERE NOT EXISTS (
    SELECT 1
    FROM recipients r
    WHERE r.customer_id = c.id
      AND r.national_id_number = v.national_id_number
);


-- ==========================================
-- 3. TRANSFERS
-- Insert ten sample transfers
-- ==========================================

INSERT INTO transfers (
    customer_id,
    recipient_id,
    amount,
    fee,
    amount_total,
    status,
    confirmation_code,
    created_at
)
SELECT
    c.id,
    r.id,
    v.amount,
    v.fee,
    v.amount_total,
    v.status,
    v.confirmation_code,
    CURRENT_TIMESTAMP - v.transfer_age
FROM (
         VALUES
             -- JOHN BANDA

             ('john@gmail.com', '63-567890E56',
              100.00, 3.00, 103.00, 'PAID', 'WRM100001', INTERVAL '2 days'),

             ('john@gmail.com', '63-678901F67',
              50.00, 2.00, 52.00, 'PENDING', NULL, INTERVAL '3 hours'),

             ('john@gmail.com', '63-567890E56',
              200.00, 6.00, 206.00, 'FAILED', NULL, INTERVAL '5 days'),

             ('john@gmail.com', '63-678901F67',
              75.00, 2.25, 77.25, 'CANCELLED', NULL, INTERVAL '1 day'),

             -- MARY NDLOVU

             ('mary@gmail.com', '63-789012G78',
              150.00, 4.50, 154.50, 'PAID', 'WRM100002', INTERVAL '4 days'),

             ('mary@gmail.com', '63-789012G78',
              80.00, 2.40, 82.40, 'PENDING', NULL, INTERVAL '2 hours'),

             ('mary@gmail.com', '63-789012G78',
              300.00, 9.00, 309.00, 'PENDING', NULL, INTERVAL '30 minutes'),

             -- PETER MOYO

             ('peter@gmail.com', '63-890123H89',
              500.00, 15.00, 515.00, 'PAID', 'WRM100003', INTERVAL '10 days'),

             ('peter@gmail.com', '63-901234J90',
              40.00, 2.00, 42.00, 'FAILED', NULL, INTERVAL '3 days'),

             ('peter@gmail.com', '63-890123H89',
              1000.00, 30.00, 1030.00, 'PENDING', NULL, INTERVAL '4 hours')

     ) AS v(
            customer_email,
            recipient_national_id,
            amount,
            fee,
            amount_total,
            status,
            confirmation_code,
            transfer_age
    )
         JOIN customers c ON c.email = v.customer_email
         JOIN recipients r
              ON r.customer_id = c.id
                  AND r.national_id_number = v.recipient_national_id
WHERE NOT EXISTS (
    SELECT 1
    FROM transfers t
    WHERE t.customer_id = c.id
      AND t.recipient_id = r.id
      AND t.amount = v.amount
      AND t.status = v.status
      AND t.confirmation_code IS NOT DISTINCT FROM v.confirmation_code
);


-- ==========================================
-- END OF SAMPLE DATA
-- ==========================================
