# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 17
- Maven: 3.9.6
- MySQL: 8.0
- Constraints and assumptions: no hard legacy constraints were provided.

## 2. Recommended Stack Versions
- Java: 17 (LTS)
- Spring Boot: 3.2.x (recommended: 3.2.5)
- Spring Framework (managed by Boot): 6.1.x
- MyBatis: mybatis-spring-boot-starter 3.0.x (recommended: 3.0.4)
- MySQL: mysql-connector-j 8.0.x (recommended: 8.0.33)
- Maven: 3.9.6

## 3. Compatibility Rationale
JDK 17 maps to Spring Boot 3.2.x in a modern, stable baseline. Boot 3.2.x aligns with MyBatis starter 3.0.x, and MySQL Connector/J 8.0.x is the default match for MySQL 8.0.

Fallback option: if legacy javax-based dependencies are mandatory, temporarily use Spring Boot 2.7.x with MyBatis starter 2.3.x while planning migration to Boot 3.x.

## 4. Maven Dependencies Snippet


## 5. Setup Steps
1. Create a Spring Boot 3.2.5 Maven project with Java 17.
2. Add dependencies and run mvn -U clean test.
3. Configure application.yml for MySQL 8.0 connection.
4. Implement a Student CRUD module (entity/mapper/service/controller).
5. Start with mvn spring-boot:run and verify endpoints.

## 6. Pending Confirmations
- No mandatory facts are missing from provided inputs.
- Optional: run mysql --version to confirm exact patch version.
