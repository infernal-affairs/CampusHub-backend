# JavaWeb Student Management System - Recommended Stack (JDK 17 / Maven 3.9.6 / MySQL 8.0)

## Recommended Stack

- **Java:** 17 (LTS)
- **Build Tool:** Maven 3.9.6
- **Framework:** Spring Boot **3.2.x** (Jakarta EE 10 aligned, strong JDK 17 support)
- **Persistence:** MyBatis Spring Boot Starter **3.0.x**
- **Database:** MySQL **8.0** with MySQL Connector/J **8.3.x** (or managed by Spring Boot BOM)
- **Connection Pool:** HikariCP (default in Spring Boot)
- **Validation:** Bean Validation (Jakarta Validation via `spring-boot-starter-validation`)
- **Testing:** JUnit 5 via `spring-boot-starter-test`

## Version Rationale

1. **Spring Boot 3.2.x + Java 17**
   - Spring Boot 3.x requires Java 17+, so your environment is a direct fit.
   - Uses Jakarta namespace (`jakarta.*`), which is the modern baseline for new JavaWeb projects.
   - 3.2.x is mature and widely adopted for production in 2024-2026 timeframes.

2. **MyBatis 3.0.x Starter with Boot 3.x**
   - MyBatis starter 3.x is built for Spring Boot 3 / Jakarta ecosystem.
   - Good choice for student management systems where SQL control and straightforward CRUD are important.

3. **MySQL 8.0 + Connector/J 8.x**
   - Fully compatible with modern MySQL server features and timezone/authentication defaults.
   - Stable and commonly paired with Spring Boot in enterprise and educational systems.

4. **Maven 3.9.6**
   - Current modern Maven line; compatible with Spring Boot 3.x plugin workflows.

## Key `pom.xml` Dependencies

```xml
<properties>
    <java.version>17</java.version>
    <spring-boot.version>3.2.5</spring-boot.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- Web MVC + embedded Tomcat -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Bean Validation (jakarta.validation) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- JDBC + HikariCP -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jdbc</artifactId>
    </dependency>

    <!-- MyBatis integration for Spring Boot 3 -->
    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
        <version>3.0.3</version>
    </dependency>

    <!-- MySQL driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

## Assumptions

- You are building a modern, new project (not migrating older `javax.*` code).
- You prefer MyBatis (SQL-centric) over JPA/Hibernate for clearer SQL control.
- Single MySQL instance deployment first; scalability features can be added later.
- Standard layered architecture: controller -> service -> mapper -> mysql.
