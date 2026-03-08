---
name: javaweb-api-tester
description: Automated functional testing skill for the CampusHub JavaWeb project. Use this skill whenever the user says "test", "测试", "验证接口", "功能测试", "测一下", "跑测试", or after completing any backend feature development. Also trigger when the user reports API errors, wants to verify a fix, or says "测试通过再继续". This skill automatically starts the Spring Boot server, runs PowerShell-based API tests against all implemented endpoints, validates responses against the project requirements document, auto-fixes discovered bugs, and tracks test progress across development phases.
---

## Goal

Fully automated, zero-human-intervention API testing for CampusHub. One command runs all tests, Cascade parses results, auto-fixes failures, re-runs until pass, then continues development. No manual testing steps needed.

## Trigger Signals

- User completes a feature and wants to verify it works
- User says "测试", "test", "验证", "跑一下", "测试通过再继续开发"
- After any code change that affects API behavior
- User reports an API error or unexpected response
- Transitioning between development phases

## Automated Test Runner (v2.0 — Fully Self-Contained)

The test script handles **everything** automatically — no manual steps needed:

| Step | What it does | Automatic? |
|------|-------------|------------|
| 1. Compile | `mvnw compile -q` | Yes (skip with `-SkipCompile`) |
| 2. Server | Detect running server, auto-start if needed, wait up to 90s | Yes |
| 3. Seed Data | Check test accounts via login, auto-insert via `seed-data.sql` if missing | Yes (skip with `-SkipSeed`) |
| 4. Tokens | Login as admin + student, acquire JWT tokens | Yes |
| 5. Tests | Run all test suites for the specified phase | Yes |
| 6. Report | Output human-readable report + `::TEST_REPORT_JSON::` for Cascade | Yes |

### One-Command Execution
```powershell
powershell -ExecutionPolicy Bypass -File "E:\JavaHnist\CampusHub-backend\.windsurf\skills\javaweb-api-tester\scripts\run-tests.ps1" -Phase 1
```

### Parameters
| Parameter | Default | Description |
|-----------|---------|-------------|
| `-Phase` | 1 | Which development phase to test |
| `-Suite` | All | Filter: `Auth`, `Profile`, `Admin`, or `All` |
| `-SkipCompile` | false | Skip Maven compile step |
| `-SkipSeed` | false | Skip seed data check |
| `-ProjectDir` | `E:\JavaHnist\CampusHub-backend` | Project root |
| `-MysqlUser` | root | MySQL username |
| `-MysqlPwd` | 191713 | MySQL password |
| `-MysqlDb` | campushub | MySQL database |

### Exit Codes
- `0` = all tests passed → safe to continue development
- `1` = has failures → Cascade enters auto-fix loop
- `2` = environment error (compile failed / server unreachable / seed failed)

### Output Format
The script outputs `::TEST_REPORT_JSON::{"phase":1,"pass":27,"fail":0,"skip":0,"rate":100,...}` for Cascade to parse.

### Files
- **Test script**: `.windsurf/skills/javaweb-api-tester/scripts/run-tests.ps1`
- **Seed SQL**: `.windsurf/skills/javaweb-api-tester/scripts/seed-data.sql`

## Full Auto Workflow

When triggered, Cascade executes this loop **without asking the user**:

```
1. Run ONE command: powershell ... run-tests.ps1 -Phase N
   (script auto-compiles, auto-starts server, auto-seeds data, runs tests)
2. Parse ::TEST_REPORT_JSON:: from output
3. IF exit code = 0 → report success, continue to next phase
4. IF exit code = 1 → for each failure:
   a. Diagnose root cause from failure detail
   b. Locate code (Controller/Service/Mapper)
   c. Apply minimal fix
   d. Re-run: run-tests.ps1 -Phase N -Suite <failed> -SkipSeed
   e. Repeat up to 3 rounds
5. IF exit code = 2 → diagnose environment issue, fix, retry
6. IF still failing after 3 rounds → report to user
```

## Test Phases (aligned with development plan)

### Phase 1: User Foundation (✅ completed)

**Test Suite: Authentication**
| # | Test Case | Method | Endpoint | Expected |
|---|-----------|--------|----------|----------|
| 1.1 | Register with valid data | POST | /api/auth/send-code → /api/auth/register | code=200 |
| 1.2 | Register duplicate username | POST | /api/auth/register | code≠200, message contains error |
| 1.3 | Register duplicate email | POST | /api/auth/register | code≠200 |
| 1.4 | Register weak password (<8 chars) | POST | /api/auth/register | code≠200 |
| 1.5 | Login with username | POST | /api/auth/login | code=200, data has accessToken+refreshToken |
| 1.6 | Login with email | POST | /api/auth/login | code=200 |
| 1.7 | Login with student_no | POST | /api/auth/login | code=200 |
| 1.8 | Login wrong password | POST | /api/auth/login | code≠200, message="账号或密码错误" |
| 1.9 | Login nonexistent user | POST | /api/auth/login | code≠200, message="账号或密码错误" |
| 1.10 | Login locked account (5 failures) | POST | /api/auth/login | code≠200 after 5th attempt |
| 1.11 | Refresh Token rejected for API auth | GET | /api/user/profile with refreshToken | HTTP 401 |
| 1.12 | Forgot password flow | POST | /api/auth/forgot-password | code=200 |

