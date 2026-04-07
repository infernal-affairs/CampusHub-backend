# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: Production constraint is **JDK 8**.
- Maven: Local Maven is **3.6.x**.
- MySQL: Database constraint is **MySQL 5.7**.
- Constraints and assumptions: Compatibility-first, conservative stack, long-term maintenance over new features.

## 2. Recommended Stack Versions
- Java: **8**
- Spring Boot: **2.7.18** (latest 2.7.x, stable for JDK 8)
- Spring Framework (managed by Boot): **5.3.x** (managed by Spring Boot 2.7.18)
- MyBatis: **mybatis-spring-boot-starter 2.3.1**
- MySQL:
  - Recommended: **mysql-connector-j 8.0.33** (works with MySQL 5.7, actively maintained)
  - Conservative fallback: **mysql:mysql-connector-java 5.1.49** (legacy compatibility fallback only)
- Maven: **3.6.x** (keep current; no forced upgrade needed)

## 3. Compatibility Rationale
This combination is intentionally conservative: Spring Boot 2.7.x is the most mature Boot line that still supports JDK 8, and it pairs cleanly with Spring Framework 5.3.x. MyBatis starter 2.3.x is the correct compatibility line for Boot 2.7.x. For MySQL 5.7, Connector/J 8.0.33 is generally compatible and safer from a maintenance/security perspective than the old 5.1 driver.

Because your server is fixed at JDK 8, moving to Spring Boot 3.x is not viable (Boot 3 requires JDK 17+). Keeping Maven at 3.6.x is also reasonable for this stack; it is fully capable of building Boot 2.7 projects.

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
        <version>2.3.1</version>
    </dependency>

    <!-- Recommended driver for MySQL 5.7 + Boot 2.7 -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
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
1. Create a Spring Boot **2.7.18** Maven project targeting **Java 8**.
2. Add dependencies from the snippet (web, mybatis, mysql, test).
3. Configure `application.yml` datasource URL for MySQL 5.7 (include `useSSL=false` and server timezone as needed).
4. Enable MyBatis mapper scanning (`@MapperScan`) and verify one simple query path end-to-end.
5. Build with local Maven 3.6.x using `mvn clean test` then `mvn clean package`.

## 6. Pending Confirmations
- Confirm exact local JDK patch version (`java -version`) to align dev/prod bytecode behavior.
- Confirm exact Maven patch version (`mvn -v`) for reproducibility.
- Confirm MySQL server settings (`mysql --version`, auth plugin, charset, timezone) to avoid connection/auth surprises.
- If you hit driver-level issues with `mysql-connector-j 8.0.33`, switch to fallback `mysql:mysql-connector-java:5.1.49` temporarily and plan migration back.
