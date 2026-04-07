# Conservative Java Backend Stack (Compatibility-First)

Given JDK 8 in production, MySQL 5.7, and Maven 3.6.x locally, use a conservative stack that prioritizes long-proven compatibility over newer features.

- Java: JDK 8 (target/source 1.8)
- Spring Boot: 2.1.18.RELEASE
- MyBatis: 3.5.6
- MySQL JDBC Driver: mysql-connector-java 5.1.49
- Maven: 3.6.x

Why this baseline:
- Spring Boot 2.1.x is widely used with Java 8 and avoids newer-JDK requirements.
- MyBatis 3.5.6 is stable and mature for Java 8-era production systems.
- mysql-connector-java 5.1.49 is a conservative choice for MySQL 5.7 compatibility.
- Maven 3.6.x is fully adequate for this dependency set.

Compatibility notes:
- Keep compiler target at Java 8 (maven-compiler-plugin source/target 1.8).
- Avoid upgrading to Boot 2.4+ or Connector/J 8.x unless you plan regression testing and migration work.
