-- Baseline schema matching the initial entities before incremental domain upgrades

CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    email_id VARCHAR(255),
    mob_no VARCHAR(255),
    name VARCHAR(255),
    password VARCHAR(255),
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_users_email (email_id),
    UNIQUE KEY uk_users_mob (mob_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE movie (
    movie_id INT NOT NULL AUTO_INCREMENT,
    movie_name VARCHAR(255),
    duration DOUBLE NOT NULL,
    rating DOUBLE NOT NULL,
    release_date DATE,
    genre ENUM('HORROR','ROMANTIC','COMEDY','BIOGRAPHY','DRAMA','ACTION','THRILLER','SCIFI','FICTIONAL'),
    language ENUM('HINDI','TAMIL','TELUGU','MARATHI','PUNJABI','BENGALI','BHOJPURI','ODIA','MALLALAYAM','ENGLISH'),
    PRIMARY KEY (movie_id),
    UNIQUE KEY uk_movie_name (movie_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE theaters (
    theater_id INT NOT NULL AUTO_INCREMENT,
    theater_name VARCHAR(255),
    address VARCHAR(255),
    no_of_screens INT,
    PRIMARY KEY (theater_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE theater_seat (
    theater_seat_id INT NOT NULL AUTO_INCREMENT,
    seat_no VARCHAR(255),
    seat_type ENUM('CLASSIC','PREMIUM'),
    theater_theater_id INT,
    PRIMARY KEY (theater_seat_id),
    CONSTRAINT fk_theater_seat_theater FOREIGN KEY (theater_theater_id) REFERENCES theaters (theater_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE shows (
    show_id INT NOT NULL AUTO_INCREMENT,
    show_date DATE,
    show_time TIME(6),
    movie_movie_id INT,
    theater_theater_id INT,
    PRIMARY KEY (show_id),
    CONSTRAINT fk_shows_movie FOREIGN KEY (movie_movie_id) REFERENCES movie (movie_id),
    CONSTRAINT fk_shows_theater FOREIGN KEY (theater_theater_id) REFERENCES theaters (theater_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE show_seats (
    show_seat_id INT NOT NULL AUTO_INCREMENT,
    seat_no VARCHAR(255),
    seat_type ENUM('CLASSIC','PREMIUM'),
    price INT,
    is_available BIT(1) NOT NULL,
    show_show_id INT,
    PRIMARY KEY (show_seat_id),
    CONSTRAINT fk_show_seats_show FOREIGN KEY (show_show_id) REFERENCES shows (show_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tickets (
    ticket_id VARCHAR(255) NOT NULL,
    movie_name VARCHAR(255),
    show_date DATE,
    show_time TIME(6),
    theater_name VARCHAR(255),
    theater_address VARCHAR(255),
    total_amount_paid DOUBLE NOT NULL,
    seat_list VARBINARY(255),
    user_user_id INT,
    PRIMARY KEY (ticket_id),
    CONSTRAINT fk_tickets_user FOREIGN KEY (user_user_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
