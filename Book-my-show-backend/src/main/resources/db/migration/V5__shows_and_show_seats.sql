-- Upgrade shows to link screens, start/end timestamps, status; upgrade show_seats with locking state and optimistic version

DROP TABLE IF EXISTS show_seats;
DROP TABLE IF EXISTS shows;

CREATE TABLE shows (
    show_id INT NOT NULL AUTO_INCREMENT,
    show_date DATE NOT NULL,
    show_time TIME(6) NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    status ENUM('SCHEDULED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    movie_id INT NOT NULL,
    screen_id INT NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (show_id),
    CONSTRAINT fk_shows_movie FOREIGN KEY (movie_id) REFERENCES movie (movie_id),
    CONSTRAINT fk_shows_screen FOREIGN KEY (screen_id) REFERENCES screens (screen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_shows_movie_date ON shows (movie_id, show_date, status);
CREATE INDEX idx_shows_screen_window ON shows (screen_id, status, start_at, end_at);

CREATE TABLE show_seats (
    show_seat_id INT NOT NULL AUTO_INCREMENT,
    seat_no VARCHAR(20) NOT NULL,
    row_label VARCHAR(10) NOT NULL,
    seat_number INT NOT NULL,
    seat_type ENUM('CLASSIC','PREMIUM','RECLINER') NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('AVAILABLE','LOCKED','BOOKED') NOT NULL DEFAULT 'AVAILABLE',
    locked_by_user_id INT NULL,
    locked_until TIMESTAMP NULL,
    show_id INT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (show_seat_id),
    UNIQUE KEY uk_show_seat_no (show_id, seat_no),
    CONSTRAINT fk_show_seats_show FOREIGN KEY (show_id) REFERENCES shows (show_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_show_seats_lock ON show_seats (status, locked_until);
