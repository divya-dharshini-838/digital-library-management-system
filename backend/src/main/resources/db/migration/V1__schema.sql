CREATE TABLE loan_policy (
    member_type VARCHAR(30) PRIMARY KEY,
    loan_days INT NOT NULL,
    max_books INT NOT NULL,
    fine_per_day DECIMAL(10,2) NOT NULL,
    max_renewals INT NOT NULL
);

CREATE TABLE member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    college_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    member_type VARCHAR(30) NOT NULL,
    department VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_member_policy FOREIGN KEY (member_type) REFERENCES loan_policy(member_type)
);

CREATE TABLE book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    edition VARCHAR(60),
    publisher VARCHAR(150),
    publication_year INT,
    language VARCHAR(60) NOT NULL DEFAULT 'English',
    shelf_location VARCHAR(80),
    cover_url VARCHAR(500),
    description VARCHAR(1500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_book_title ON book(title);
CREATE INDEX idx_book_isbn ON book(isbn);
CREATE INDEX idx_book_created_at ON book(created_at);

CREATE TABLE author (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    biography VARCHAR(1000)
);

CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE book_author (
    book_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    PRIMARY KEY (book_id, author_id),
    CONSTRAINT fk_ba_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE,
    CONSTRAINT fk_ba_author FOREIGN KEY (author_id) REFERENCES author(id)
);

CREATE TABLE book_category (
    book_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (book_id, category_id),
    CONSTRAINT fk_bc_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE,
    CONSTRAINT fk_bc_category FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE book_copy (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    accession_no VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    book_condition VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    acquired_on DATE NOT NULL,
    CONSTRAINT fk_copy_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
);

CREATE INDEX idx_copy_status ON book_copy(status);
CREATE INDEX idx_copy_book_status ON book_copy(book_id, status);

CREATE TABLE loan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    copy_id BIGINT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    renew_count INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_loan_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_loan_copy FOREIGN KEY (copy_id) REFERENCES book_copy(id)
);

CREATE INDEX idx_loan_member_status ON loan(member_id, status);
CREATE INDEX idx_loan_copy_status ON loan(copy_id, status);

CREATE TABLE reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    reserved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'WAITING',
    hold_until DATE,
    CONSTRAINT fk_res_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_res_book FOREIGN KEY (book_id) REFERENCES book(id)
);

CREATE INDEX idx_res_book_status ON reservation(book_id, status, reserved_at);

CREATE TABLE fine (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(120) NOT NULL,
    paid BOOLEAN NOT NULL DEFAULT FALSE,
    receipt_no VARCHAR(80),
    paid_at TIMESTAMP,
    CONSTRAINT fk_fine_loan FOREIGN KEY (loan_id) REFERENCES loan(id)
);
