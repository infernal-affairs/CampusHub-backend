# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 8 (hard constraint)
- Maven: 3.6.x (local)
- MySQL: 5.7
- Constraint: stability-first and compatibility-first

## 2. Recommended Stack Versions
- Java: 8
- Spring Boot: 2.7.x (recommend 2.7.18)
- Spring Framework: 5.3.x (managed by Boot)
- MyBatis: mybatis-spring-boot-starter 2.3.x (recommend 2.3.2)
- MySQL: 5.7 (runtime), mysql-connector-j 8.0.x with compatibility validation
- Maven: keep local Maven 3.6.x; optional upgrade to 3.8+ later

## 3. Compatibility Rationale
Boot 3.x requires Java 17+, so with JDK 8 it cannot be the primary choice. Boot 2.7.x is the stable conservative line for Java 8. MyBatis starter 2.3.x aligns with Boot 2.7.x. For MySQL 5.7, keep timezone/auth settings explicit and run integration tests to avoid connector edge cases.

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
        <version>2.3.2</version>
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

## 5. Setup Steps
1. Initialize Maven project with Java 8 and Boot 2.7.x.
2. Add dependencies above and keep local Maven as build/dependency manager.
3. Configure MySQL 5.7 datasource and SQL modes.
4. Add MyBatis mappers and run integration tests.

## 6. Pending Confirmations
- Confirm database collation/charset and timezone.
- Confirm whether migration to JDK 17 is planned.
