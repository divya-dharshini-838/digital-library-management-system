-- Loan policies
INSERT INTO loan_policy (member_type, loan_days, max_books, fine_per_day, max_renewals) VALUES
('STUDENT', 14, 3, 2.00, 1),
('FACULTY', 30, 10, 2.00, 2);

-- Categories
INSERT INTO category (id, name, description) VALUES
(1, 'Computer Science', 'Algorithms, operating systems, databases, networks, and software engineering'),
(2, 'Mathematics', 'Linear algebra, calculus, discrete mathematics, probability and statistics'),
(3, 'Electrical Engineering', 'Circuits, signals, power systems, and embedded hardware'),
(4, 'Mechanical Engineering', 'Thermodynamics, fluid mechanics, machine design, and manufacturing'),
(5, 'Physics', 'Classical mechanics, quantum physics, optics, and electromagnetics'),
(6, 'Literature & Humanities', 'Classic fiction, academic writing, history, and philosophy'),
(7, 'Management & Economics', 'Engineering economics, operations research, and organizational behavior'),
(8, 'Reference & Competitive', 'Handbooks, encyclopedias, and GATE/GRE reference volumes');

-- Authors
INSERT INTO author (id, name, biography) VALUES
(1, 'Abraham Silberschatz', 'Professor of Computer Science at Yale University, co-author of Operating System Concepts and Database System Concepts.'),
(2, 'Peter Baer Galvin', 'Principal author and systems architect specializing in operating systems.'),
(3, 'Greg Gagne', 'Chair of Computer Science at Westminster University.'),
(4, 'Thomas H. Cormen', 'Professor Emeritus of Computer Science at Dartmouth College.'),
(5, 'Charles E. Leiserson', 'Professor of Computer Science and Engineering at MIT.'),
(6, 'Ronald L. Rivest', 'Institute Professor at MIT and co-inventor of RSA.'),
(7, 'Robert C. Martin', 'Software engineer and author known for Clean Code and Agile Principles.'),
(8, 'Martin Kleppmann', 'Associate Professor at University of Cambridge, author of Designing Data-Intensive Applications.'),
(9, 'Craig Walls', 'Principal engineer and author of Spring in Action.'),
(10, 'Joshua Bloch', 'Software engineer and author of Effective Java.'),
(11, 'Gilbert Strang', 'Professor of Mathematics at MIT, renowned for linear algebra textbooks.'),
(12, 'Kenneth H. Rosen', 'Mathematician and author of Discrete Mathematics and Its Applications.'),
(13, 'Adel S. Sedra', 'Professor of Electrical and Computer Engineering, co-author of Microelectronic Circuits.'),
(14, 'Yunus A. Cengel', 'Professor Emeritus of Mechanical Engineering at University of Nevada, Reno.'),
(15, 'David J. Griffiths', 'Professor of Physics at Reed College, author of Introduction to Electrodynamics.'),
(16, 'George Orwell', 'English novelist and essayist known for Nineteen Eighty-Four and Animal Farm.'),
(17, 'Andrew S. Tanenbaum', 'Professor Emeritus of Computer Science at Vrije Universiteit Amsterdam.'),
(18, 'Stuart Russell', 'Professor of Computer Science at UC Berkeley, co-author of AI: A Modern Approach.'),
(19, 'Peter Norvig', 'Computer scientist and co-author of Artificial Intelligence: A Modern Approach.'),
(20, 'Erich Gamma', 'Computer scientist and co-author of Design Patterns (Gang of Four).');

