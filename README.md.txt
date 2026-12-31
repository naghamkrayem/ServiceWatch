# ServiceWatch
### Centralized Application Monitoring and Logging System

**Course:** Object-Oriented Programming II (OOP2)  
**Academic Year:** 2026–2027  
**Developed by:** [Mariam Khalifeh] & [Nagham krayem]

---

## 1. Project Overview

ServiceWatch is a Java-based monitoring system designed to centralize application logs and monitor the availability of independent desktop applications.

The system provides a central JavaFX dashboard, a reusable Software Development Kit (SDK), a relational database, and two demonstration applications representing Sales and Stock services.

Applications communicate with the central monitor through a lightweight TCP protocol using UTF-8 JSON messages.

## 2. Main Features

- Centralized collection and storage of application logs.
- Support for DEBUG, INFO, WARN and ERROR severity levels.
- Combined application, severity, date and message filters.
- Log details and severity-based summary counts.
- Periodic health checks and historical health records.
- Application registration, editing and monitoring management.
- Manual and automatic dashboard refresh.
- Asynchronous logging using a bounded, thread-safe queue.
- Connection failure handling and controlled shutdown.
- Persistent storage using MySQL.

## 3. Project Structure

| Project | Description |
|---|---|
| `Service_WatchProject_Final_Integration` | Central monitoring system and JavaFX dashboard |
| `servicewatch-sdk` | Independent reusable Java SDK |
| `servicewatch-sales-demo` | Independent Sales desktop application |
| `servicewatch-stock-demo` | Independent Stock desktop application |

The central monitoring system is the only running application that communicates directly with the database. Both demonstration applications use the same SDK JAR.

## 4. Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| JavaFX 21.0.6 | Graphical interfaces |
| MySQL 8 | Persistent relational storage |
| JDBC | Database connectivity |
| Gson 2.11.0 | SDK JSON serialization and parsing |
| TCP Sockets | Network communication |
| Java Concurrency | Background processing and thread coordination |
| Maven | Dependency management and packaging |

## 5. Prerequisites

Before running the system, install:

- JDK 21 or a compatible newer JDK.
- MySQL Server 8.
- IntelliJ IDEA or another compatible Java IDE.
- Maven, or use the provided Maven Wrapper.

Ensure that ports 9000, 9001 and 9002 are available.

## 6. Database Setup

1. Start MySQL Server.
2. Execute `schema.sql` from the central monitoring project.
3. Optionally execute `seeds.sql` once to insert demonstration records into a fresh database.
4. Configure the database credentials in the central project's `DBConnection.java`.

Database name: `servicewatch`

The database contains three main tables:

- `applications`
- `logs`
- `health_checks`

Existing records are preserved when the monitoring system restarts.

## 7. Build Instructions

Open a terminal inside `servicewatch-sdk` and execute:

```powershell
.\mvnw.cmd clean install
```

This generates and installs the reusable SDK JAR:

```text
servicewatch-sdk-1.0.0.jar
```

Then execute the following command separately inside the central monitor, Sales and Stock projects:

```powershell
.\mvnw.cmd clean package
```

## 8. Running the System

Start the applications in the following order.

### Central Monitor

Open a terminal inside `Service_WatchProject_Final_Integration` and execute:

```powershell
.\mvnw.cmd javafx:run
```

The dashboard starts the log collector and health monitoring services automatically.

### Sales Application

Open `servicewatch-sales-demo` in IntelliJ IDEA and run:

```text
SalesServiceApplication.java
```

### Stock Application

Open `servicewatch-stock-demo` in IntelliJ IDEA and run:

```text
StockServiceApplication.java
```

Use the demonstration application buttons to generate INFO, WARN and ERROR events.

The generated logs and application health statuses can be viewed from the central monitoring dashboard.

## 9. Default Network Configuration

| Component | Host | Port |
|---|---|---|
| Central Collector | localhost | 9000 |
| Sales Health Listener | localhost | 9001 |
| Stock Health Listener | localhost | 9002 |
| MySQL Server | localhost | 3306 |

Central monitoring settings are managed through `monitor.properties`.

## 10. Testing

Verification covers:

- TCP protocol and collector responses.
- JDBC operations and persistent storage.
- Combined filtering and summary counts.
- Health status transitions and history.
- SDK queue management and serialization.
- Collector unavailability and recovery.
- Application responsiveness and shutdown.

The central monitor and SDK contain standalone Java test programs under `src/test/java`. These tests can be executed manually through their `main()` methods.

All four Maven projects have been successfully compiled and packaged.

## 11. Additional Documentation

- `Integration_Guide.md` — SDK integration and configuration.
- `docs/protocol.md` — TCP communication protocol, located in the central project.
- Technical Report — Architecture, design decisions, verification results and team contributions.

---

**ServiceWatch | OOP2 Academic Project**
