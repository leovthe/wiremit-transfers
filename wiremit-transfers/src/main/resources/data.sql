
-- ==========================================
-- WIREMIT SAMPLE DATA
-- Database: PostgreSQL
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
VALUES
    (
        'John',
        'Banda',
        'john@gmail.com',
        '+263771111111',
        '63-123456A12',
        'Avondale, Harare, Zimbabwe',
        '$2a$12$sampleHashedPinJohn'
    ),
    (
        'Mary',
        'Ndlovu',
        'mary@gmail.com',
        '+263772222222',
        '63-234567B23',
        'Borrowdale, Harare, Zimbabwe',
        '$2a$12$sampleHashedPinMary'
    ),
    (
        'Peter',
        'Moyo',
        'peter@gmail.com',
        '+263773333333',
        '63-345678C34',
        'Mount Pleasant, Harare, Zimbabwe',
        '$2a$12$sampleHashedPinPeter'
    ),
    (
        'Sarah',
        'Dube',
        'sarah@gmail.com',
        '+263774444444',
        '63-456789D45',
        'Westgate, Harare, Zimbabwe',
        '$2a$12$sampleHashedPinSarah'
    );


-- ==========================================
-- 2. RECIPIENTS
-- Insert five sample recipients
-- Each recipient belongs to a customer
-- National ID is required for withdrawal
-- ==========================================

INSERT INTO recipients (
    customer_id,
    first_name,
    last_name,
    phone_number,
    national_id_number
)
VALUES

    -- John Banda's recipients

    (
        1,
        'James',
        'Smith',
        '+263775111111',
        '63-567890E56'
    ),
    (
        1,
        'Grace',
        'Wilson',
        '+263775222222',
        '63-678901F67'
    ),

    -- Mary's recipient

    (
        2,
        'David',
        'Brown',
        '+263775333333',
        '63-789012G78'
    ),

    -- Peter Moyo's recipients

    (
        3,
        'Michael',
        'Johnson',
        '+263775444444',
        '63-890123H89'
    ),
    (
        3,
        'Linda',
        'White',
        '+263775555555',
        '63-901234J90'
    );


-- ==========================================
-- 3. TRANSFERS
-- Insert ten sample transfers
-- Include a mixture of transfer statuses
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
VALUES

    -- ======================================
    -- JOHN BANDA
    -- ======================================

    -- Paid transfer: confirmation code generated

    (
        1, 1,
        100.00, 3.00, 103.00,
        'PAID',
        'WRM100001',
        CURRENT_TIMESTAMP - INTERVAL '2 days'
    ),

    -- Pending transfer: no confirmation code

    (
        1, 2,
        50.00, 2.00, 52.00,
        'PENDING',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '3 hours'
    ),

    -- Failed transfer: no confirmation code

    (
        1, 1,
        200.00, 6.00, 206.00,
        'FAILED',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '5 days'
    ),

    -- Cancelled transfer: no confirmation code

    (
        1, 2,
        75.00, 2.25, 77.25,
        'CANCELLED',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '1 day'
    ),

    -- ======================================
    -- MARY NDLOVU
    -- ======================================

    -- Paid transfer

    (
        2, 3,
        150.00, 4.50, 154.50,
        'PAID',
        'WRM100002',
        CURRENT_TIMESTAMP - INTERVAL '4 days'
    ),

    -- Pending transfer

    (
        2, 3,
        80.00, 2.40, 82.40,
        'PENDING',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '2 hours'
    ),

    -- Recent pending transfer

    (
        2, 3,
        300.00, 9.00, 309.00,
        'PENDING',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '30 minutes'
    ),

    -- ======================================
    -- PETER MOYO
    -- ======================================

    -- Paid transfer

    (
        3, 4,
        500.00, 15.00, 515.00,
        'PAID',
        'WRM100003',
        CURRENT_TIMESTAMP - INTERVAL '10 days'
    ),

    -- Failed transfer

    (
        3, 5,
        40.00, 2.00, 42.00,
        'FAILED',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '3 days'
    ),

    -- Pending transfer

    (
        3, 4,
        1000.00, 30.00, 1030.00,
        'PENDING',
        NULL,
        CURRENT_TIMESTAMP - INTERVAL '4 hours'
    );


-- ==========================================
-- END OF SAMPLE DATA
-- ==========================================
