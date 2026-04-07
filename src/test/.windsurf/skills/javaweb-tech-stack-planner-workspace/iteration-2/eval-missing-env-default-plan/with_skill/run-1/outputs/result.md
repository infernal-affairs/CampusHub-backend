# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: Unknown (not provided yet)
- Maven: Unknown (not provided yet)
- MySQL: Unknown (not provided yet)
- Constraints and assumptions: You require Spring, Spring Boot, MyBatis, Maven, and MySQL. Since local environment details are missing, this is a stability-first default plan.

## 2. Recommended Stack Versions
- Java: 17 (default recommendation)
- Spring Boot: 3.2.x
- Spring Framework (managed by Boot): 6.1.x (via Spring Boot BOM)
- MyBatis: mybatis-spring-boot-starter 3.0.x
- MySQL: MySQL 8.0.x + mysql-connector-j 8.0.x
- Maven: 3.9.x preferred (3.8.6+ acceptable)

Fallback option (if local constraints require older runtime):
- Java 11 + Spring Boot 2.7.x + MyBatis starter 2.3.x + mysql-connector-j 8.0.x

## 3. Compatibility Rationale
This default plan prioritizes broad compatibility and lower integration risk when environment details are unknown. Spring Boot 3.2.x pairs naturally with Java 17+ and manages Spring Framework 6 dependencies consistently. MyBatis starter 3.0.x is aligned with Boot 3.x, avoiding major-version mismatch issues. MySQL connector 8.0.x is the safe baseline for new MySQL-backed projects, and Maven 3.9.x provides reliable build/plugin behavior for current Boot projects.

If your actual machine is on older JDK/Maven/MySQL constraints, switching to the fallback matrix keeps all major components version-aligned.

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
        <version>8.0.33</version>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```
Note: Spring artifacts are typically version-managed by the Spring Boot BOM (`spring-boot-starter-parent`).

## 5. Setup Steps
1. Initialize a Maven Spring Boot project using Java 17 and Spring Boot 3.2.x.
2. Add web, mybatis, mysql, and test dependencies to `pom.xml`.
3. Create MySQL schema/user, then configure `spring.datasource.*` and MyBatis mapper locations in `application.yml`.
4. Implement one minimal flow (entity/mapper/service/controller) and run integration checks.
5. Run `mvn clean test` then `mvn spring-boot:run`, and verify one endpoint reaches MySQL.

## 6. Pending Confirmations
Please confirm these local environment facts before locking final versions:
- JDK: `java -version`
- Maven: `mvn -v`
- MySQL: `mysql --version`
- Hard constraints: for example, must stay on JDK 8/11, must support MySQL 5.7, or org-mandated Boot line

What may change after confirmation:
- If JDK is 8/11, switch to Spring Boot 2.7.x and MyBatis starter 2.3.x.
- If MySQL 5.7 is mandatory, keep connector conservative and validate auth/timezone behavior early.
- If Maven is older than 3.8.6, either upgrade Maven or pin plugin versions for compatibility.
