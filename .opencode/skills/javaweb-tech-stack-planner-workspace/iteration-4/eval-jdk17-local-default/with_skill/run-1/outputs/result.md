# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 17 (local default)
- Maven: 3.9.6 (local)
- MySQL: 8.0

## 2. Recommended Stack Versions
- Java: 17
- Spring Boot: 3.2.x
- Spring Framework: managed by Boot BOM
- MyBatis: mybatis-spring-boot-starter 3.0.x (3.0.3)
- MySQL: mysql-connector-j 8.0.x
- Maven: keep local Maven 3.9.6 for dependency management

## 3. Compatibility Rationale
JDK 17 aligns with Boot 3.x; Boot 3.2.x aligns with Spring 6. MyBatis starter 3.0.x is the matching major line for Boot 3.x.

When adding extra dependencies, prefer mainstream maintained stable choices instead of outdated libraries.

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

## 5. Setup Steps
1. Init Boot 3.2.x + Java 17 Maven project.
2. Add dependencies with local Maven.
3. Configure datasource and MyBatis mapper scan.
4. Run `mvn clean test` then `mvn spring-boot:run`.

## 6. Pending Confirmations
- Need Redis/JWT/Flyway in phase 1 or not.

## 7. Conflict Options (when needed)
- Option A: keep local defaults.
- Option B: upgrade environment for newer major stack.
- I will apply option B only after your confirmation.
