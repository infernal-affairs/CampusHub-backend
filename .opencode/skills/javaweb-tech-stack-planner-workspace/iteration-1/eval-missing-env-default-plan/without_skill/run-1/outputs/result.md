# JavaWeb Stack Recommendation (Default Plan)

Given your required technologies, use this **default JavaWeb stack** first:

- **Java**: JDK 17 (LTS)
- **Build Tool**: Maven 3.9+
- **Framework**: Spring Boot 3.2.x
- **Core Spring**: Spring Framework 6.x (via Spring Boot)
- **ORM / Data Access**: MyBatis Spring Boot Starter 3.x
- **Database**: MySQL 8.0.x
- **Connection Pool**: HikariCP (default in Spring Boot)
- **Driver**: MySQL Connector/J 8.3+

## Why this default is safe

- JDK 17 + Spring Boot 3.x is the mainstream, stable enterprise baseline.
- MyBatis 3.x starter works cleanly with Boot 3.x and Jakarta-based ecosystem.
- MySQL 8 is current and widely supported by Spring and JDBC driver versions.
- Maven remains the simplest standard for JavaWeb team collaboration and CI.

## Suggested project baseline

- Packaging: `jar`
- Group/artifact example: `com.example` / `campushub`
- Dependencies:
  - `spring-boot-starter-web`
  - `spring-boot-starter-validation`
  - `mybatis-spring-boot-starter`
  - `mysql-connector-j` (runtime)
  - `spring-boot-starter-test` (test)
- Config style: `application.yml`
- Layering: `controller -> service -> mapper -> mysql`

## What to confirm next (once environment details are available)

1. **JDK on your machine**: exact installed version (`17` preferred, `21` optional).
2. **Database setup**: local MySQL version, host/port, charset (`utf8mb4`), timezone.
3. **OS and shell**: Windows/macOS/Linux (for command/script differences).
4. **IDE**: IntelliJ IDEA / Eclipse / VS Code (plugin guidance differs).
5. **Architecture**: monolith vs microservices, expected module split.
6. **Deployment target**: local VM, Docker, cloud server, or Kubernetes.
7. **Team constraints**: company BOM, internal Maven repo, security/compliance limits.
8. **Non-functional requirements**: expected QPS, transaction complexity, logging/tracing needs.

## Immediate next commands (default)

When ready, you can bootstrap with Spring Initializr and then add MyBatis + MySQL settings.

Typical checks:

- `java -version`
- `mvn -version`
- `mysql --version`

Then lock versions consistently in `pom.xml` and verify one end-to-end API + one MyBatis mapper query.
