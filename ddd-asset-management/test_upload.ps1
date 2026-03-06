# test_upload.ps1
# Automated test script for file upload process
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$baseUrl = "http://localhost:8981"
$userId = "user_test_001"
$fileName = "test_file.txt"
$fileContent = "Hello World, this is a test file content for upload testing."
$filePath = ".\$fileName"

# 1. Create test file
$absoluteFilePath = Resolve-Path $filePath -ErrorAction SilentlyContinue
if ($null -eq $absoluteFilePath) {
    $fileContent | Out-File -FilePath $filePath -Encoding utf8
    $absoluteFilePath = Resolve-Path $filePath
}
$fileBytes = [System.IO.File]::ReadAllBytes($absoluteFilePath)
$totalSize = $fileBytes.Length
$chunkSize = 1024 * 1024 * 5 # 5MB
$identifier = "md5_test_" + (Get-Date -Format "yyyyMMddHHmmss") # Simulate MD5

Write-Host "=== 1. Init Upload Task ==="
$initBody = @{
    userId = $userId
    identifier = $identifier
    totalSize = $totalSize
    chunkSize = $chunkSize
    fileName = $fileName
} | ConvertTo-Json

try {
    $initResponse = Invoke-RestMethod -Method Post -Uri "$baseUrl/file/upload/init" -Body $initBody -ContentType "application/json"
    Write-Host "Response: $($initResponse | ConvertTo-Json -Depth 2)"
    
    if (-not $initResponse.success) {
        Write-Error "Init failed: $($initResponse.message)"
        exit
    }
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) {
        $reader = New-Object System.IO.StreamReader($stream)
        $msg = $reader.ReadToEnd()
        Write-Error "Init failed: $msg"
    } else {
        Write-Error "Init failed: $_"
    }
    exit
}

$taskId = $initResponse.data.taskRecord.id
if ([string]::IsNullOrWhiteSpace($taskId)) {
    Write-Error "Init returned empty taskId"
    exit
}

Write-Host "`n=== 2. Get Multipart Upload URL (Part 1) ==="
$partNumber = 1
try {
    $urlResponse = Invoke-RestMethod -Method Get -Uri "$baseUrl/file/upload/presign/$userId/$identifier/$partNumber"
    Write-Host "Response Code: $($urlResponse.success)"
    
    if (-not $urlResponse.success) {
        Write-Error "Get upload URL failed: $($urlResponse.message)"
        exit
    }
    
    $uploadUrl = $urlResponse.data
    Write-Host "Upload URL: $uploadUrl"
} catch {
    Write-Error "Request failed: $_"
    exit
}

Write-Host "`n=== 3. Upload File Part to MinIO ==="
try {
    # MinIO PUT Request
    $uploadResponse = Invoke-WebRequest -Method Put -Uri $uploadUrl -Body $fileBytes -ContentType "application/octet-stream"
    Write-Host "Upload Status: $($uploadResponse.StatusCode)"
} catch {
    Write-Error "Upload part failed: $_"
    exit
}

Write-Host "`n=== 4. Merge File ==="
Write-Host "Debug: userId=$userId"
Write-Host "Debug: identifier=$identifier"
$mergeUri = "${baseUrl}/file/upload/complete/${userId}/${identifier}?isPublic=false"
Write-Host "Debug: Merge URI: $mergeUri"

try {
    $mergeResponse = Invoke-RestMethod -Method Post -Uri $mergeUri
    Write-Host "Response: $($mergeResponse | ConvertTo-Json)"
    
    if ($mergeResponse.success) {
        Write-Host "SUCCESS: File upload process test passed! fileId=$($mergeResponse.data)"
    } else {
        Write-Error "Merge failed: $($mergeResponse.message)"
    }
} catch {
    Write-Error "Merge request failed: $_"
    exit
}

# Clean up test file
Remove-Item $filePath