-- Books (20 realistic university library titles)
INSERT INTO book (id, isbn, title, edition, publisher, publication_year, language, shelf_location, description, created_at) VALUES
(1, '9781119800361', 'Operating System Concepts', '10th Edition', 'Wiley', 2021, 'English', 'CS-A1-01', 'Comprehensive coverage of process management, concurrency, memory management, file systems, and distributed architectures.', CURRENT_TIMESTAMP),
(2, '9780262046305', 'Introduction to Algorithms', '4th Edition', 'MIT Press', 2022, 'English', 'CS-A1-04', 'Authoritative guide to algorithms, data structures, dynamic programming, graph theory, and NP-completeness.', CURRENT_TIMESTAMP),
(3, '9781260575798', 'Database System Concepts', '7th Edition', 'McGraw-Hill', 2020, 'English', 'CS-A2-02', 'Foundational concepts of relational databases, SQL, transaction management, indexing, and query optimization.', CURRENT_TIMESTAMP),
(4, '9780132350884', 'Clean Code: A Handbook of Agile Software Craftsmanship', '1st Edition', 'Prentice Hall', 2008, 'English', 'CS-B1-07', 'Practical principles, patterns, and practices for writing readable, maintainable, and testable software.', CURRENT_TIMESTAMP),
(5, '9781449373320', 'Designing Data-Intensive Applications', '1st Edition', 'O''Reilly Media', 2017, 'English', 'CS-B2-03', 'Deep dive into the architecture of scalable, reliable, and maintainable distributed data systems.', CURRENT_TIMESTAMP),
(6, '9781617297571', 'Spring in Action', '6th Edition', 'Manning Publications', 2022, 'English', 'CS-B3-01', 'Hands-on guide to building enterprise Java applications with Spring Boot, Spring Data, and Spring Security.', CURRENT_TIMESTAMP),
(7, '9780134685991', 'Effective Java', '3rd Edition', 'Addison-Wesley', 2018, 'English', 'CS-B3-05', 'Essential best practices and idioms for designing robust, high-performance Java programs.', CURRENT_TIMESTAMP),
(8, '9780133594140', 'Computer Networks', '5th Edition', 'Pearson', 2011, 'English', 'CS-C1-02', 'Complete introduction to network protocols, TCP/IP, routing, wireless networks, and application-layer services.', CURRENT_TIMESTAMP),
(9, '9780134610993', 'Artificial Intelligence: A Modern Approach', '4th Edition', 'Pearson', 2020, 'English', 'CS-C2-01', 'Standard reference covering search, logic, probabilistic reasoning, machine learning, and robotics.', CURRENT_TIMESTAMP),
(10, '9780201633610', 'Design Patterns: Elements of Reusable Object-Oriented Software', '1st Edition', 'Addison-Wesley', 1994, 'English', 'CS-B1-02', 'Classic catalog of 23 foundational object-oriented design patterns for flexible software architecture.', '2026-08-25 10:00:00'),
(11, '9780980232776', 'Introduction to Linear Algebra', '5th Edition', 'Wellesley-Cambridge Press', 2016, 'English', 'MA-A1-01', 'Clear geometric and algebraic introduction to vector spaces, eigenvalues, SVD, and matrix factorizations.', '2026-09-20 10:00:00'),
(12, '9781259676512', 'Discrete Mathematics and Its Applications', '8th Edition', 'McGraw-Hill', 2019, 'English', 'MA-A2-03', 'Logic, proofs, combinatorics, graph theory, and discrete structures for computer science and engineering.', '2026-10-15 10:00:00'),
(13, '9780190853464', 'Microelectronic Circuits', '8th Edition', 'Oxford University Press', 2020, 'English', 'EE-A1-01', 'Analysis and design of analog and digital microelectronic circuits using MOSFETs and BJTs.', CURRENT_TIMESTAMP),
(14, '9781260048827', 'Thermodynamics: An Engineering Approach', '9th Edition', 'McGraw-Hill', 2019, 'English', 'ME-A1-02', 'Core principles of energy, entropy, power cycles, and refrigeration with real-world engineering examples.', '2026-11-05 10:00:00'),
(15, '9781108420419', 'Introduction to Electrodynamics', '4th Edition', 'Cambridge University Press', 2017, 'English', 'PH-A1-01', 'Undergraduate classic covering electrostatics, magnetostatics, Maxwell equations, and radiation.', '2026-10-01 10:00:00'),
(16, '9780141036144', 'Nineteen Eighty-Four', 'Reprint Edition', 'Penguin Classics', 2008, 'English', 'LH-A1-04', 'George Orwell''s enduring dystopian masterpiece exploring surveillance, truth, and political power.', '2026-06-15 10:00:00'),
(17, '9781492078005', 'Head First Design Patterns', '2nd Edition', 'O''Reilly Media', 2021, 'English', 'CS-B1-09', 'Visually engaging guide to object-oriented design patterns in modern Java.', CURRENT_TIMESTAMP),
(18, '9780134093413', 'Campbell Biology', '11th Edition', 'Pearson', 2017, 'English', 'REF-A1-01', 'Comprehensive reference volume on cellular biology, genetics, evolution, and ecology.', '2026-07-10 10:00:00'),
(19, '9780262035613', 'Deep Learning', '1st Edition', 'MIT Press', 2016, 'English', 'CS-C2-08', 'Mathematical and conceptual foundation of deep neural networks, optimization, and representation learning.', '2026-12-15 10:00:00'),
(20, '9780134494166', 'Clean Architecture', '1st Edition', 'Prentice Hall', 2017, 'English', 'CS-B1-08', 'A craftsman''s guide to software structure, component boundaries, and maintainable system design.', CURRENT_TIMESTAMP);

