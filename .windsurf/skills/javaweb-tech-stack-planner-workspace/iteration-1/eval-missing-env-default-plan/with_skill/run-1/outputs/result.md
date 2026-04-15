# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: Unknown (not provided yet)
- Maven: Unknown (not provided yet)
- MySQL: Unknown (not provided yet)
- Constraints and assumptions: You must use Spring, Spring Boot, MyBatis, Maven, and MySQL. Since local details are missing, default to a stability-first stack that is broadly compatible.

## 2. Recommended Stack Versions
- Java: 17 (default recommendation)
- Spring Boot: 3.2.x
- Spring Framework (managed by Boot): 6.1.x (via Spring Boot 3.2.x BOM)
- MyBatis: mybatis-spring-boot-starter 3.0.x
- MySQL: Server 8.0.x + `mysql-connector-j` 8.0.x
- Maven: 3.9.x preferred (3.8.6+ acceptable)

Fallback option (if you must stay on older JDK/runtime):
- Java 11 + Spring Boot 2.7.x + MyBatis starter 2.3.x + MySQL connector 8.0.x

## 3. Compatibility Rationale
This default is aligned with current mainstream JavaWeb practice: Spring Boot 3.2.x targets modern LTS Java (17/21) and manages a coherent Spring 6 dependency set. MyBatis starter 3.0.x is the matching line for Boot 3.x, which avoids Jakarta/namespace mismatch issues seen in mixed major versions. MySQL connector 8.0.x is the safe default for MySQL 8 and generally works well for most fresh setups. Maven 3.9.x improves dependency resolution and plugin compatibility for newer Boot builds.

If your actual environment is older (for example JDK 8/11, legacy MySQL 5.7, older Maven), downgrade to the fallback matrix to keep the stack internally consistent.

## 4. Maven Dependencies Snippet
```xml
<dependencies>
    <!-- Spring Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- MyBatis -->
    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
        <version>3.0.3</version>
    </dependency>

    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
        <scope>runtime</scope>
    </dependency>

    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## 5. Setup Steps
1. Create a Maven Spring Boot project (Boot 3.2.x, Java 17) and keep dependency management from `spring-boot-starter-parent`.
2. Add dependencies for `spring-boot-starter-web`, `mybatis-spring-boot-starter`, and `mysql-connector-j`.
3. Create database and user in MySQL 8, then set `spring.datasource.*` and MyBatis mapper locations in `application.yml`.
4. Add one simple domain + mapper + service + controller flow to validate end-to-end DB access.
5. Run `mvn clean test` and `mvn spring-boot:run`, then verify one API endpoint against the database.

## 6. Pending Confirmations
Please confirm these environment facts before finalizing versions:
- JDK version: run `java -version`
- Maven version: run `mvn -v`
- MySQL version: run `mysql --version`
- Hard constraints: for example, “must use JDK 8”, “must support MySQL 5.7”, or company-mandated Spring Boot line

What may change after confirmation:
- If JDK is 8/11, switch to Spring Boot 2.7.x and MyBatis starter 2.3.x.
- If MySQL 5.7 is mandatory, keep connector conservative and test timezone/auth settings early.
- If Maven is too old, either upgrade Maven or pin plugin versions for compatibility.
