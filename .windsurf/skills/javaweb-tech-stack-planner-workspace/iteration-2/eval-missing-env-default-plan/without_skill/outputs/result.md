# JavaWeb Stack Recommendation (Default Plan)

You asked for a JavaWeb stack that must include **Spring**, **Spring Boot**, **MyBatis**, **Maven**, and **MySQL**. Since your local environment details are not available yet, here is a practical default plan that works for most Windows/macOS/Linux setups.

## Recommended Default Stack

- **JDK**: 17 (LTS)
- **Build Tool**: Maven 3.9+
- **Framework**: Spring Boot 3.3.x
- **Core Spring Modules**: Spring Web, Spring Validation, Spring Transaction
- **ORM/SQL Layer**: MyBatis Spring Boot Starter 3.x
- **Database**: MySQL 8.0.x
- **Connection Pool**: HikariCP (Spring Boot default)
- **DB Migration**: Flyway (recommended)
- **Testing**: JUnit 5 + Spring Boot Test + Testcontainers (optional but strongly recommended)
- **Packaging/Run**: `jar` with embedded Tomcat (default Spring Boot mode)

## Dependency Baseline (Maven)

Use these starter dependencies in `pom.xml`:

- `spring-boot-starter-web`
- `spring-boot-starter-validation`
- `spring-boot-starter-jdbc`
- `org.mybatis.spring.boot:mybatis-spring-boot-starter:3.x`
- `com.mysql:mysql-connector-j`
- `org.flywaydb:flyway-core` (recommended)
- `spring-boot-starter-test` (test scope)

## Suggested Project Structure

- `controller` for API endpoints
- `service` for business logic
- `mapper` for MyBatis interfaces
- `domain` (or `entity`) for models
- `resources/mapper/*.xml` for SQL mappings (if using XML style)

## Default Configuration Template

In `application.yml` (example values):

- `server.port: 8080`
- `spring.datasource.url: jdbc:mysql://localhost:3306/app_db?useSSL=false&serverTimezone=UTC&characterEncoding=utf8`
- `spring.datasource.username: root`
- `spring.datasource.password: <your_password>`
- `mybatis.mapper-locations: classpath:mapper/*.xml`
- `mybatis.configuration.map-underscore-to-camel-case: true`

## What To Confirm Later (Environment Checklist)

Please confirm these once you know your environment, so the plan can be finalized accurately:

1. **JDK version** installed (17 or 21)
2. **OS** (Windows/macOS/Linux) and shell (PowerShell/bash)
3. **MySQL version** and whether local or remote instance is used
4. **Database access policy** (username/password auth, port, firewall)
5. **Preferred MyBatis style** (XML mapper vs annotation mapper)
6. **Packaging target** (standalone jar, Docker, or external Tomcat)
7. **Team constraints** (company Maven mirror, private artifact repo)
8. **Deployment environment** (dev/test/prod profiles needed now?)

## Minimal Execution Plan

1. Create Spring Boot Maven project (Java 17, Boot 3.3.x).
2. Add required dependencies (Spring + MyBatis + MySQL).
3. Configure datasource and MyBatis mapping.
4. Add one sample module (`User`) with controller/service/mapper.
5. Verify with one CRUD API and one integration test.
6. Add Flyway migration for schema versioning.

This default is safe and modern for new JavaWeb projects, and can be adjusted once your local environment details are confirmed.
