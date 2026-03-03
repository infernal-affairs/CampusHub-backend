# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 17 (provided)
- Maven: 3.9.6 (provided)
- MySQL: 8.0 (provided)
- Constraints and assumptions: Build a modern, maintainable JavaWeb student management system; no legacy JDK constraints provided.

## 2. Recommended Stack Versions
- Java: 17
- Spring Boot: 3.2.x (recommend 3.2.5 as a stable patch line)
- Spring Framework (managed by Boot): 6.1.x
- MyBatis: mybatis-spring-boot-starter 3.0.x (recommend 3.0.3)
- MySQL: 8.0.x via mysql-connector-j
- Maven: 3.9.6 (current local version is fully suitable)

Fallback option (stability-first): Spring Boot 3.1.x + MyBatis starter 3.0.x, still on Java 17.

## 3. Compatibility Rationale
Java 17 aligns natively with Spring Boot 3.2.x, which is built on Spring Framework 6 and Jakarta EE 9+ namespaces. This gives long-term support alignment and access to current ecosystem libraries.

MyBatis Spring Boot Starter 3.0.x is the correct major line for Boot 3.x, so integration points (auto-configuration and SQL session wiring) match without downgrade compromises.

MySQL 8.0 with mysql-connector-j 8.0.x is the mainstream pairing for modern Spring Boot 3 projects, with stable JDBC behavior and timezone/auth support expected in production-like local environments.

Maven 3.9.6 is modern enough for Boot 3 builds, plugin resolution, and reproducible dependency management without additional toolchain changes.

## 4. Maven Dependencies Snippet
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
        <version>3.0.3</version>
    </dependency>

    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Note: spring-boot-starter-web, mysql-connector-j, and spring-boot-starter-test are version-managed by the Spring Boot BOM. MyBatis starter is pinned explicitly to 3.0.3.

## 5. Setup Steps
1. Generate a Spring Boot 3.2.x Maven project with Java 17 and add the dependencies above.
2. Configure application.yml datasource for MySQL 8.0 (jdbc:mysql://localhost:3306/student_db?useSSL=false&serverTimezone=UTC) and credentials.
3. Create base schema/tables (students, classes, enrollments) and validate charset/collation as utf8mb4.
4. Add MyBatis mapper interfaces + XML (or annotations), then wire service and REST controller layers.
5. Run mvn clean test then mvn spring-boot:run, and verify CRUD endpoints for student management.

## 6. Pending Confirmations
- No hard blocker missing. Optional confirmation: whether you need Redis, security (Spring Security + JWT), or Flyway/Liquibase migrations in the first milestone.
