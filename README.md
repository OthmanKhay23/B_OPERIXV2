# B_OPERIXV2 – Spring Boot Backend

A production-ready **Java 17 / Spring Boot 3.2** backend for the OPERIXV2 application, connected to **SQL Server** and exposing REST APIs consumed by the React frontend.

---

## 🚀 Technologies

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | Microsoft SQL Server (via `mssql-jdbc`) |
| ORM | Spring Data JPA / Hibernate |
| Authentication | Spring Security + JWT (`jjwt 0.12`) |
| Real-time | Spring WebSocket (STOMP over SockJS) |
| File Imports | Apache POI 5.2 (Excel `.xlsx` parsing) |
| API Docs | SpringDoc OpenAPI 3 / Swagger UI |
| Build tool | Maven 3.8+ |

---

## 📁 Project Structure

```
src/main/java/com/operix/backend/
├── OperixApplication.java        # Entry point
├── config/
│   ├── SecurityConfig.java       # JWT security filter chain
│   └── WebSocketConfig.java      # STOMP WebSocket broker
├── security/
│   ├── JwtTokenProvider.java     # Token generation & validation
│   ├── JwtAuthenticationFilter.java
│   └── UserDetailsServiceImpl.java
├── controllers/
│   ├── HealthController.java     # GET /api/health
│   ├── AuthController.java       # POST /api/auth/login
│   └── ImportController.java     # POST /api/import/excel
├── services/
│   └── ExcelService.java         # Excel file parsing
├── models/
│   ├── User.java
│   └── dto/
│       ├── AuthRequest.java
│       └── AuthResponse.java
├── repositories/
│   └── UserRepository.java
└── websockets/
    └── NotificationHandler.java  # STOMP @MessageMapping
```

---

## ⚙️ Configuration

### 1. SQL Server credentials

Open `src/main/resources/application.yml` and update the placeholders, **or** export the following environment variables:

```bash
export DB_USERNAME=your_sql_server_username
export DB_PASSWORD=your_sql_server_password
```

The default connection string targets `localhost:1433` with database `operix_db`. Adjust the `url` property in `application.yml` if needed:

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=operix_db;encrypt=true;trustServerCertificate=true
    username: ${DB_USERNAME:your_username}
    password: ${DB_PASSWORD:your_password}
```

### 2. JWT secret

Export the secret (must be **Base64-encoded**, at least 256 bits):

```bash
export JWT_SECRET=<your_base64_encoded_secret>
export JWT_EXPIRATION=86400000  # 24 h in ms (optional, default applied)
```

---

## 🔨 Build & Run

### Prerequisites
- Java 17+
- Maven 3.8+
- A running SQL Server instance (or Docker – see below)

### Run locally

```bash
# 1. Clone the repo
git clone https://github.com/OthmanKhay23/B_OPERIXV2.git
cd B_OPERIXV2

# 2. Set credentials (or edit application.yml)
export DB_USERNAME=sa
export DB_PASSWORD=YourStrong!Passw0rd
export JWT_SECRET=dGVzdFNlY3JldEtleUZvck9wZXJpeEFwcGxpY2F0aW9uMTIz

# 3. Start the application
mvn spring-boot:run
```

The API will be available at **http://localhost:8080**.

### Package as JAR

```bash
mvn clean package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

---

## 🐳 Quick SQL Server with Docker

```bash
docker run -e "ACCEPT_EULA=Y" \
           -e "SA_PASSWORD=YourStrong!Passw0rd" \
           -p 1433:1433 \
           --name operix-sqlserver \
           -d mcr.microsoft.com/mssql/server:2022-latest
```

Then set `DB_USERNAME=sa` and `DB_PASSWORD=YourStrong!Passw0rd`.

---

## 📖 API Documentation (Swagger UI)

Once the application is running, open:

```
http://localhost:8080/swagger-ui.html
```

---

## 🔌 WebSocket

Connect with any STOMP-over-SockJS client to:

```
ws://localhost:8080/ws
```

| Destination | Direction | Description |
|-------------|-----------|-------------|
| `/app/notify` | Client → Server | Send a notification payload |
| `/topic/notifications` | Server → Client | Broadcast notifications |

---

## 🧪 Running Tests

```bash
mvn test
```

Tests use an in-memory H2 database (no SQL Server needed for CI).

