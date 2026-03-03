# JavaWeb 学生管理系统技术栈建议（基于本机默认环境）

你本机环境是 **JDK 17 + Maven 3.9.6 + MySQL 8.0**，建议采用以下稳定组合：

- **Spring Boot：3.2.5**（主推荐，长期维护、与 JDK 17 兼容良好）
- **Spring Framework：6.1.x**（由 Spring Boot 3.2.5 管理，不建议手动指定）
- **MyBatis：3.0.3（mybatis-spring-boot-starter）**（兼容 Boot 3.x / Spring 6）
- **MySQL：8.0.x**（你本机已是 8.0，驱动建议 `mysql-connector-j` 8.0.33）
- **Maven：3.9.6**（可直接使用，满足 Boot 3.x 构建要求）

兼容链路说明：
- JDK 17 是 Spring Boot 3.x 的最低基线，与你本机一致。
- Spring Boot 3.2.5 默认对齐 Spring Framework 6.1.x。
- MyBatis Spring Boot Starter 3.0.x 面向 Boot 3.x（Jakarta 生态），与上述版本链路匹配。

## 可直接粘贴的 `pom.xml` 片段

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
    <relativePath/>
</parent>

<properties>
    <java.version>17</java.version>
    <maven.compiler.release>17</maven.compiler.release>
</properties>

<dependencies>
    <!-- Web -->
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

    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
        <scope>runtime</scope>
    </dependency>

    <!-- Validation（常用） -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

> 说明：`spring` 版本通常跟随 `spring-boot-starter-parent` 管理，不建议在依赖中单独硬编码 Spring Framework 版本。
