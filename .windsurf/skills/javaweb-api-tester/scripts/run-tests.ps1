# CampusHub Fully Automated API Test Runner v2.0
# One command does everything: compile -> start server -> seed data -> test -> report
# Usage: powershell -ExecutionPolicy Bypass -File run-tests.ps1 [-Phase 1] [-Suite Auth]
# Exit codes: 0 = all pass, 1 = has failures, 2 = environment error

param(
    [int]$Phase = 1,
    [string]$Suite = "All",
    [string]$BaseUrl = "http://localhost:8080",
    [string]$ProjectDir = "E:\JavaHnist\CampusHub-backend",
    [string]$MysqlUser = "root",
    [string]$MysqlPwd = "191713",
    [string]$MysqlDb = "campushub",
    [int]$ServerWaitSeconds = 90,
    [switch]$SkipCompile,
    [switch]$SkipSeed
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$script:ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# ==================== Globals ====================
$script:PassCount = 0
$script:FailCount = 0
$script:SkipCount = 0
$script:Results = @()
$script:Tokens = @{}
$script:ServerStartedByUs = $false

# ==================== Helpers ====================
function Write-Step($msg) { Write-Host "`n>> $msg" -ForegroundColor Cyan }
function Write-Ok($msg)   { Write-Host "   [OK] $msg" -ForegroundColor Green }
function Write-Warn($msg) { Write-Host "   [WARN] $msg" -ForegroundColor Yellow }
function Write-Err($msg)  { Write-Host "   [ERR] $msg" -ForegroundColor Red }

function Write-TestResult($name, $status, $detail) {
    $icon = switch ($status) { "PASS" { "OK" } "FAIL" { "FAIL" } "SKIP" { "SKIP" } }
    $color = switch ($status) { "PASS" { "Green" } "FAIL" { "Red" } "SKIP" { "Yellow" } }
    Write-Host "  [$icon] $name" -ForegroundColor $color
    if ($detail -and $status -eq "FAIL") { Write-Host "        -> $detail" -ForegroundColor DarkRed }
    $script:Results += @{ Name = $name; Status = $status; Detail = $detail }
    switch ($status) {
        "PASS" { $script:PassCount++ }
        "FAIL" { $script:FailCount++ }
        "SKIP" { $script:SkipCount++ }
    }
}

function Invoke-Api {
    param(
        [string]$Method, [string]$Path, [object]$Body = $null,
        [string]$Token = $null, [string]$ContentType = "application/json; charset=utf-8",
        [hashtable]$QueryParams = @{}
    )
    $uri = "$BaseUrl$Path"
    if ($QueryParams.Count -gt 0) {
        $qs = ($QueryParams.GetEnumerator() | ForEach-Object { "$($_.Key)=$($_.Value)" }) -join "&"
        $uri = "$uri`?$qs"
    }
    $headers = @{}
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }
    $params = @{ Uri = $uri; Method = $Method; ContentType = $ContentType; Headers = $headers; ErrorAction = "Stop" }
    if ($Body) {
        $jsonBody = if ($Body -is [string]) { $Body } else { $Body | ConvertTo-Json -Depth 10 }
        $params["Body"] = [System.Text.Encoding]::UTF8.GetBytes($jsonBody)
    }
    try {
        $resp = Invoke-WebRequest @params -UseBasicParsing
        $json = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray()) | ConvertFrom-Json
        return @{ HttpStatus = $resp.StatusCode; Code = $json.code; Message = $json.message; Data = $json.data; Raw = $json; Success = $true }
    } catch {
        $statusCode = 0; $body = $null
        if ($_.Exception.Response) {
            $statusCode = [int]$_.Exception.Response.StatusCode
            try {
                $sr = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream(), [System.Text.Encoding]::UTF8)
                $body = $sr.ReadToEnd() | ConvertFrom-Json; $sr.Close()
            } catch {}
        }
        return @{ HttpStatus = $statusCode; Code = if ($body) { $body.code } else { -1 }; Message = if ($body) { $body.message } else { $_.Exception.Message }; Data = $null; Raw = $body; Success = $false }
    }
}

# ==================== Step 1: Compile ====================
function Step-Compile {
    if ($SkipCompile) { Write-Step "Compile: SKIPPED (-SkipCompile)"; return $true }
    Write-Step "Compiling project ..."
    $mvnw = Join-Path $ProjectDir "mvnw.cmd"
    if (-not (Test-Path $mvnw)) { Write-Err "mvnw.cmd not found at $ProjectDir"; return $false }
    $proc = Start-Process -FilePath $mvnw -ArgumentList "compile -q" -WorkingDirectory $ProjectDir -NoNewWindow -Wait -PassThru
    if ($proc.ExitCode -eq 0) { Write-Ok "Compile succeeded"; return $true }
    else { Write-Err "Compile failed (exit=$($proc.ExitCode))"; return $false }
}

# ==================== Step 2: Server ====================
function Test-ServerUp {
    try {
        Invoke-WebRequest -Uri "$BaseUrl/api/auth/login" -Method POST -ContentType "application/json" -Body '{"account":"_","password":"_"}' -UseBasicParsing -ErrorAction Stop | Out-Null
        return $true
    } catch {
        if ($_.Exception.Response) { return $true }
        return $false
    }
}

function Step-Server {
    Write-Step "Checking server at $BaseUrl ..."
    if (Test-ServerUp) { Write-Ok "Server already running"; return $true }

    Write-Host "   Starting server ..." -ForegroundColor Yellow
    $mvnw = Join-Path $ProjectDir "mvnw.cmd"
    Start-Process -FilePath $mvnw -ArgumentList "spring-boot:run" -WorkingDirectory $ProjectDir -NoNewWindow
    $script:ServerStartedByUs = $true

    for ($i = 0; $i -lt $ServerWaitSeconds; $i += 3) {
        Start-Sleep -Seconds 3
        Write-Host "   ... waiting ($($i+3)s/$($ServerWaitSeconds)s)" -ForegroundColor DarkGray -NoNewline
        if (Test-ServerUp) {
            Write-Host ""
            Write-Ok "Server started successfully"
            return $true
        }
        Write-Host "" -NoNewline
    }
    Write-Err "Server did not start within ${ServerWaitSeconds}s"
    return $false
}

# ==================== Step 3: Seed Data ====================
function Step-SeedData {
    if ($SkipSeed) { Write-Step "Seed data: SKIPPED (-SkipSeed)"; return $true }
    Write-Step "Checking test accounts ..."

    # Try login as all test accounts
    $r1 = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "Admin123" }
    $r2 = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_student_auto"; password = "TestPass123" }
    $r3 = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_organizer_auto"; password = "TestPass123" }
    if ($r1.Code -eq 200 -and $r2.Code -eq 200 -and $r3.Code -eq 200) {
        Write-Ok "All test accounts exist (admin, student, organizer)"
        return $true
    }

    Write-Host "   Seeding test data via MySQL ..." -ForegroundColor Yellow
    $seedFile = Join-Path $script:ScriptDir "seed-data.sql"
    if (-not (Test-Path $seedFile)) { Write-Err "seed-data.sql not found at $seedFile"; return $false }

    # Write a temp .bat to execute SQL (avoids PowerShell quoting issues with mysql)
    $batFile = Join-Path $env:TEMP "campushub_seed.bat"
    $batContent = "@echo off`r`nset MYSQL_PWD=$MysqlPwd`r`nmysql -u $MysqlUser $MysqlDb < `"$seedFile`" 2>&1"
    [System.IO.File]::WriteAllText($batFile, $batContent, [System.Text.Encoding]::ASCII)
    $proc = Start-Process -FilePath "cmd.exe" -ArgumentList "/c `"$batFile`"" -NoNewWindow -Wait -PassThru -RedirectStandardOutput (Join-Path $env:TEMP "seed_out.txt")
    Remove-Item $batFile -ErrorAction SilentlyContinue

    if ($proc.ExitCode -eq 0) {
        Write-Ok "Seed data inserted"
        # Verify
        $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "Admin123" }
        if ($r.Code -eq 200) { Write-Ok "Admin login verified after seed"; return $true }
        else { Write-Err "Admin login still fails after seed: $($r.Message)"; return $false }
    } else {
        $out = Get-Content (Join-Path $env:TEMP "seed_out.txt") -ErrorAction SilentlyContinue
        Write-Err "Seed failed: $out"
        return $false
    }
}