-- Book Authors
INSERT INTO book_author (book_id, author_id) VALUES
(1, 1), (1, 2), (1, 3),
(2, 4), (2, 5), (2, 6),
(3, 1),
(4, 7),
(5, 8),
(6, 9),
(7, 10),
(8, 17),
(9, 18), (9, 19),
(10, 20),
(11, 11),
(12, 12),
(13, 13),
(14, 14),
(15, 15),
(16, 16),
(17, 20),
(18, 12),
(19, 4),
(20, 7);

-- Book Categories
INSERT INTO book_category (book_id, category_id) VALUES
(1, 1), (2, 1), (2, 2), (3, 1), (4, 1), (5, 1),
(6, 1), (7, 1), (8, 1), (9, 1), (10, 1),
(11, 2), (12, 2), (12, 1), (13, 3), (14, 4),
(15, 5), (16, 6), (17, 1), (18, 8), (19, 1), (19, 2), (20, 1);

-- Physical Copies (50+ realistic accession numbers)
INSERT INTO book_copy (id, book_id, accession_no, status, book_condition, acquired_on) VALUES
(1, 1, 'ACC-001001', 'AVAILABLE', 'GOOD', '2024-07-15'),
(2, 1, 'ACC-001002', 'AVAILABLE', 'GOOD', '2024-07-15'),
(3, 1, 'ACC-001003', 'AVAILABLE', 'GOOD', '2024-07-15'),
(4, 2, 'ACC-001004', 'AVAILABLE', 'GOOD', '2024-08-01'),
(5, 2, 'ACC-001005', 'AVAILABLE', 'GOOD', '2024-08-01'),
(6, 2, 'ACC-001006', 'AVAILABLE', 'GOOD', '2024-08-01'),
(7, 3, 'ACC-001007', 'AVAILABLE', 'GOOD', '2024-08-10'),
(8, 3, 'ACC-001008', 'AVAILABLE', 'GOOD', '2024-08-10'),
(9, 4, 'ACC-001009', 'AVAILABLE', 'GOOD', '2024-09-05'),
(10, 4, 'ACC-001010', 'AVAILABLE', 'GOOD', '2024-09-05'),
(11, 5, 'ACC-001011', 'AVAILABLE', 'GOOD', '2025-01-12'),
(12, 5, 'ACC-001012', 'AVAILABLE', 'GOOD', '2025-01-12'),
(13, 6, 'ACC-001013', 'AVAILABLE', 'GOOD', '2025-02-01'),
(14, 6, 'ACC-001014', 'AVAILABLE', 'GOOD', '2025-02-01'),
(15, 7, 'ACC-001015', 'AVAILABLE', 'GOOD', '2025-02-18'),
(16, 7, 'ACC-001016', 'AVAILABLE', 'GOOD', '2025-02-18'),
(17, 8, 'ACC-001017', 'AVAILABLE', 'GOOD', '2025-03-10'),
(18, 8, 'ACC-001018', 'AVAILABLE', 'DAMAGED', '2023-06-11'),
(19, 9, 'ACC-001019', 'AVAILABLE', 'GOOD', '2025-04-02'),
(20, 9, 'ACC-001020', 'AVAILABLE', 'GOOD', '2025-04-02'),
(21, 10, 'ACC-001021', 'AVAILABLE', 'GOOD', '2023-11-20'),
(22, 11, 'ACC-001022', 'AVAILABLE', 'GOOD', '2024-01-15'),
(23, 11, 'ACC-001023', 'AVAILABLE', 'GOOD', '2024-01-15'),
(24, 12, 'ACC-001024', 'AVAILABLE', 'GOOD', '2024-03-22'),
(25, 12, 'ACC-001025', 'AVAILABLE', 'GOOD', '2024-03-22'),
(26, 13, 'ACC-001026', 'AVAILABLE', 'GOOD', '2025-05-01'),
(27, 13, 'ACC-001027', 'AVAILABLE', 'GOOD', '2025-05-01'),
(28, 14, 'ACC-001028', 'AVAILABLE', 'GOOD', '2024-09-14'),
(29, 15, 'ACC-001029', 'AVAILABLE', 'GOOD', '2024-10-03'),
(30, 16, 'ACC-001030', 'AVAILABLE', 'GOOD', '2023-08-19'),
(31, 17, 'ACC-001031', 'AVAILABLE', 'GOOD', '2025-06-10'),
(32, 18, 'ACC-001032', 'AVAILABLE', 'GOOD', '2023-04-12'),
(33, 19, 'ACC-001033', 'AVAILABLE', 'GOOD', '2026-12-15'),
(34, 19, 'ACC-001034', 'AVAILABLE', 'GOOD', '2026-12-15'),
(35, 20, 'ACC-001035', 'AVAILABLE', 'GOOD', '2026-12-01');
