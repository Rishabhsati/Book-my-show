-- Upgrade tickets with booking lifecycle, pricing breakdown, seat element-collection, and payments table

DROP TABLE IF EXISTS tickets;

CREATE TABLE tickets (
    ticket_id VARCHAR(255) NOT NULL,
    status ENUM('PENDING','CONFIRMED','CANCELLED','EXPIRED') NOT NULL DEFAULT 'PENDING',
    movie_name VARCHAR(255) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME(6) NOT NULL,
    theater_name VARCHAR(255) NOT NULL,
    theater_address VARCHAR(255) NOT NULL,
    screen_name VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    base_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    convenience_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount_paid DECIMAL(10,2) NOT NULL,
    coupon_code VARCHAR(50),
    lock_expires_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    booked_at TIMESTAMP NULL,
    cancelled_at TIMESTAMP NULL,
    user_id INT NOT NULL,
    show_id INT NOT NULL,
    PRIMARY KEY (ticket_id),
    CONSTRAINT fk_tickets_user FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT fk_tickets_show FOREIGN KEY (show_id) REFERENCES shows (show_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_tickets_user_status ON tickets (user_id, status);
CREATE INDEX idx_tickets_show_status ON tickets (show_id, status);

CREATE TABLE ticket_seats (
    ticket_id VARCHAR(255) NOT NULL,
    seat_no VARCHAR(20) NOT NULL,
    CONSTRAINT fk_ticket_seats_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (ticket_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE payments (
    payment_id VARCHAR(255) NOT NULL,
    ticket_id VARCHAR(255) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM('UPI','CARD','NET_BANKING','WALLET') NOT NULL,
    status ENUM('INITIATED','SUCCESS','FAILED','REFUNDED') NOT NULL,
    transaction_ref VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL,
    PRIMARY KEY (payment_id),
    UNIQUE KEY uk_payments_ticket (ticket_id),
    UNIQUE KEY uk_payments_txn (transaction_ref),
    CONSTRAINT fk_payments_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (ticket_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
