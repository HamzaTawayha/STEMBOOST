# PowerShell Script to Add Linear Algebra Course to STEMBOOST API
# Usage: .\add-course.ps1 -Email "your-email@example.com" -Password "your-password"

param(
    [Parameter(Mandatory=$true)]
    [string]$Email,
    
    [Parameter(Mandatory=$true)]
    [string]$Password,
    
    [string]$ApiUrl = "http://localhost:8080/api"
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "STEMBOOST - Add Linear Algebra Course" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Login and get JWT token
Write-Host "[1/3] Logging in..." -ForegroundColor Yellow

$loginBody = @{
    email = $Email
    password = $Password
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$ApiUrl/auth/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $loginBody
    
    $token = $loginResponse.token
    Write-Host "✓ Login successful! Token obtained." -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Step 2: Read the course JSON file
Write-Host "[2/3] Reading course data..." -ForegroundColor Yellow

$jsonPath = Join-Path $PSScriptRoot "linear-algebra-course.json"

if (-not (Test-Path $jsonPath)) {
    Write-Host "✗ Error: linear-algebra-course.json not found!" -ForegroundColor Red
    Write-Host "  Expected location: $jsonPath" -ForegroundColor Red
    exit 1
}

$courseJson = Get-Content $jsonPath -Raw
Write-Host "✓ Course data loaded successfully." -ForegroundColor Green
Write-Host ""

# Step 3: Create the learning path
Write-Host "[3/3] Creating learning path..." -ForegroundColor Yellow

try {
    $headers = @{
        "Content-Type" = "application/json"
        "Authorization" = "Bearer $token"
    }
    
    $response = Invoke-RestMethod -Uri "$ApiUrl/learning-paths" `
        -Method POST `
        -Headers $headers `
        -Body $courseJson
    
    Write-Host "✓ Learning path created successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Course Details:" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "ID:          $($response.id)" -ForegroundColor White
    Write-Host "Title:       $($response.title)" -ForegroundColor White
    Write-Host "Difficulty:  $($response.difficultyLevel)" -ForegroundColor White
    Write-Host "Duration:    $($response.estimatedDurationHours) hours ($($response.durationWeeks) weeks)" -ForegroundColor White
    Write-Host "Modules:     $($response.modules.Count)" -ForegroundColor White
    Write-Host "Skills:      $($response.skills.Count)" -ForegroundColor White
    Write-Host ""
    
    # Display modules
    Write-Host "Modules:" -ForegroundColor Cyan
    foreach ($module in $response.modules) {
        Write-Host "  $($module.orderIndex). $($module.title) ($($module.estimatedDurationHours)h)" -ForegroundColor White
    }
    Write-Host ""
    Write-Host "✓ Course successfully added to database!" -ForegroundColor Green
    
} catch {
    Write-Host "✗ Failed to create learning path: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.ErrorDetails.Message) {
        Write-Host "Error details: $($_.ErrorDetails.Message)" -ForegroundColor Red
    }
    
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "1. View all courses: curl -H 'Authorization: Bearer $token' $ApiUrl/learning-paths" -ForegroundColor White
Write-Host "2. View this course: curl -H 'Authorization: Bearer $token' $ApiUrl/learning-paths/$($response.id)" -ForegroundColor White
Write-Host "3. Open the UI at http://localhost:4200/paths" -ForegroundColor White
Write-Host ""
