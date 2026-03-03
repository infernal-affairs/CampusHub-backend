# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: unknown
- Maven: unknown
- MySQL: unknown

## 2. Recommended Stack Versions
- Java: 17 (default baseline)
- Spring Boot: 3.2.x
- MyBatis: 3.0.x starter
- MySQL: 8.0.x
- Maven: local Maven preferred

## 3. Compatibility Rationale
Provide a runnable default first, then adjust by local JDK/Maven facts.

## 4. Maven Dependencies Snippet
```xml
<dependencies>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
  <dependency><groupId>org.mybatis.spring.boot</groupId><artifactId>mybatis-spring-boot-starter</artifactId><version>3.0.3</version></dependency>
  <dependency><groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId><scope>runtime</scope></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
</dependencies>
```

## 5. Setup Steps
1. Check local JDK/Maven/MySQL.
2. Initialize Maven Boot project.
3. Configure datasource and mapper.
4. Run tests and one CRUD endpoint.

## 6. Pending Confirmations
- `java -version`
- `mvn -v`
- `mysql --version`

## 7. Conflict Options (when needed)
- Option A keep local defaults.
- Option B adjust environment for newer stack.
- Confirm before applying option B.
