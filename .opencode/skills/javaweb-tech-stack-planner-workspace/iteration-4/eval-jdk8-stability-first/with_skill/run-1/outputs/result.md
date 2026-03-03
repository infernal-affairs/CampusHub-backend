# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: 8 (hard constraint)
- Maven: 3.6.x (local default)
- MySQL: 5.7

## 2. Recommended Stack Versions
- Java: 8
- Spring Boot: 2.7.x
- MyBatis: 2.3.x starter
- MySQL: 5.7 + mysql-connector-j
- Maven: keep local Maven 3.6.x

## 3. Compatibility Rationale
Boot 3.x requires Java 17+, so it cannot be the primary recommendation under JDK8 constraints.

## 4. Maven Dependencies Snippet
```xml
<dependencies>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
  <dependency><groupId>org.mybatis.spring.boot</groupId><artifactId>mybatis-spring-boot-starter</artifactId><version>2.3.2</version></dependency>
  <dependency><groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId><scope>runtime</scope></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
</dependencies>
```

## 5. Setup Steps
1. Init Java8 + Boot2.7 Maven project.
2. Keep local Maven 3.6.x and run build.
3. Configure MySQL 5.7 datasource and test CRUD.

## 6. Pending Confirmations
- Confirm DB timezone and collation.

## 7. Conflict Options (when needed)
- Option A: keep current local defaults (recommended).
- Option B: upgrade to JDK17 and move to Boot3.
- Please confirm before applying Option B.