# ==================== Step 4: Initialize Tokens ====================
function Step-InitTokens {
    Write-Step "Acquiring auth tokens ..."
    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "Admin123" }
    if ($r.Code -eq 200) {
        $script:Tokens["ADMIN"] = $r.Data.accessToken
        $script:Tokens["ADMIN_REFRESH"] = $r.Data.refreshToken
        $script:AdminUserId = $r.Data.userId
        Write-Ok "Admin token OK (userId=$($r.Data.userId))"
    } else { Write-Warn "Admin login failed: $($r.Message)" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_student_auto"; password = "TestPass123" }
    if ($r.Code -eq 200) {
        $script:Tokens["STUDENT"] = $r.Data.accessToken
        $script:Tokens["STUDENT_REFRESH"] = $r.Data.refreshToken
        $script:StudentUserId = $r.Data.userId
        Write-Ok "Student token OK (userId=$($r.Data.userId))"
    } else { Write-Warn "Student login failed: $($r.Message)" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_organizer_auto"; password = "TestPass123" }
    if ($r.Code -eq 200) {
        $script:Tokens["ORGANIZER"] = $r.Data.accessToken
        $script:OrganizerUserId = $r.Data.userId
        Write-Ok "Organizer token OK (userId=$($r.Data.userId))"
    } else { Write-Warn "Organizer login failed: $($r.Message)" }
}

# ==================== Phase 1: Auth Tests ====================
function Test-Auth {
    Write-Host "`n=== Suite: Authentication ===" -ForegroundColor Magenta

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "Admin123" }
    if ($r.Code -eq 200 -and $r.Data.accessToken) { Write-TestResult "Login valid credentials" "PASS" "" }
    else { Write-TestResult "Login valid credentials" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "WrongPass999" }
    if ($r.Code -ne 200) { Write-TestResult "Login wrong password rejected" "PASS" "" }
    else { Write-TestResult "Login wrong password rejected" "FAIL" "Should reject wrong password" }

    $rWrong = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "WrongPass999" }
    $rNone  = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "nonexistent_user_xyz"; password = "Whatever123" }
    if ($rWrong.Message -eq $rNone.Message) { Write-TestResult "Error msg desensitized (same for wrong pw & nonexistent)" "PASS" "" }
    else { Write-TestResult "Error msg desensitized (same for wrong pw & nonexistent)" "FAIL" "wrong=[$($rWrong.Message)] none=[$($rNone.Message)]" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = ""; password = "" }
    if ($r.Code -ne 200) { Write-TestResult "Login empty fields rejected" "PASS" "" }
    else { Write-TestResult "Login empty fields rejected" "FAIL" "Should reject empty" }

    $refreshTok = if ($script:Tokens["STUDENT_REFRESH"]) { $script:Tokens["STUDENT_REFRESH"] } elseif ($script:Tokens["ADMIN_REFRESH"]) { $script:Tokens["ADMIN_REFRESH"] } else { $null }
    if ($refreshTok) {
        $r = Invoke-Api -Method GET -Path "/api/user/profile" -Token $refreshTok
        if ($r.HttpStatus -eq 401) { Write-TestResult "Refresh token rejected for API auth" "PASS" "" }
        else { Write-TestResult "Refresh token rejected for API auth" "FAIL" "Expected 401, got $($r.HttpStatus)" }
    } else { Write-TestResult "Refresh token rejected for API auth" "SKIP" "No refresh token" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin"; password = "Admin123" }
    if ($r.Code -eq 200) {
        $missing = @()
        if (-not $r.Data.accessToken)  { $missing += "accessToken" }
        if (-not $r.Data.refreshToken) { $missing += "refreshToken" }
        if (-not $r.Data.userId)       { $missing += "userId" }
        if (-not $r.Data.roles)        { $missing += "roles" }
        if (-not $r.Data.username)     { $missing += "username" }
        if ($missing.Count -eq 0) { Write-TestResult "Login response has all required fields" "PASS" "" }
        else { Write-TestResult "Login response has all required fields" "FAIL" "Missing: $($missing -join ', ')" }
    } else { Write-TestResult "Login response has all required fields" "SKIP" "Login failed" }

    $r = Invoke-Api -Method GET -Path "/api/user/profile" -Token "invalid.token.here"
    if ($r.HttpStatus -eq 401) { Write-TestResult "Invalid token returns 401" "PASS" "" }
    else { Write-TestResult "Invalid token returns 401" "FAIL" "Expected 401, got $($r.HttpStatus)" }

    $r = Invoke-Api -Method GET -Path "/api/user/profile"
    if ($r.HttpStatus -eq 401) { Write-TestResult "No token returns 401" "PASS" "" }
    else { Write-TestResult "No token returns 401" "FAIL" "Expected 401, got $($r.HttpStatus)" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "2024019999"; password = "TestPass123" }
    if ($r.Code -eq 200) { Write-TestResult "Login with student_no" "PASS" "" }
    else { Write-TestResult "Login with student_no" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "admin@campushub.test"; password = "Admin123" }
    if ($r.Code -eq 200) { Write-TestResult "Login with email" "PASS" "" }
    else { Write-TestResult "Login with email" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
}

# ==================== Phase 1: Profile Tests ====================
function Test-Profile {
    Write-Host "`n=== Suite: User Profile ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ADMIN"]) {
        Write-TestResult "Get profile" "SKIP" "No auth token"
        Write-TestResult "Update profile" "SKIP" "No auth token"
        Write-TestResult "Profile response fields" "SKIP" "No auth token"
        return
    }
    $tok = $script:Tokens["ADMIN"]

    $r = Invoke-Api -Method GET -Path "/api/user/profile" -Token $tok
    if ($r.Code -eq 200 -and $r.Data.userId) { Write-TestResult "Get own profile" "PASS" "" }
    else { Write-TestResult "Get own profile" "FAIL" "code=$($r.Code)" }

    if ($r.Code -eq 200) {
        $requiredFields = @("userId", "username", "email", "status", "roles", "createdAt")
        $props = $r.Data.PSObject.Properties.Name
        $missing = $requiredFields | Where-Object { $_ -notin $props -or $null -eq $r.Data.$_ }
        if ($missing.Count -eq 0) { Write-TestResult "Profile has all required fields" "PASS" "" }
        else { Write-TestResult "Profile has all required fields" "FAIL" "Missing: $($missing -join ', ')" }
    }

    $ts = Get-Date -Format "HHmmss"
    $newNick = "test_nick_$ts"
    $r = Invoke-Api -Method PUT -Path "/api/user/profile" -Token $tok -Body @{ nickname = $newNick }
    if ($r.Code -eq 200) {
        Write-TestResult "Update nickname" "PASS" ""
        $r2 = Invoke-Api -Method GET -Path "/api/user/profile" -Token $tok
        if ($r2.Data.nickname -eq $newNick) { Write-TestResult "Updated nickname persisted" "PASS" "" }
        else { Write-TestResult "Updated nickname persisted" "FAIL" "Expected $newNick, got $($r2.Data.nickname)" }
    } else {
        Write-TestResult "Update nickname" "FAIL" "code=$($r.Code) msg=$($r.Message)"
        Write-TestResult "Updated nickname persisted" "SKIP" "Update failed"
    }

    $r = Invoke-Api -Method PUT -Path "/api/user/password" -Token $tok -Body @{ oldPassword = "TotallyWrong999"; newPassword = "NewPass123"; confirmPassword = "NewPass123" }
    if ($r.Code -ne 200) { Write-TestResult "Change password wrong old rejected" "PASS" "" }
    else { Write-TestResult "Change password wrong old rejected" "FAIL" "Should reject" }

    $r = Invoke-Api -Method PUT -Path "/api/user/password" -Token $tok -Body @{ oldPassword = "Admin123"; newPassword = "Admin123"; confirmPassword = "Admin123" }
    if ($r.Code -ne 200) { Write-TestResult "Change password same as old rejected" "PASS" "" }
    else { Write-TestResult "Change password same as old rejected" "FAIL" "Should reject" }

    $r = Invoke-Api -Method GET -Path "/api/user/profile"
    if ($r.HttpStatus -eq 401) { Write-TestResult "Profile without token returns 401" "PASS" "" }
    else { Write-TestResult "Profile without token returns 401" "FAIL" "Expected 401, got $($r.HttpStatus)" }
}

