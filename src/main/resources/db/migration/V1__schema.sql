CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE service_offer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    duration_days INT NOT NULL CHECK (duration_days > 0),
    image VARCHAR(500),
    FOREIGN KEY (category_id) REFERENCES category (id)
);

CREATE TABLE member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    subscription_type VARCHAR(20),
    subscription_expires_on DATE
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    ordered_on DATE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES member (id),
    FOREIGN KEY (service_id) REFERENCES service_offer (id)
);

CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(1000),
    reviewed_on DATE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders (id)
);

CREATE TABLE complaint (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    order_id BIGINT,
    subject VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL,
    opened_on DATE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES member (id),
    FOREIGN KEY (order_id) REFERENCES orders (id)
);
