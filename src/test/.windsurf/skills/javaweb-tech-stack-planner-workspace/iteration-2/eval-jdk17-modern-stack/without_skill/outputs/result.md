# JavaWeb Student Management System Tech Stack (JDK 17, Maven 3.9.6, MySQL 8.0)

## Recommended Stack
- Java: 17 (LTS)
- Build: Maven 3.9.6
- Framework: Spring Boot 3.2.5
- Data Access: Spring Data JPA + Hibernate ORM 6.4.x
- Web: Spring MVC (spring-boot-starter-web)
- View Layer (choose one): Thymeleaf 3.1.x for SSR pages, or a separate frontend with REST backend
- Validation: Jakarta Bean Validation (Hibernate Validator via starter)
- Security: Spring Security 6.2.x
- Database: MySQL 8.0 + MySQL Connector/J 8.3.x
- Connection Pool: HikariCP (default in Spring Boot)
- Migrations: Flyway 10.x
- Logging: Logback (via Spring Boot starter logging)
- Testing: JUnit 5 + Spring Boot Test + Testcontainers (MySQL)

## Version Rationale
- Spring Boot 3.2.5 aligns with Java 17+, Jakarta EE 10 namespaces, and stable enterprise usage.
- Hibernate 6.x is the default generation for Boot 3 and improves SQL dialect support and type handling for MySQL 8.
- MySQL Connector/J 8.3.x is modern and compatible with MySQL 8.0 authentication and protocol updates.
- Flyway keeps schema changes versioned, repeatable, and CI/CD friendly.
- Spring Security 6.x matches Boot 3 and Jakarta APIs, avoiding javax/jakarta conflicts.
- Testcontainers gives reliable integration tests against real MySQL behavior.

## Key pom.xml Dependencies

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>mysql</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

## Recommended Parent

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

Using the Spring Boot parent minimizes version drift and transitive incompatibilities.
