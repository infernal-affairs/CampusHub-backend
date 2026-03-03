# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK: unknown
- Maven: unknown
- MySQL: unknown
- Constraints: must include spring/springboot/mybatis/maven/mysql

## 2. Recommended Stack Versions
- Java: 17 (default runnable baseline)
- Spring Boot: 3.2.x
- Spring Framework: managed by Boot
- MyBatis: starter 3.0.x
- MySQL: 8.0.x
- Maven: local Maven 3.9.x preferred

Fallback: if local JDK is 8/11, switch to Boot 2.7.x + MyBatis starter 2.3.x.

## 3. Compatibility Rationale
Without environment facts, provide a runnable default first. The version chain should be adjusted by confirmed local JDK/Maven. Key mapping is JDK -> Boot major -> MyBatis starter major.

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
1. Initialize Maven Spring Boot project with Java 17 baseline.
2. Add dependencies above and configure datasource.
3. Create simple health endpoint and one CRUD module.
4. Add MyBatis mapper and integration test.

## 6. Pending Confirmations
- Run `java -version`
- Run `mvn -v`
- Run `mysql --version`
- Confirm whether MySQL is 5.7 or 8.0
