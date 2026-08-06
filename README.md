# SmartQueue — Spring Boot Edition

This is the **Spring Boot rewrite** of the original SmartQueue Servlet/JSP/JDBC
project. Same domain, same workflow, same token-generation race-condition
handling — but built with idiomatic Spring instead of raw Java EE.

## Tech Stack

| Layer | Original | Spring Boot Edition |
|---|---|---|
| Web tier | Jakarta Servlets + JSP | Spring MVC (`@Controller`) + Thymeleaf |
| Data access | Raw JDBC, hand-written SQL in DAOs | Spring Data JPA (Hibernate) repositories |
| Auth | Custom `AuthFilter` + `AdminDAO` + SHA-256 | Spring Security + BCrypt |
| Transactions | Manual `setAutoCommit(false)` / `commit()` / `rollback()` | Declarative `@Transactional` |
| Build/Run | Maven → WAR → deploy to external Tomcat | Maven → embedded Tomcat, runs as a plain jar |
| JSON API | Hand-built JSON string in `DoctorFetchServlet` | `@RestController` + Jackson auto-serialization |

## Why each Spring piece replaces what it replaces

- **Spring MVC controllers** replace the Servlets. Instead of one servlet with
  an `action` parameter and an if/else chain, each operation is its own
  `@GetMapping`/`@PostMapping` method (`TokenController`, `DashboardController`).
- **Spring Data JPA** replaces the DAO layer. `DepartmentRepository`,
  `DoctorRepository`, etc. are just interfaces — Spring generates the SQL at
  runtime from the method name or an `@Query` annotation. No `ResultSet`
  mapping code anywhere.
- **Hibernate** (used underneath Spring Data JPA) replaces raw JDBC — entities
  like `Token`, `Patient`, `Department` are annotated classes; Hibernate
  manages `INSERT`/`UPDATE`/`SELECT` and object relationships (`@ManyToOne`).
- **Spring Security** replaces `AuthFilter` + `AdminDAO` + `PasswordUtil`
  entirely. Login, logout, session handling, and route protection are all
  configured declaratively in `SecurityConfig` — no custom filter code.
- **`@Transactional`** replaces the manual JDBC transaction block in the old
  `TokenDAO.generateToken()`. The race-condition-safe atomic counter
  increment is now done with a **pessimistic row lock**
  (`DailyCounterRepository.findForUpdate`) instead of
  `INSERT ... ON DUPLICATE KEY UPDATE` — same guarantee, different mechanism.
- **Thymeleaf** replaces JSP. Server-side templates, same Bootstrap 5.3 UI,
  same vanilla-JS `fetch()` AJAX call for the doctor dropdown (the API
  contract is unchanged — only how the JSON gets built server-side changed).

## How to Run

### Prerequisites
- Java 17+
- Apache Maven 3.9+
- MySQL 8.x running locally

### Steps

```bash
# 1. Create the database (or let the app do it — see below)
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS smartqueue_db"

# 2. Update DB credentials in:
#    src/main/resources/application.properties
#    (spring.datasource.username / spring.datasource.password)

# 3. Build and run — no external Tomcat needed, Spring Boot has one embedded
mvn spring-boot:run
```

Or build a runnable jar:
```bash
mvn clean package
java -jar target/SmartQueue-Spring.jar
```

### First run
- Hibernate auto-creates all tables (`ddl-auto=update`).
- `data.sql` seeds departments, doctors, and two admin accounts.
- Open: `http://localhost:8080/SmartQueue/login`

**Default credentials:**
- `admin` / `admin123` (ROLE_ADMIN)
- `reception` / `admin123` (ROLE_RECEPTIONIST)

*(Passwords are BCrypt-hashed, not SHA-256, unlike the original project.)*

## Running in Eclipse

1. `File → Import → Maven → Existing Maven Projects` → select this folder.
2. No Dynamic Web Project / Tomcat server setup needed this time — Spring
   Boot bundles its own embedded Tomcat.
3. Right-click `SmartQueueApplication.java` → `Run As → Java Application`.
4. That's it — no WAR deployment step, no external Tomcat config.

## Project Structure

```
SmartQueue-Spring/
├── pom.xml
├── sql/
│   └── schema_reference.sql        ← documentation only; Hibernate creates tables itself
└── src/main/
    ├── java/com/smartqueue/
    │   ├── SmartQueueApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java          ← replaces AuthFilter
    │   │   └── CustomUserDetailsService.java ← replaces AdminDAO.authenticate()
    │   ├── entity/                          ← replaces model/ (now JPA-annotated)
    │   │   ├── Department.java
    │   │   ├── Doctor.java
    │   │   ├── Patient.java
    │   │   ├── Token.java
    │   │   ├── TokenStatus.java
    │   │   ├── DailyCounter.java
    │   │   └── AdminUser.java               ← implements Spring Security's UserDetails
    │   ├── repository/                      ← replaces dao/ (Spring Data JPA)
    │   │   ├── DepartmentRepository.java
    │   │   ├── DoctorRepository.java
    │   │   ├── PatientRepository.java
    │   │   ├── TokenRepository.java
    │   │   ├── DailyCounterRepository.java
    │   │   └── AdminUserRepository.java
    │   ├── service/                         ← business logic + @Transactional boundaries
    │   │   ├── TokenService.java            ← core: race-condition-safe token generation
    │   │   ├── PatientService.java
    │   │   ├── DepartmentService.java
    │   │   └── DoctorService.java
    │   ├── controller/                      ← replaces servlet/ (Spring MVC)
    │   │   ├── LoginController.java
    │   │   ├── DashboardController.java
    │   │   ├── TokenController.java
    │   │   └── DoctorApiController.java     ← replaces DoctorFetchServlet (REST JSON)
    │   └── dto/
    │       ├── TokenGenerationForm.java
    │       └── DoctorDTO.java
    └── resources/
        ├── application.properties
        ├── data.sql                          ← seed data (BCrypt-hashed passwords)
        └── templates/                        ← replaces WEB-INF/views/*.jsp
            ├── login.html
            ├── dashboard.html
            ├── generate_token.html
            ├── queue.html
            ├── token_slip.html
            └── fragments/navbar.html
```

## Interview angle: "why would you migrate to Spring?"

This is the natural follow-up question if you present both versions. Key
points to make:

- **Less boilerplate, same guarantees.** The DAO layer's SQL and manual
  `ResultSet` mapping disappear, but the actual data model and business
  rules (race-condition-safe token numbering, status transitions) are
  unchanged — Spring just removes repetitive plumbing.
- **Security is safer by default.** Spring Security handles CSRF protection,
  session fixation protection, and password encoding correctly out of the
  box — things easy to get subtly wrong in a hand-rolled `AuthFilter`.
- **Trade-off to be honest about:** the original project proves you
  understand what's happening *underneath* JDBC/Servlets. The Spring version
  proves you can be productive with the tools most teams actually use in
  production. Good to be able to speak to both.
