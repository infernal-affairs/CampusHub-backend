# Conservative Java Backend Stack (JDK 8 / MySQL 5.7 / Maven 3.6.x)

## Recommended stack
- **Java**: JDK 8 (target/source 1.8)
- **Build**: Maven 3.6.x
- **Framework**: Spring Boot **2.1.x.RELEASE** (final recommended: 2.1.18.RELEASE)
- **ORM / SQL mapper**: MyBatis Spring Boot Starter **2.1.x**
- **Database**: MySQL 5.7
- **JDBC driver**: mysql-connector-java **5.1.49** (most conservative with 5.7), or 8.0.x only if already standardized and fully tested

## Why this is compatibility-first
- Spring Boot 2.1.x is mature, Java 8 compatible, and less risky than newer lines for legacy production constraints.
- MyBatis 2.1.x starter aligns well with Boot 2.1 generation and avoids forcing newer JDK/runtime assumptions.
- mysql-connector-java 5.1.49 is widely used in MySQL 5.7 + JDK 8 estates and minimizes protocol/behavior surprises.
- Maven 3.6.x is fully adequate for this stack without requiring toolchain upgrades.

## Practical baseline settings
- Compiler: source/target set to 1.8 in Maven properties.
- MySQL URL flags (legacy-safe baseline):
  useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC
- HikariCP: keep defaults first; tune only after load testing.
- Transactions: use Spring-managed transactions (@Transactional) with clear service boundaries.

## Version guardrails
- Do not move to Spring Boot 3.x (requires Java 17+).
- Avoid aggressive dependency upgrades unless required by a bugfix/security advisory and validated in staging.
- Keep plugin versions pinned in Maven for reproducible builds.
