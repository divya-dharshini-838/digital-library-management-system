# Athenaeum — Digital Library Management System (DLMS)

A full-stack University Digital Library Management System (OPAC & Circulation) built with **Vue.js 3, Vuetify 3, Pinia, Vite, Java 21, Spring Boot 3.4, Spring Security (JWT), Flyway, SpringDoc OpenAPI (Swagger)**, and **MySQL Server 8.0**.

---

## Key Features
- **Secure Authentication & RBAC**: Self-registration (pending librarian approval), 8-hour JWT login, password change, and role-based access (`ADMIN`, `LIBRARIAN`, `MEMBER`).
- **Role-Based Dashboards**:
  - **Admin**: System KPIs, Chart.js analytics, librarian account creation, member approval/deactivation, and configurable loan policies (`loan_days`, `max_books`, `fine_per_day`, `max_renewals`).
  - **Librarian**: Barcode-ready Circulation Desk (Issue, Return, Renew, Mark Lost), overdue & fine ledger with receipt tracking, reservation queue, catalogue & physical copy CRUD, and printable No-Dues certificates.
  - **Student / Faculty**: OPAC search with category chips, language & availability filters, real-time copy availability (`X of Y available`), New Arrivals (last 30 days), title reservations, loan renewal, borrowing history, and fine ledger.
- **Database & Migrations**: MySQL Server 8.0 with Flyway-managed schema ([`V1__schema.sql`](backend/src/main/resources/db/migration/V1__schema.sql)) and seed data ([`V2__seed_data.sql`](backend/src/main/resources/db/migration/V2__seed_data.sql)) containing 20 academic volumes, 35 physical copies, 20 authors, and 8 categories.

---

## Screenshots

### Login Portal
![Login Page](docs/screenshots/login.png)

### Librarian Dashboard & Analytics
![Dashboard](docs/screenshots/dashboard.png)

### Admin Console
![Admin Dashboard](docs/screenshots/admin-dashboard.png)

### Student / Faculty Member Portal
![Student Dashboard](docs/screenshots/student-dashboard.png)

### OPAC Catalogue Search
![OPAC Catalogue](docs/screenshots/catalogue.png)

### Circulation Desk
![Circulation Desk](docs/screenshots/circulation.png)

### Reports & No-Dues Clearance
![Reports](docs/screenshots/reports.png)

---

## Demo Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@university.edu` | `Admin@123` |
| **Librarian** | `librarian@university.edu` | `Librarian@123` |
| **Student** | `student@university.edu` | `Student@123` |
| **Faculty** | `faculty@university.edu` | `Faculty@123` |

---

## Installation & Running Locally

### Prerequisites
- **Java 21** (JDK 21+)
- **Maven 3.9+** (or Maven Wrapper)
- **Node.js 20+** and **npm**
- **MySQL Server 8.0** running on `localhost:3306`

### 1. Configure Environment Variables (`.env`)
Copy `.env.example` to `.env` in the project root and set your local MySQL credentials:
```bash
cp .env.example .env
```
Edit `.env`:
```env
DB_URL=jdbc:mysql://localhost:3306/library_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=ChangeThisToAStrongRandomSecretKeyAtLeast32Chars!
JWT_EXPIRATION_MS=28800000
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000,http://localhost:80
```
> `.env` is listed in `.gitignore` and is never committed to version control.

### 2. Start the Spring Boot Backend
Spring Boot automatically imports `.env` and runs Flyway migrations on startup:
```bash
cd backend
mvn spring-boot:run
```
- API Base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Start the Vue 3 Frontend
```bash
cd frontend
npm install
npm run dev
```
- Application URL: `http://localhost:5173`

### Alternative: Docker Compose
```bash
docker compose up --build
```

---

## Running Tests
- **Backend** (JUnit 5, Mockito, MockMvc, `@DataJpaTest`):
  ```bash
  cd backend && mvn test
  ```
- **Frontend** (Vitest + Vue Test Utils):
  ```bash
  cd frontend && npm test
  ```

---

## API Documentation
- Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`
- Postman Collection: [`postman_collection.json`](postman_collection.json)
