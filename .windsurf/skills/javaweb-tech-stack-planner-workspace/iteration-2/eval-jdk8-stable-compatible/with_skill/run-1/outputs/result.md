# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: Production runtime is fixed at **JDK 8**.
- Maven: Local build tool is **Maven 3.6.x**.
- MySQL: Target database is **MySQL 5.7**.
- Constraints and assumptions: Conservative, compatibility-first stack with minimal upgrade risk.

## 2. Recommended Stack Versions
- Java: **8**
- Spring Boot: **2.7.18**
- Spring Framework (managed by Boot): **5.3.x**
- MyBatis: **mybatis-spring-boot-starter 2.3.1**
- MySQL:
  - Recommended: **com.mysql:mysql-connector-j:8.0.33**
  - Conservative fallback: **mysql:mysql-connector-java:5.1.49**
- Maven: **3.6.x**

## 3. Compatibility Rationale
For JDK 8, Spring Boot 2.7.x is the safest long-term baseline and remains widely used in conservative production systems. Boot 2.7 aligns with Spring Framework 5.3.x and pairs correctly with MyBatis starter 2.3.x.

MySQL 5.7 is generally compatible with Connector/J 8.0.33 and offers better maintenance posture than the legacy 5.1 driver. Keep the 5.1.49 option only as a temporary fallback if you hit environment-specific compatibility issues.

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

    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Note: Spring Framework version is managed by the Spring Boot 2.7.18 BOM.

## 5. Setup Steps
1. Initialize a Maven project with Spring Boot **2.7.18** and set compiler source/target to **1.8**.
2. Add the dependency block above, then run `mvn -v` and `mvn -q -DskipTests dependency:tree` to verify resolution.
3. Configure datasource properties for MySQL 5.7 in `application.yml` (URL, username, password, timezone/SSL params as needed).
4. Enable MyBatis mapper scanning with `@MapperScan` and validate one read query end-to-end.
5. Run `mvn clean test` and `mvn clean package`; deploy the built jar on the JDK 8 server for parity verification.

## 6. Pending Confirmations
- Confirm exact production JDK patch (`java -version`) to avoid subtle TLS/cipher/runtime differences.
- Confirm exact MySQL 5.7 patch level and auth plugin (`mysql --version`) for driver/auth compatibility checks.
- Confirm whether corporate policy allows Connector/J 8.0.x; if not, pin fallback 5.1.49 temporarily and document risk acceptance.