# ==================== Phase 1: Admin Tests ====================
function Test-AdminUser {
    Write-Host "`n=== Suite: Admin User Management ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ADMIN"]) { Write-TestResult "Admin tests" "SKIP" "No admin token"; return }
    $tok = $script:Tokens["ADMIN"]

    $r = Invoke-Api -Method GET -Path "/api/admin/users" -Token $tok -QueryParams @{ pageNum = 1; pageSize = 5 }
    if ($r.Code -eq 200 -and $null -ne $r.Data.records) { Write-TestResult "List users (paginated)" "PASS" "" }
    else { Write-TestResult "List users (paginated)" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    if ($script:Tokens["STUDENT"]) {
        $r = Invoke-Api -Method GET -Path "/api/admin/users" -Token $script:Tokens["STUDENT"]
        if ($r.Code -eq 403) { Write-TestResult "Non-admin list users rejected (403)" "PASS" "" }
        else { Write-TestResult "Non-admin list users rejected (403)" "FAIL" "Expected 403, got code=$($r.Code)" }
    } else { Write-TestResult "Non-admin list users rejected (403)" "SKIP" "No student token" }

    $r = Invoke-Api -Method GET -Path "/api/admin/users" -Token $tok -QueryParams @{ keyword = "admin"; pageNum = 1; pageSize = 10 }
    if ($r.Code -eq 200) { Write-TestResult "Search users by keyword" "PASS" "" }
    else { Write-TestResult "Search users by keyword" "FAIL" "code=$($r.Code)" }

    $r = Invoke-Api -Method GET -Path "/api/admin/users" -Token $tok -QueryParams @{ status = 1; pageNum = 1; pageSize = 10 }
    if ($r.Code -eq 200) { Write-TestResult "Filter users by status" "PASS" "" }
    else { Write-TestResult "Filter users by status" "FAIL" "code=$($r.Code)" }

    if ($script:AdminUserId) {
        $r = Invoke-Api -Method PUT -Path "/api/admin/users/$($script:AdminUserId)/status" -Token $tok -QueryParams @{ status = 3 }
        if ($r.Code -ne 200) { Write-TestResult "Admin cannot disable self" "PASS" "" }
        else { Write-TestResult "Admin cannot disable self" "FAIL" "Should prevent self-disable" }
    } else { Write-TestResult "Admin cannot disable self" "SKIP" "No admin userId" }

    if ($script:AdminUserId) {
        $r = Invoke-Api -Method DELETE -Path "/api/admin/users/$($script:AdminUserId)/roles/ADMIN" -Token $tok
        if ($r.Code -ne 200) { Write-TestResult "Admin cannot revoke own ADMIN role" "PASS" "" }
        else { Write-TestResult "Admin cannot revoke own ADMIN role" "FAIL" "Should prevent self-revoke" }
    } else { Write-TestResult "Admin cannot revoke own ADMIN role" "SKIP" "No admin userId" }

    if ($script:StudentUserId) {
        $testUid = $script:StudentUserId
        $r = Invoke-Api -Method GET -Path "/api/admin/users/$testUid" -Token $tok
        if ($r.Code -eq 200) {
            Write-TestResult "Get user detail" "PASS" ""
            if ($r.Data.PSObject.Properties.Name -contains "unlockTime") { Write-TestResult "User detail has unlockTime field" "PASS" "" }
            else { Write-TestResult "User detail has unlockTime field" "FAIL" "Field unlockTime missing" }
        } else {
            Write-TestResult "Get user detail" "FAIL" "code=$($r.Code)"
            Write-TestResult "User detail has unlockTime field" "SKIP" "Detail failed"
        }
        $r = Invoke-Api -Method PUT -Path "/api/admin/users/$testUid/status" -Token $tok -QueryParams @{ status = 3 }
        if ($r.Code -eq 200) { Write-TestResult "Disable user" "PASS" "" }
        else { Write-TestResult "Disable user" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

        $r = Invoke-Api -Method PUT -Path "/api/admin/users/$testUid/status" -Token $tok -QueryParams @{ status = 1 }
        if ($r.Code -eq 200) { Write-TestResult "Enable user (re-activate)" "PASS" "" }
        else { Write-TestResult "Enable user (re-activate)" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else {
        Write-TestResult "Get user detail" "SKIP" "No student user"
        Write-TestResult "User detail has unlockTime field" "SKIP" "No student user"
        Write-TestResult "Disable user" "SKIP" "No student user"
        Write-TestResult "Enable user (re-activate)" "SKIP" "No student user"
    }
}

# ==================== Phase 2: Reset Password Tests ====================
function Test-ResetPassword {
    Write-Host "`n=== Suite: Admin Reset Password ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ADMIN"] -or -not $script:StudentUserId) {
        Write-TestResult "Reset password" "SKIP" "No admin token or student user"
        return
    }
    $tok = $script:Tokens["ADMIN"]

    $r = Invoke-Api -Method PUT -Path "/api/admin/users/$($script:StudentUserId)/reset-password" -Token $tok
    if ($r.Code -eq 200) { Write-TestResult "Admin reset user password" "PASS" "" }
    else { Write-TestResult "Admin reset user password" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Non-admin rejected
    if ($script:Tokens["STUDENT"]) {
        $r = Invoke-Api -Method PUT -Path "/api/admin/users/$($script:StudentUserId)/reset-password" -Token $script:Tokens["STUDENT"]
        if ($r.Code -eq 403) { Write-TestResult "Non-admin reset password rejected" "PASS" "" }
        else { Write-TestResult "Non-admin reset password rejected" "FAIL" "Expected 403, got $($r.Code)" }
    } else { Write-TestResult "Non-admin reset password rejected" "SKIP" "No student token" }

    # Restore student password so later tests still work
    # The student password is now the last 6 digits of student_no: "019999"
    # Re-login with new password to verify reset worked
    $r = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_student_auto"; password = "019999" }
    if ($r.Code -eq 200) {
        Write-TestResult "Login with reset password works" "PASS" ""
        $script:Tokens["STUDENT"] = $r.Data.accessToken
    } else {
        # Try default password
        $r2 = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ account = "test_student_auto"; password = "Abc123456" }
        if ($r2.Code -eq 200) {
            Write-TestResult "Login with reset password works" "PASS" "(default pwd)"
            $script:Tokens["STUDENT"] = $r2.Data.accessToken
        } else {
            Write-TestResult "Login with reset password works" "FAIL" "Neither 019999 nor Abc123456 works"
        }
    }
}

# ==================== Phase 2: Category Tests ====================
function Test-Category {
    Write-Host "`n=== Suite: Category Management ===" -ForegroundColor Magenta
    $tok = $script:Tokens["ADMIN"]

    # List enabled categories (seeded 8)
    $r = Invoke-Api -Method GET -Path "/api/categories" -Token $tok
    if ($r.Code -eq 200 -and $r.Data.Count -ge 1) { Write-TestResult "List enabled categories" "PASS" "count=$($r.Data.Count)" }
    else { Write-TestResult "List enabled categories" "FAIL" "code=$($r.Code)" }

    # Create category (admin)
    $ts = Get-Date -Format "HHmmss"
    $r = Invoke-Api -Method POST -Path "/api/categories" -Token $tok -Body @{ name = "TestCat_$ts"; icon = "star"; color = "#FF0000"; sortOrder = 99 }
    if ($r.Code -eq 200 -and $r.Data.id) {
        Write-TestResult "Create category" "PASS" "id=$($r.Data.id)"
        $script:TestCategoryId = $r.Data.id
    } else { Write-TestResult "Create category" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Duplicate name rejected
    $r = Invoke-Api -Method POST -Path "/api/categories" -Token $tok -Body @{ name = "TestCat_$ts"; icon = "star"; color = "#FF0000" }
    if ($r.Code -ne 200) { Write-TestResult "Duplicate category name rejected" "PASS" "" }
    else { Write-TestResult "Duplicate category name rejected" "FAIL" "Should reject duplicate" }

    # Update category
    if ($script:TestCategoryId) {
        $r = Invoke-Api -Method PUT -Path "/api/categories/$($script:TestCategoryId)" -Token $tok -Body @{ name = "TestCatUpdated_$ts"; icon = "star"; color = "#00FF00" }
        if ($r.Code -eq 200) { Write-TestResult "Update category" "PASS" "" }
        else { Write-TestResult "Update category" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else { Write-TestResult "Update category" "SKIP" "No test category" }

    # Disable category
    if ($script:TestCategoryId) {
        $r = Invoke-Api -Method PUT -Path "/api/categories/$($script:TestCategoryId)/status" -Token $tok -QueryParams @{ enabled = 0 }
        if ($r.Code -eq 200) { Write-TestResult "Disable category" "PASS" "" }
        else { Write-TestResult "Disable category" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

        # Re-enable
        $r = Invoke-Api -Method PUT -Path "/api/categories/$($script:TestCategoryId)/status" -Token $tok -QueryParams @{ enabled = 1 }
        if ($r.Code -eq 200) { Write-TestResult "Re-enable category" "PASS" "" }
        else { Write-TestResult "Re-enable category" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else {
        Write-TestResult "Disable category" "SKIP" "No test category"
        Write-TestResult "Re-enable category" "SKIP" "No test category"
    }

    # Non-admin create rejected
    if ($script:Tokens["STUDENT"]) {
        $r = Invoke-Api -Method POST -Path "/api/categories" -Token $script:Tokens["STUDENT"] -Body @{ name = "Unauthorized_$ts" }
        if ($r.Code -eq 403) { Write-TestResult "Non-admin create category rejected" "PASS" "" }
        else { Write-TestResult "Non-admin create category rejected" "FAIL" "Expected 403, got $($r.Code)" }
    } else { Write-TestResult "Non-admin create category rejected" "SKIP" "No student token" }
}

# ==================== Phase 2: Activity CRUD + State Machine Tests ====================
function Test-Activity {
    Write-Host "`n=== Suite: Activity CRUD + State Machine ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ORGANIZER"]) {
        Write-TestResult "Activity tests" "SKIP" "No organizer token"
        return
    }
    $orgTok = $script:Tokens["ORGANIZER"]
    $admTok = $script:Tokens["ADMIN"]

    # Pick first enabled category
    $cats = Invoke-Api -Method GET -Path "/api/categories" -Token $admTok
    $catId = if ($cats.Data -and $cats.Data.Count -gt 0) { $cats.Data[0].id } else { $null }

    $future1 = (Get-Date).AddDays(7).ToString("yyyy-MM-ddTHH:mm:ss")
    $future2 = (Get-Date).AddDays(8).ToString("yyyy-MM-ddTHH:mm:ss")
    $regStart = (Get-Date).AddDays(1).ToString("yyyy-MM-ddTHH:mm:ss")
    $regEnd   = (Get-Date).AddDays(6).ToString("yyyy-MM-ddTHH:mm:ss")

    # Create activity (organizer)
    $body = @{
        title = "Test Activity $(Get-Date -Format 'HHmmss')"
        description = "Auto-generated test activity"
        categoryId = $catId
        location = "Test Hall A"
        startTime = $future1
        endTime = $future2
        registrationStart = $regStart
        registrationEnd = $regEnd
        maxParticipants = 50
    }
    $r = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($r.Code -eq 200 -and $r.Data.id) {
        Write-TestResult "Create activity (organizer)" "PASS" "id=$($r.Data.id)"
        $script:TestActivityId = $r.Data.id
    } else {
        Write-TestResult "Create activity (organizer)" "FAIL" "code=$($r.Code) msg=$($r.Message)"
        return
    }

    # Verify initial status = DRAFT
    if ($r.Data.status -eq "DRAFT") { Write-TestResult "New activity status is DRAFT" "PASS" "" }
    else { Write-TestResult "New activity status is DRAFT" "FAIL" "status=$($r.Data.status)" }

    # Non-organizer create rejected
    $r = Invoke-Api -Method POST -Path "/api/activities" -Token $script:Tokens["STUDENT"] -Body $body
    if ($r.Code -eq 403) { Write-TestResult "Non-organizer create rejected (403)" "PASS" "" }
    else { Write-TestResult "Non-organizer create rejected (403)" "FAIL" "code=$($r.Code)" }

    # Get detail
    $r = Invoke-Api -Method GET -Path "/api/activities/$($script:TestActivityId)" -Token $orgTok
    if ($r.Code -eq 200 -and $r.Data.title) { Write-TestResult "Get activity detail" "PASS" "" }
    else { Write-TestResult "Get activity detail" "FAIL" "code=$($r.Code)" }

    # Update activity (DRAFT state)
    $body.title = "Updated Activity $(Get-Date -Format 'HHmmss')"
    $r = Invoke-Api -Method PUT -Path "/api/activities/$($script:TestActivityId)" -Token $orgTok -Body $body
    if ($r.Code -eq 200) { Write-TestResult "Update activity (DRAFT)" "PASS" "" }
    else { Write-TestResult "Update activity (DRAFT)" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Submit for audit: DRAFT -> PENDING_AUDIT
    $r = Invoke-Api -Method PUT -Path "/api/activities/$($script:TestActivityId)/submit" -Token $orgTok
    if ($r.Code -eq 200) { Write-TestResult "Submit activity (DRAFT->PENDING_AUDIT)" "PASS" "" }
    else { Write-TestResult "Submit activity (DRAFT->PENDING_AUDIT)" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Cannot edit while PENDING_AUDIT
    $r = Invoke-Api -Method PUT -Path "/api/activities/$($script:TestActivityId)" -Token $orgTok -Body $body
    if ($r.Code -ne 200) { Write-TestResult "Edit blocked during PENDING_AUDIT" "PASS" "" }
    else { Write-TestResult "Edit blocked during PENDING_AUDIT" "FAIL" "Should block edit" }

    # Cannot submit again
    $r = Invoke-Api -Method PUT -Path "/api/activities/$($script:TestActivityId)/submit" -Token $orgTok
    if ($r.Code -ne 200) { Write-TestResult "Re-submit blocked during PENDING_AUDIT" "PASS" "" }
    else { Write-TestResult "Re-submit blocked during PENDING_AUDIT" "FAIL" "Should block re-submit" }

    # Public list
    $r = Invoke-Api -Method GET -Path "/api/activities" -Token $orgTok -QueryParams @{ pageNum = 1; pageSize = 10 }
    if ($r.Code -eq 200 -and $null -ne $r.Data.records) { Write-TestResult "Public activity list (paginated)" "PASS" "" }
    else { Write-TestResult "Public activity list (paginated)" "FAIL" "code=$($r.Code)" }

    # Delete activity (create another DRAFT to delete)
    $body.title = "ToDelete $(Get-Date -Format 'HHmmss')"
    $rDel = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($rDel.Code -eq 200) {
        $delId = $rDel.Data.id
        $r = Invoke-Api -Method DELETE -Path "/api/activities/$delId" -Token $orgTok
        if ($r.Code -eq 200) { Write-TestResult "Delete DRAFT activity" "PASS" "" }
        else { Write-TestResult "Delete DRAFT activity" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else { Write-TestResult "Delete DRAFT activity" "SKIP" "Could not create test activity" }
}

# ==================== Phase 2: Admin Audit Tests ====================
function Test-AdminAudit {
    Write-Host "`n=== Suite: Admin Activity Audit ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ADMIN"] -or -not $script:Tokens["ORGANIZER"]) {
        Write-TestResult "Audit tests" "SKIP" "No admin or organizer token"
        return
    }
    $admTok = $script:Tokens["ADMIN"]
    $orgTok = $script:Tokens["ORGANIZER"]

    # Use the activity submitted in Test-Activity (PENDING_AUDIT)
    # Or create a fresh one
    $future1 = (Get-Date).AddDays(10).ToString("yyyy-MM-ddTHH:mm:ss")
    $future2 = (Get-Date).AddDays(11).ToString("yyyy-MM-ddTHH:mm:ss")

    # --- Test REJECT flow ---
    $body = @{ title = "AuditReject $(Get-Date -Format 'HHmmss')"; description = "test"; location = "Hall"; startTime = $future1; endTime = $future2; maxParticipants = 10 }
    $rC = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($rC.Code -eq 200) {
        $rejId = $rC.Data.id
        Invoke-Api -Method PUT -Path "/api/activities/$rejId/submit" -Token $orgTok | Out-Null

        # Reject without reason should fail
        $r = Invoke-Api -Method PUT -Path "/api/admin/activities/$rejId/reject" -Token $admTok -Body @{ }
        if ($r.Code -ne 200) { Write-TestResult "Reject without reason blocked" "PASS" "" }
        else { Write-TestResult "Reject without reason blocked" "FAIL" "Should require reason" }

        # Reject with reason
        $r = Invoke-Api -Method PUT -Path "/api/admin/activities/$rejId/reject" -Token $admTok -Body @{ reason = "Test rejection reason" }
        if ($r.Code -eq 200) { Write-TestResult "Reject activity with reason" "PASS" "" }
        else { Write-TestResult "Reject activity with reason" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

        # Verify status is REJECTED and can be re-edited
        $r = Invoke-Api -Method GET -Path "/api/activities/$rejId" -Token $orgTok
        if ($r.Code -eq 200 -and $r.Data.status -eq "REJECTED") { Write-TestResult "Rejected activity status correct" "PASS" "" }
        else { Write-TestResult "Rejected activity status correct" "FAIL" "status=$($r.Data.status)" }
    } else { 
        Write-TestResult "Reject without reason blocked" "SKIP" "Create failed"
        Write-TestResult "Reject activity with reason" "SKIP" "Create failed"
        Write-TestResult "Rejected activity status correct" "SKIP" "Create failed"
    }

    # --- Test APPROVE flow ---
    $body.title = "AuditApprove $(Get-Date -Format 'HHmmss')"
    $rC = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($rC.Code -eq 200) {
        $appId = $rC.Data.id
        Invoke-Api -Method PUT -Path "/api/activities/$appId/submit" -Token $orgTok | Out-Null

        $r = Invoke-Api -Method PUT -Path "/api/admin/activities/$appId/approve" -Token $admTok
        if ($r.Code -eq 200) { Write-TestResult "Approve activity" "PASS" "" }
        else { Write-TestResult "Approve activity" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

        # Verify status APPROVED
        $r = Invoke-Api -Method GET -Path "/api/activities/$appId" -Token $orgTok
        if ($r.Code -eq 200 -and $r.Data.status -eq "APPROVED") { Write-TestResult "Approved activity status correct" "PASS" "" }
        else { Write-TestResult "Approved activity status correct" "FAIL" "status=$($r.Data.status)" }

        # Force withdraw
        $r = Invoke-Api -Method PUT -Path "/api/admin/activities/$appId/force-withdraw" -Token $admTok
        if ($r.Code -eq 200) { Write-TestResult "Force withdraw activity" "PASS" "" }
        else { Write-TestResult "Force withdraw activity" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else {
        Write-TestResult "Approve activity" "SKIP" "Create failed"
        Write-TestResult "Approved activity status correct" "SKIP" "Create failed"
        Write-TestResult "Force withdraw activity" "SKIP" "Create failed"
    }

    # Pending list (admin)
    $r = Invoke-Api -Method GET -Path "/api/admin/activities/pending" -Token $admTok -QueryParams @{ pageNum = 1; pageSize = 10 }
    if ($r.Code -eq 200 -and $null -ne $r.Data.records) { Write-TestResult "List pending audit activities" "PASS" "" }
    else { Write-TestResult "List pending audit activities" "FAIL" "code=$($r.Code)" }

    # Non-admin audit rejected
    if ($script:TestActivityId) {
        $r = Invoke-Api -Method PUT -Path "/api/admin/activities/$($script:TestActivityId)/approve" -Token $orgTok
        if ($r.Code -eq 403) { Write-TestResult "Non-admin approve rejected (403)" "PASS" "" }
        else { Write-TestResult "Non-admin approve rejected (403)" "FAIL" "Expected 403, got $($r.Code)" }
    } else { Write-TestResult "Non-admin approve rejected (403)" "SKIP" "No test activity" }
}

# ==================== Phase 3: Registration Tests ====================
function Test-Registration {
    Write-Host "`n=== Suite: Activity Registration ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ORGANIZER"] -or -not $script:Tokens["STUDENT"]) {
        Write-TestResult "Registration tests" "SKIP" "No organizer or student token"
        return
    }
    $orgTok = $script:Tokens["ORGANIZER"]
    $stuTok = $script:Tokens["STUDENT"]
    $admTok = $script:Tokens["ADMIN"]

    # Create and approve an activity for registration testing
    $future1 = (Get-Date).AddDays(14).ToString("yyyy-MM-ddTHH:mm:ss")
    $future2 = (Get-Date).AddDays(15).ToString("yyyy-MM-ddTHH:mm:ss")
    $body = @{ title = "RegTest $(Get-Date -Format 'HHmmss')"; description = "Registration test"; location = "Hall B"; startTime = $future1; endTime = $future2; maxParticipants = 2 }
    $rC = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($rC.Code -ne 200) { Write-TestResult "Setup: create activity for reg" "FAIL" "code=$($rC.Code)"; return }
    $regActId = $rC.Data.id

    Invoke-Api -Method PUT -Path "/api/activities/$regActId/submit" -Token $orgTok | Out-Null
    Invoke-Api -Method PUT -Path "/api/admin/activities/$regActId/approve" -Token $admTok | Out-Null

    # Student registers
    $r = Invoke-Api -Method POST -Path "/api/activities/$regActId/register" -Token $stuTok
    if ($r.Code -eq 200 -and $r.Data.checkinCode -and $r.Data.id) {
        Write-TestResult "Student register for activity" "PASS" "code=$($r.Data.checkinCode)"
        $script:TestCheckinCode = $r.Data.checkinCode
        $script:TestRegistrationId = $r.Data.id
    } else { Write-TestResult "Student register for activity" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Duplicate registration rejected (idempotent)
    $r = Invoke-Api -Method POST -Path "/api/activities/$regActId/register" -Token $stuTok
    if ($r.Code -ne 200) { Write-TestResult "Duplicate registration rejected" "PASS" "" }
    else { Write-TestResult "Duplicate registration rejected" "FAIL" "Should reject duplicate" }

    # v2 核心测试: Organizer approves registration (triggers 三层防御: Redisson 锁 + Redis DECR + MySQL CAS)
    if ($script:TestRegistrationId) {
        $r = Invoke-Api -Method PUT -Path "/api/activities/registrations/$($script:TestRegistrationId)/approve" -Token $orgTok
        if ($r.Code -eq 200) { Write-TestResult "v2: Organizer approve registration (三层防御)" "PASS" "" }
        else { Write-TestResult "v2: Organizer approve registration (三层防御)" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else {
        Write-TestResult "v2: Organizer approve registration (三层防御)" "SKIP" "No registrationId captured"
    }

    # Get checkin code (should work only after approval - status=REGISTERED)
    $r = Invoke-Api -Method GET -Path "/api/activities/$regActId/checkin-code" -Token $stuTok
    if ($r.Code -eq 200 -and $r.Data) { Write-TestResult "Get checkin code" "PASS" "" }
    else { Write-TestResult "Get checkin code" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # My registrations
    $r = Invoke-Api -Method GET -Path "/api/activities/my-registrations" -Token $stuTok
    if ($r.Code -eq 200 -and $r.Data.Count -ge 1) { Write-TestResult "My registrations list" "PASS" "count=$($r.Data.Count)" }
    else { Write-TestResult "My registrations list" "FAIL" "code=$($r.Code)" }

    # Organizer views registration list
    $r = Invoke-Api -Method GET -Path "/api/activities/$regActId/registrations" -Token $orgTok
    if ($r.Code -eq 200 -and $r.Data.Count -ge 1) { Write-TestResult "Organizer view registration list" "PASS" "count=$($r.Data.Count)" }
    else { Write-TestResult "Organizer view registration list" "FAIL" "code=$($r.Code)" }

    # Non-creator cannot view registration list
    $r = Invoke-Api -Method GET -Path "/api/activities/$regActId/registrations" -Token $stuTok
    if ($r.Code -ne 200) { Write-TestResult "Non-creator view reg list rejected" "PASS" "" }
    else { Write-TestResult "Non-creator view reg list rejected" "FAIL" "Should reject" }

    # Cancel registration
    $r = Invoke-Api -Method DELETE -Path "/api/activities/$regActId/register" -Token $stuTok
    if ($r.Code -eq 200) { Write-TestResult "Cancel registration" "PASS" "" }
    else { Write-TestResult "Cancel registration" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Cancel again (not registered)
    $r = Invoke-Api -Method DELETE -Path "/api/activities/$regActId/register" -Token $stuTok
    if ($r.Code -ne 200) { Write-TestResult "Cancel when not registered rejected" "PASS" "" }
    else { Write-TestResult "Cancel when not registered rejected" "FAIL" "Should reject" }

    # Re-register + re-approve for checkin tests
    $r = Invoke-Api -Method POST -Path "/api/activities/$regActId/register" -Token $stuTok
    if ($r.Code -eq 200) {
        $script:TestCheckinCode = $r.Data.checkinCode
        $script:TestRegActivityId = $regActId
        $script:TestRegistrationId = $r.Data.id
        # Approve again so checkin can find the row (findByCheckinCode requires status=REGISTERED)
        if ($script:TestRegistrationId) {
            Invoke-Api -Method PUT -Path "/api/activities/registrations/$($script:TestRegistrationId)/approve" -Token $orgTok | Out-Null
        }
    }

    # Register on non-approved activity (create a DRAFT one)
    $body2 = @{ title = "DraftAct $(Get-Date -Format 'HHmmss')"; description = "test"; location = "X"; startTime = $future1; endTime = $future2; maxParticipants = 5 }
    $rD = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body2
    if ($rD.Code -eq 200) {
        $r = Invoke-Api -Method POST -Path "/api/activities/$($rD.Data.id)/register" -Token $stuTok
        if ($r.Code -ne 200) { Write-TestResult "Register on non-approved activity rejected" "PASS" "" }
        else { Write-TestResult "Register on non-approved activity rejected" "FAIL" "Should reject" }
    } else { Write-TestResult "Register on non-approved activity rejected" "SKIP" "Setup failed" }
}

# ==================== Phase 3: Check-in Tests ====================
function Test-Checkin {
    Write-Host "`n=== Suite: Activity Check-in ===" -ForegroundColor Magenta
    if (-not $script:Tokens["ORGANIZER"] -or -not $script:TestRegActivityId) {
        Write-TestResult "Checkin tests" "SKIP" "No organizer token or test activity"
        return
    }
    $orgTok = $script:Tokens["ORGANIZER"]
    $stuTok = $script:Tokens["STUDENT"]
    $actId = $script:TestRegActivityId

    # Checkin by code
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/code" -Token $orgTok -Body @{ code = $script:TestCheckinCode }
    if ($r.Code -eq 200) { Write-TestResult "Checkin by code" "PASS" "" }
    else { Write-TestResult "Checkin by code" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Duplicate checkin rejected
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/code" -Token $orgTok -Body @{ code = $script:TestCheckinCode }
    if ($r.Code -ne 200) { Write-TestResult "Duplicate checkin rejected" "PASS" "" }
    else { Write-TestResult "Duplicate checkin rejected" "FAIL" "Should reject duplicate" }

    # Checkin by student no
    # Need another registered student - use student_no supplementary checkin
    # The test_student_auto already checked in by code, so try student_no for same user -> should say already checked in
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/student-no" -Token $orgTok -Body @{ studentNo = "2024019999" }
    if ($r.Code -ne 200) { Write-TestResult "Student already checked in (by student_no)" "PASS" "" }
    else { Write-TestResult "Student already checked in (by student_no)" "FAIL" "Should reject" }

    # Invalid code
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/code" -Token $orgTok -Body @{ code = "INVALID9" }
    if ($r.Code -ne 200) { Write-TestResult "Invalid checkin code rejected" "PASS" "" }
    else { Write-TestResult "Invalid checkin code rejected" "FAIL" "Should reject invalid" }

    # Non-existent student no
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/student-no" -Token $orgTok -Body @{ studentNo = "9999999999" }
    if ($r.Code -ne 200) { Write-TestResult "Non-existent student_no rejected" "PASS" "" }
    else { Write-TestResult "Non-existent student_no rejected" "FAIL" "Should reject" }

    # Non-organizer checkin rejected
    $r = Invoke-Api -Method POST -Path "/api/activities/$actId/checkin/code" -Token $stuTok -Body @{ code = "ANYTHING" }
    if ($r.Code -eq 403) { Write-TestResult "Non-organizer checkin rejected (403)" "PASS" "" }
    else { Write-TestResult "Non-organizer checkin rejected (403)" "FAIL" "Expected 403, got $($r.Code)" }
}

# ==================== Phase 4: Announcement Tests ====================
function Test-Announcement {
    Write-Host "`n=== Suite: Announcements ===" -ForegroundColor Magenta
    $admTok = $script:Tokens["ADMIN"]
    $stuTok = $script:Tokens["STUDENT"]

    # Create announcement (admin)
    $r = Invoke-Api -Method POST -Path "/api/announcements" -Token $admTok -Body @{ title = "TestAnnouncement $(Get-Date -Format 'HHmmss')"; content = "Test content"; type = "NOTICE"; pinned = 0 }
    if ($r.Code -eq 200 -and $r.Data.id) {
        Write-TestResult "Create announcement" "PASS" "id=$($r.Data.id)"
        $script:TestAnnouncementId = $r.Data.id
    } else { Write-TestResult "Create announcement" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # List active (public)
    $r = Invoke-Api -Method GET -Path "/api/announcements"
    if ($r.Code -eq 200 -and $r.Data.Count -ge 1) { Write-TestResult "List active announcements (public)" "PASS" "count=$($r.Data.Count)" }
    else { Write-TestResult "List active announcements (public)" "FAIL" "code=$($r.Code)" }

    # List all (admin only)
    $r = Invoke-Api -Method GET -Path "/api/announcements/all" -Token $admTok
    if ($r.Code -eq 200) { Write-TestResult "List all announcements (admin)" "PASS" "" }
    else { Write-TestResult "List all announcements (admin)" "FAIL" "code=$($r.Code)" }

    # Update announcement
    if ($script:TestAnnouncementId) {
        $r = Invoke-Api -Method PUT -Path "/api/announcements/$($script:TestAnnouncementId)" -Token $admTok -Body @{ title = "Updated Ann $(Get-Date -Format 'HHmmss')"; content = "Updated"; type = "URGENT" }
        if ($r.Code -eq 200) { Write-TestResult "Update announcement" "PASS" "" }
        else { Write-TestResult "Update announcement" "FAIL" "code=$($r.Code) msg=$($r.Message)" }
    } else { Write-TestResult "Update announcement" "SKIP" "No test announcement" }

    # Toggle status (下架)
    if ($script:TestAnnouncementId) {
        $r = Invoke-Api -Method PUT -Path "/api/announcements/$($script:TestAnnouncementId)/status" -Token $admTok -QueryParams @{ status = 0 }
        if ($r.Code -eq 200) { Write-TestResult "Disable announcement" "PASS" "" }
        else { Write-TestResult "Disable announcement" "FAIL" "code=$($r.Code)" }

        $r = Invoke-Api -Method PUT -Path "/api/announcements/$($script:TestAnnouncementId)/status" -Token $admTok -QueryParams @{ status = 1 }
        if ($r.Code -eq 200) { Write-TestResult "Re-enable announcement" "PASS" "" }
        else { Write-TestResult "Re-enable announcement" "FAIL" "code=$($r.Code)" }
    } else {
        Write-TestResult "Disable announcement" "SKIP" "No test announcement"
        Write-TestResult "Re-enable announcement" "SKIP" "No test announcement"
    }

    # Delete announcement
    if ($script:TestAnnouncementId) {
        $r = Invoke-Api -Method DELETE -Path "/api/announcements/$($script:TestAnnouncementId)" -Token $admTok
        if ($r.Code -eq 200) { Write-TestResult "Delete announcement" "PASS" "" }
        else { Write-TestResult "Delete announcement" "FAIL" "code=$($r.Code)" }
    } else { Write-TestResult "Delete announcement" "SKIP" "No test announcement" }

    # Non-admin create rejected
    $r = Invoke-Api -Method POST -Path "/api/announcements" -Token $stuTok -Body @{ title = "Unauthorized" }
    if ($r.Code -eq 403) { Write-TestResult "Non-admin create announcement rejected" "PASS" "" }
    else { Write-TestResult "Non-admin create announcement rejected" "FAIL" "Expected 403, got $($r.Code)" }
}

# ==================== Phase 4: Notification Tests ====================
function Test-Notification {
    Write-Host "`n=== Suite: Notifications ===" -ForegroundColor Magenta
    $stuTok = $script:Tokens["STUDENT"]
    $admTok = $script:Tokens["ADMIN"]

    # Get notifications list
    $r = Invoke-Api -Method GET -Path "/api/notifications" -Token $stuTok
    if ($r.Code -eq 200) { Write-TestResult "List notifications" "PASS" "count=$($r.Data.Count)" }
    else { Write-TestResult "List notifications" "FAIL" "code=$($r.Code)" }

    # Get unread count
    $r = Invoke-Api -Method GET -Path "/api/notifications/unread-count" -Token $stuTok
    if ($r.Code -eq 200 -and $null -ne $r.Data.unreadCount) { Write-TestResult "Get unread count" "PASS" "count=$($r.Data.unreadCount)" }
    else { Write-TestResult "Get unread count" "FAIL" "code=$($r.Code)" }

    # Mark all read
    $r = Invoke-Api -Method PUT -Path "/api/notifications/read-all" -Token $stuTok
    if ($r.Code -eq 200) { Write-TestResult "Mark all notifications read" "PASS" "" }
    else { Write-TestResult "Mark all notifications read" "FAIL" "code=$($r.Code)" }

    # Verify unread count is 0 after mark all
    $r = Invoke-Api -Method GET -Path "/api/notifications/unread-count" -Token $stuTok
    if ($r.Code -eq 200 -and $r.Data.unreadCount -eq 0) { Write-TestResult "Unread count is 0 after mark-all" "PASS" "" }
    else { Write-TestResult "Unread count is 0 after mark-all" "FAIL" "unread=$($r.Data.unreadCount)" }
}

# ==================== Phase 4: Feedback Tests ====================
function Test-Feedback {
    Write-Host "`n=== Suite: Activity Feedback ===" -ForegroundColor Magenta
    $stuTok = $script:Tokens["STUDENT"]
    $orgTok = $script:Tokens["ORGANIZER"]
    $admTok = $script:Tokens["ADMIN"]

    # Create an approved activity and register student for feedback
    $future1 = (Get-Date).AddDays(20).ToString("yyyy-MM-ddTHH:mm:ss")
    $future2 = (Get-Date).AddDays(21).ToString("yyyy-MM-ddTHH:mm:ss")
    $body = @{ title = "FeedbackTest $(Get-Date -Format 'HHmmss')"; description = "test"; location = "Hall"; startTime = $future1; endTime = $future2; maxParticipants = 10 }
    $rC = Invoke-Api -Method POST -Path "/api/activities" -Token $orgTok -Body $body
    if ($rC.Code -ne 200) { Write-TestResult "Setup: create activity for feedback" "FAIL" "code=$($rC.Code)"; return }
    $fbActId = $rC.Data.id
    Invoke-Api -Method PUT -Path "/api/activities/$fbActId/submit" -Token $orgTok | Out-Null
    Invoke-Api -Method PUT -Path "/api/admin/activities/$fbActId/approve" -Token $admTok | Out-Null
    Invoke-Api -Method POST -Path "/api/activities/$fbActId/register" -Token $stuTok | Out-Null

    # Submit feedback
    $r = Invoke-Api -Method POST -Path "/api/activities/$fbActId/feedback" -Token $stuTok -Body @{ rating = 5; comment = "Great activity!" }
    if ($r.Code -eq 200 -and $r.Data.id) { Write-TestResult "Submit feedback" "PASS" "" }
    else { Write-TestResult "Submit feedback" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Duplicate feedback rejected
    $r = Invoke-Api -Method POST -Path "/api/activities/$fbActId/feedback" -Token $stuTok -Body @{ rating = 4; comment = "Again" }
    if ($r.Code -ne 200) { Write-TestResult "Duplicate feedback rejected" "PASS" "" }
    else { Write-TestResult "Duplicate feedback rejected" "FAIL" "Should reject duplicate" }

    # List feedback (public)
    $r = Invoke-Api -Method GET -Path "/api/activities/$fbActId/feedback"
    if ($r.Code -eq 200 -and $r.Data.Count -ge 1) { Write-TestResult "List activity feedback (public)" "PASS" "" }
    else { Write-TestResult "List activity feedback (public)" "FAIL" "code=$($r.Code)" }

    # Feedback stats (public)
    $r = Invoke-Api -Method GET -Path "/api/activities/$fbActId/feedback/stats"
    if ($r.Code -eq 200 -and $r.Data.avgRating -gt 0) { Write-TestResult "Feedback stats" "PASS" "avg=$($r.Data.avgRating)" }
    else { Write-TestResult "Feedback stats" "FAIL" "code=$($r.Code)" }

    # Non-registered user feedback rejected
    $r = Invoke-Api -Method POST -Path "/api/activities/$fbActId/feedback" -Token $orgTok -Body @{ rating = 3; comment = "No reg" }
    if ($r.Code -ne 200) { Write-TestResult "Non-registered user feedback rejected" "PASS" "" }
    else { Write-TestResult "Non-registered user feedback rejected" "FAIL" "Should reject" }
}

# ==================== Phase 5: Stats Tests ====================
function Test-Stats {
    Write-Host "`n=== Suite: Statistics Dashboard ===" -ForegroundColor Magenta
    $admTok = $script:Tokens["ADMIN"]
    $orgTok = $script:Tokens["ORGANIZER"]
    $stuTok = $script:Tokens["STUDENT"]

    # Admin dashboard
    $r = Invoke-Api -Method GET -Path "/api/stats/admin/dashboard" -Token $admTok
    if ($r.Code -eq 200 -and $null -ne $r.Data.totalUsers) { Write-TestResult "Admin dashboard" "PASS" "users=$($r.Data.totalUsers) activities=$($r.Data.totalActivities)" }
    else { Write-TestResult "Admin dashboard" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Admin dashboard has required fields
    if ($r.Code -eq 200) {
        $missing = @()
        if ($null -eq $r.Data.totalUsers) { $missing += "totalUsers" }
        if ($null -eq $r.Data.totalActivities) { $missing += "totalActivities" }
        if ($null -eq $r.Data.activityCountByStatus) { $missing += "activityCountByStatus" }
        if ($null -eq $r.Data.topActivities) { $missing += "topActivities" }
        if ($missing.Count -eq 0) { Write-TestResult "Admin dashboard has required fields" "PASS" "" }
        else { Write-TestResult "Admin dashboard has required fields" "FAIL" "Missing: $($missing -join ', ')" }
    } else { Write-TestResult "Admin dashboard has required fields" "SKIP" "Dashboard failed" }

    # Non-admin rejected
    $r = Invoke-Api -Method GET -Path "/api/stats/admin/dashboard" -Token $stuTok
    if ($r.Code -eq 403) { Write-TestResult "Non-admin dashboard rejected (403)" "PASS" "" }
    else { Write-TestResult "Non-admin dashboard rejected (403)" "FAIL" "Expected 403, got $($r.Code)" }

    # Organizer dashboard
    $r = Invoke-Api -Method GET -Path "/api/stats/organizer/dashboard" -Token $orgTok
    if ($r.Code -eq 200 -and $null -ne $r.Data.totalActivities) { Write-TestResult "Organizer dashboard" "PASS" "activities=$($r.Data.totalActivities)" }
    else { Write-TestResult "Organizer dashboard" "FAIL" "code=$($r.Code) msg=$($r.Message)" }

    # Non-organizer rejected
    $r = Invoke-Api -Method GET -Path "/api/stats/organizer/dashboard" -Token $stuTok
    if ($r.Code -eq 403) { Write-TestResult "Non-organizer dashboard rejected (403)" "PASS" "" }
    else { Write-TestResult "Non-organizer dashboard rejected (403)" "FAIL" "Expected 403, got $($r.Code)" }

    # Activity stats (use any existing activity)
    if ($script:TestActivityId) {
        $r = Invoke-Api -Method GET -Path "/api/stats/activity/$($script:TestActivityId)" -Token $orgTok
        if ($r.Code -eq 200 -and $null -ne $r.Data.registrationCount) { Write-TestResult "Single activity stats" "PASS" "" }
        else { Write-TestResult "Single activity stats" "FAIL" "code=$($r.Code)" }
    } else { Write-TestResult "Single activity stats" "SKIP" "No test activity" }
}

# ==================== Phase 5: Export Tests ====================
function Test-Export {
    Write-Host "`n=== Suite: Data Export ===" -ForegroundColor Magenta
    $orgTok = $script:Tokens["ORGANIZER"]
    $stuTok = $script:Tokens["STUDENT"]

    if ($script:TestRegActivityId) {
        # Organizer exports CSV (raw request, not JSON)
        try {
            $resp = Invoke-WebRequest -Uri "$BaseUrl/api/export/activities/$($script:TestRegActivityId)/registrations" -Method GET -Headers @{ Authorization = "Bearer $orgTok" } -UseBasicParsing -ErrorAction Stop
            if ($resp.StatusCode -eq 200 -and $resp.Headers["Content-Type"] -match "text/csv") { Write-TestResult "Export registration CSV (organizer)" "PASS" "" }
            else { Write-TestResult "Export registration CSV (organizer)" "FAIL" "status=$($resp.StatusCode) ct=$($resp.Headers['Content-Type'])" }
        } catch {
            $sc = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
            Write-TestResult "Export registration CSV (organizer)" "FAIL" "status=$sc err=$($_.Exception.Message)"
        }

        # Non-creator export rejected
        $r = Invoke-Api -Method GET -Path "/api/export/activities/$($script:TestRegActivityId)/registrations" -Token $stuTok
        if ($r.HttpStatus -eq 403) { Write-TestResult "Non-creator export rejected (403)" "PASS" "" }
        else { Write-TestResult "Non-creator export rejected (403)" "FAIL" "Expected 403, got $($r.HttpStatus)" }
    } else {
        Write-TestResult "Export registration CSV (organizer)" "SKIP" "No test activity"
        Write-TestResult "Non-creator export rejected (403)" "SKIP" "No test activity"
    }
}

# ==================== Report ====================
function Show-Report {
    $total = $script:PassCount + $script:FailCount + $script:SkipCount
    $tested = $script:PassCount + $script:FailCount
    $pct = if ($tested -gt 0) { [math]::Round(($script:PassCount / $tested) * 100, 1) } else { 0 }

    Write-Host "`n============================================" -ForegroundColor White
    Write-Host "  CampusHub API Test Report (Phase $Phase)" -ForegroundColor White
    Write-Host "============================================" -ForegroundColor White
    Write-Host "  PASS : $($script:PassCount)" -ForegroundColor Green
    Write-Host "  FAIL : $($script:FailCount)" -ForegroundColor $(if ($script:FailCount -gt 0) { "Red" } else { "Green" })
    Write-Host "  SKIP : $($script:SkipCount)" -ForegroundColor Yellow
    Write-Host "  RATE : ${pct}%" -ForegroundColor $(if ($pct -eq 100) { "Green" } elseif ($pct -ge 80) { "Yellow" } else { "Red" })
    Write-Host "============================================" -ForegroundColor White

    if ($script:FailCount -gt 0) {
        Write-Host "`n  FAILED TESTS:" -ForegroundColor Red
        $script:Results | Where-Object { $_.Status -eq "FAIL" } | ForEach-Object {
            Write-Host "    - $($_.Name): $($_.Detail)" -ForegroundColor Red
        }
    }

    $report = @{
        phase    = $Phase
        pass     = $script:PassCount
        fail     = $script:FailCount
        skip     = $script:SkipCount
        rate     = $pct
        failures = @($script:Results | Where-Object { $_.Status -eq "FAIL" } | ForEach-Object { @{ name = $_.Name; detail = $_.Detail } })
    }
    $jsonReport = $report | ConvertTo-Json -Depth 5 -Compress
    Write-Host "`n::TEST_REPORT_JSON::$jsonReport" -ForegroundColor DarkGray
}

# ==================== Main ====================
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "  CampusHub Automated API Tester v2.0" -ForegroundColor Cyan
Write-Host "  Phase: $Phase | Suite: $Suite" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# Step 1: Compile
if (-not (Step-Compile)) { Write-Err "Aborting: compile failed"; exit 2 }

# Step 2: Server
if (-not (Step-Server)) { Write-Err "Aborting: server not reachable"; exit 2 }

# Step 3: Seed Data
if (-not (Step-SeedData)) { Write-Err "Aborting: seed data failed"; exit 2 }

# Step 4: Acquire Tokens
Step-InitTokens

# Step 5: Run Tests
if ($Phase -ge 1) {
    if ($Suite -eq "All" -or $Suite -eq "Auth")    { Test-Auth }
    if ($Suite -eq "All" -or $Suite -eq "Profile") { Test-Profile }
    if ($Suite -eq "All" -or $Suite -eq "Admin")   { Test-AdminUser }
}
if ($Phase -ge 2) {
    if ($Suite -eq "All" -or $Suite -eq "ResetPwd")  { Test-ResetPassword }
    if ($Suite -eq "All" -or $Suite -eq "Category")  { Test-Category }
    if ($Suite -eq "All" -or $Suite -eq "Activity")  { Test-Activity }
    if ($Suite -eq "All" -or $Suite -eq "Audit")     { Test-AdminAudit }
}
if ($Phase -ge 3) {
    if ($Suite -eq "All" -or $Suite -eq "Registration") { Test-Registration }
    if ($Suite -eq "All" -or $Suite -eq "Checkin")      { Test-Checkin }
}
if ($Phase -ge 4) {
    if ($Suite -eq "All" -or $Suite -eq "Announcement")  { Test-Announcement }
    if ($Suite -eq "All" -or $Suite -eq "Notification")  { Test-Notification }
    if ($Suite -eq "All" -or $Suite -eq "Feedback")      { Test-Feedback }
}
if ($Phase -ge 5) {
    if ($Suite -eq "All" -or $Suite -eq "Stats")   { Test-Stats }
    if ($Suite -eq "All" -or $Suite -eq "Export")  { Test-Export }
}

# Step 6: Report
Show-Report

if ($script:FailCount -gt 0) { exit 1 } else { exit 0 }
