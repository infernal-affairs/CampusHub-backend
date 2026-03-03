# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 17 (local default)
- Maven: 3.9.6 (local)
- MySQL: 8.0
- Constraints and assumptions: prioritize local JDK/Maven defaults

## 2. Recommended Stack Versions
- Java: 17
- Spring Boot: 3.2.x (recommend 3.2.12)
- Spring Framework: 6.1.x (managed by Boot BOM)
- MyBatis: mybatis-spring-boot-starter 3.0.x (recommend 3.0.3)
- MySQL: 8.0.x
- Maven: keep local Maven 3.9.6 as dependency manager

## 3. Compatibility Rationale
JDK 17 maps directly to Boot 3.x. Boot 3.2.x manages Spring Framework 6.1.x. MyBatis starter 3.0.x is the compatible major for Boot 3.x, so auto-configuration and SQL session integration remain aligned. MySQL 8.0 + mysql-connector-j 8.0.x is the mainstream compatible pairing for this chain.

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

## 4.1 Maven Build Baseline
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

## 5. Setup Steps
1. Initialize Maven project with Java 17 and Boot 3.2.x.
2. Add dependencies above and keep local Maven for dependency resolution.
3. Configure datasource for local MySQL 8.0.
4. Add MyBatis mapper + service + controller.
5. Run `mvn clean test` and `mvn spring-boot:run`.

## 6. Pending Confirmations
- Confirm whether first milestone needs Spring Security/JWT.
- Confirm whether migration tool is Flyway or Liquibase.
