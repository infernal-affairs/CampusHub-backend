---
name: javaweb-tech-stack-planner
description: Plan a practical JavaWeb tech stack for new projects based on local default environment. Use this skill whenever users ask for JavaWeb stack selection, Spring/Spring Boot/MyBatis/MySQL version matching, backend initialization planning, compatibility decisions tied to local JDK and local Maven, avoiding outdated dependencies, or keeping version changes confirmation-first. Proactively trigger even if users do not explicitly say "tech stack", as long as they are starting a Java web backend.
---

## Goal
Turn vague JavaWeb setup requests into an actionable, compatible stack plan that can run locally.
Prioritize local defaults first: local JDK, local Maven, and local MySQL constraints.
When recommending additional dependencies, prefer currently mainstream stable options instead of outdated choices.

## Trigger Signals
Use this skill when the user asks about:
- JavaWeb project stack design
- Spring Boot, Spring, MyBatis, MySQL version combinations
- JDK compatibility for backend frameworks
- Maven-based Java backend initialization
- Choosing versions based on machine default environment

## Inputs To Collect
1. Project type and constraints
2. Local JDK version (`java -version`)
3. Local Maven version (`mvn -v`)
4. MySQL version (`mysql --version` if available)
5. Any hard constraints (for example: must use JDK 8)
6. Whether user must keep local Maven only (default yes)

If any input is missing, continue with a safe default and mark it as pending confirmation.

## Environment-First Policy
- Use local default JDK to choose Spring Boot major version.
- Use local Maven as default dependency manager. Do not switch to Gradle unless user asks.
- Keep MySQL and connector recommendations deployable on local environment assumptions.
- If a compatibility conflict appears, do not silently change user environment assumptions. Provide options and ask for confirmation before applying version changes.

## Priority Order
When balancing choices, use this order:
1) correctness and compatibility
2) stability and maintainability
3) mainstream freshness for additional dependencies

## Decision Rules
### JDK -> Spring Boot baseline
- JDK 8: Spring Boot 2.7.x
- JDK 11: Spring Boot 2.7.x (stability-first default)
- JDK 17 or 21: Spring Boot 3.2.x

### Boot -> MyBatis starter
- Boot 2.7.x: mybatis-spring-boot-starter 2.3.x
- Boot 3.2.x: mybatis-spring-boot-starter 3.0.x

### MySQL driver
- Default: mysql-connector-j 8.0.x
- If MySQL 5.7 is mandatory, call out compatibility risk and provide a conservative option.

### Maven
- Prefer local installed Maven for dependency management.
- If Maven is old, keep a compatible setup and recommend upgrade as optional.

### Dependency freshness policy
- Under compatibility and stability constraints, prefer mainstream currently maintained versions for added dependencies.
- Avoid recommending old or near-EOL libraries when a more mainstream stable option exists.

### Compatibility conflict handling
- If local defaults conflict with preferred stack, present at least two options:
  1) Keep local defaults and choose matching conservative versions.
  2) Upgrade environment (JDK/Maven/MySQL) to use newer stack.
- Explain trade-offs and ask user whether to apply option 2. Do not assume permission.

### Spring Framework note
- Spring Framework version is managed by Spring Boot BOM; avoid manual Spring core pinning unless user has a strict reason.

## Output Format
Use this exact section structure:

# JavaWeb Tech Stack Recommendation
## 1. Environment Detection
- JDK
- Maven
- MySQL
- Constraints and assumptions

## 2. Recommended Stack Versions
- Java
- Spring Boot
- Spring Framework (managed by Boot)
- MyBatis
- MySQL
- Maven

## 3. Compatibility Rationale
Explain why the selected versions fit together.

## 4. Maven Dependencies Snippet
Provide a paste-ready `pom.xml` dependency block for web, mybatis, mysql, and test.

## 4.1 Maven Build Baseline
Provide a minimal `build` section with `spring-boot-maven-plugin` and mention Maven major-version requirement when needed.

## 5. Setup Steps
Provide 3-6 concrete startup steps.

## 6. Pending Confirmations
List missing environment facts and commands the user should run.

## 7. Conflict Options (when needed)
When compatibility conflict exists, include:
- Option A: keep local defaults (no environment change)
- Option B: change environment for newer stack
- Recommendation and explicit confirmation question

## Style Guidance
- Give a direct recommendation first, then rationale.
- Prefer recommendation plus one fallback option.
- Keep output execution-oriented and specific.
- Use wording anchored to local machine facts (for example: "given your local JDK 17 and Maven 3.9.x").
- For dependency additions, make freshness reasoning explicit: mainstream + stable + compatible.
- If an environment change is proposed, phrase it as a suggestion pending user confirmation.

## Output Guardrails (Iteration 2)
To improve consistency and avoid partial answers, enforce these guardrails:
- Always include a concrete `pom.xml` snippet in a fenced `xml` block.
- The snippet must include at least these dependencies: `spring-boot-starter-web`, `mybatis-spring-boot-starter`, `mysql-connector-j`, `spring-boot-starter-test`.
- If exact patch versions are uncertain, still provide a usable snippet with a short note on version source (Boot BOM or explicit version).
- Keep the recommendation-first style, but do not omit implementation artifacts.
- Explicitly confirm that dependency management is done by the user's local Maven installation.
- If recommending any environment upgrade, include a confirmation line like: "Shall I apply this upgrade path, or keep your current local defaults?"

## Quick Self-Check Before Final Answer
1. Did I map JDK to the correct Boot line?
2. Did I explain compatibility across JDK, Boot, and MyBatis?
3. Did I include a runnable `pom.xml` dependency block?
4. Did I include at least 3 concrete setup steps?
5. Did I list pending confirmations when environment info is incomplete?
6. Did I anchor recommendations to local default JDK and local Maven?
7. If conflict exists, did I provide options and ask for user confirmation instead of auto-changing versions?
8. For extra dependencies, did I prioritize mainstream stable maintained choices?

