-- Add city, owner_id, status to theaters; introduce screens; attach theater_seat to screen

ALTER TABLE theaters
    MODIFY COLUMN theater_name VARCHAR(255) NOT NULL,
    MODIFY COLUMN address VARCHAR(255) NOT NULL,
    DROP COLUMN no_of_screens,
    ADD COLUMN city VARCHAR(100) NOT NULL DEFAULT 'Mumbai',
    ADD COLUMN status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN owner_id INT NULL,
    ADD COLUMN created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    ADD CONSTRAINT fk_theaters_owner FOREIGN KEY (owner_id) REFERENCES users (user_id);

CREATE INDEX idx_theaters_city_status ON theaters (city, status);

CREATE TABLE screens (
    screen_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    total_seats INT NOT NULL DEFAULT 0,
    theater_id INT NOT NULL,
    PRIMARY KEY (screen_id),
    UNIQUE KEY uk_screen_theater_name (theater_id, name),
    CONSTRAINT fk_screens_theater FOREIGN KEY (theater_id) REFERENCES theaters (theater_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

DROP TABLE IF EXISTS theater_seat;

CREATE TABLE theater_seat (
    theater_seat_id INT NOT NULL AUTO_INCREMENT,
    seat_no VARCHAR(20) NOT NULL,
    row_label VARCHAR(10) NOT NULL,
    seat_number INT NOT NULL,
    seat_type ENUM('CLASSIC','PREMIUM','RECLINER') NOT NULL,
    screen_id INT NOT NULL,
    PRIMARY KEY (theater_seat_id),
    UNIQUE KEY uk_screen_seat_no (screen_id, seat_no),
    CONSTRAINT fk_theater_seat_screen FOREIGN KEY (screen_id) REFERENCES screens (screen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