**Test Suite: User Profile**
| # | Test Case | Method | Endpoint | Expected |
|---|-----------|--------|----------|----------|
| 2.1 | Get own profile | GET | /api/user/profile | code=200, has userId/username/roles/studentNo |
| 2.2 | Update nickname | PUT | /api/user/profile | code=200 |
| 2.3 | Change password (valid) | PUT | /api/user/password | code=200 |
| 2.4 | Change password (wrong old) | PUT | /api/user/password | code≠200 |
| 2.5 | Change password (same as old) | PUT | /api/user/password | code≠200 |
| 2.6 | Access profile without token | GET | /api/user/profile | HTTP 401 |

**Test Suite: Admin User Management**
| # | Test Case | Method | Endpoint | Expected |
|---|-----------|--------|----------|----------|
| 3.1 | List users (admin) | GET | /api/admin/users | code=200, paginated |
| 3.2 | List users (non-admin) | GET | /api/admin/users | code=403 |
| 3.3 | Search by keyword | GET | /api/admin/users?keyword=xxx | filtered results |
| 3.4 | Filter by status | GET | /api/admin/users?status=1 | filtered results |
| 3.5 | Disable user | PUT | /api/admin/users/{id}/status?status=3 | code=200 |
| 3.6 | Enable user | PUT | /api/admin/users/{id}/status?status=1 | code=200 |
| 3.7 | Admin disable self | PUT | /api/admin/users/{self}/status?status=3 | code≠200 |
| 3.8 | Assign ORGANIZER role | POST | /api/admin/users/{id}/roles | code=200, needs staffNo |
| 3.9 | Assign ORGANIZER without staffNo | POST | /api/admin/users/{id}/roles | code≠200 |
| 3.10 | Revoke role | DELETE | /api/admin/users/{id}/roles/ORGANIZER | code=200 |
| 3.11 | Admin revoke own ADMIN | DELETE | /api/admin/users/{self}/roles/ADMIN | code≠200 |
| 3.12 | Unlock locked user | PUT | /api/admin/users/{id}/status?status=1 | code=200, resets fail count |
| 3.13 | User detail (locked) | GET | /api/admin/users/{id} | has lockTime + unlockTime + loginFailCount |

### Phase 2: Activity Foundation (pending development)

Test cases will be generated when Phase 2 features are implemented. Key areas:
- Activity CRUD (create/read/update/delete)
- Activity state machine transitions (DRAFT→PENDING_AUDIT→APPROVED→...→ARCHIVED)
- Admin audit (approve/reject/force-withdraw)
- Category management CRUD
- Public activity list with filtering

### Phase 3-5: Generated on demand

Test cases auto-generated based on the API spec in `docs/项目需求文档.md` §7.

## Test Data Management

All test data is managed automatically by the script:
- **Seed SQL**: `.windsurf/skills/javaweb-api-tester/scripts/seed-data.sql`
- **Admin**: username=`admin`, password=`Admin123` (auto-seeded)
- **Student**: username=`test_student_auto`, password=`TestPass123` (auto-seeded)
- **Organizer**: Created dynamically during Phase 2+ tests via admin role assignment API

The script checks accounts on every run and auto-seeds if missing. No manual DB setup needed.

## Auto-Fix Workflow

When a test fails:

1. **Diagnose**: Analyze the error response, HTTP status, and exception details
2. **Locate**: Use `code_search` or `grep_search` to find the relevant code
3. **Root cause**: Identify whether the issue is in Controller, Service, Mapper, or SQL
4. **Fix**: Apply minimal, targeted code changes
5. **Rebuild**: If needed, recompile with `.\mvnw.cmd compile -q`
6. **Retest**: Re-run only the failed test case
7. **Verify**: Confirm the fix doesn't break other test cases (run full suite)

### Common Fix Patterns
- **HTTP 500** → Check GlobalExceptionHandler, look at server console logs
- **HTTP 401** → Verify token generation, check interceptor logic
- **HTTP 403** → Verify role assignment, check CurrentUserHolder
- **Wrong data** → Check Mapper SQL, verify field mappings
- **Missing field** → Check DTO, verify entity-to-response mapping

## Reporting

The script auto-generates both human-readable and machine-readable output. Cascade should parse the `::TEST_REPORT_JSON::` line to make decisions.

## Decision Logic (Cascade follows automatically)

- **exit 0** → All pass. Report summary to user, proceed to next phase development.
- **exit 1** → Has failures. Auto-fix loop: diagnose → fix code → re-run with `-SkipSeed`. Max 3 rounds.
- **exit 2** → Environment error. Diagnose (compile error? DB down? port conflict?), fix, retry.
- **3 rounds still failing** → Stop and report full diagnostics to user.

## Integration

- Complements `javaweb-tech-stack-planner`: planner handles init/deps, tester handles verification.
- Both use `docs/项目需求文档.md` as single source of truth.
- Development cycle: **Plan (planner) → Build → Test (tester) → Fix → Next Phase**.
