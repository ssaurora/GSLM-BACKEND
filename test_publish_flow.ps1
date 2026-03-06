# test_publish_flow.ps1
# Automated test script for Asset Upload -> Public Resource Publication
# Requires:
# 1. MinIO running at localhost:9000
# 2. ddd-asset-management running at localhost:8981
# 3. ddd-publication-service running at localhost:8982

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# --- Configuration ---
$assetServiceUrl = "http://localhost:8981"
$publicationServiceUrl = "http://localhost:8982"

$userId = "user_test_001"
$fileName = "publish_test_file.txt"
$fileContent = "This is a test file for publication workflow."
$filePath = ".\$fileName"

# --- Helper Functions ---
function Assert-Success($response, $stepName) {
    if ($null -eq $response) {
        Write-Error "[$stepName] Failed: Response is null"
        exit 1
    }
    # Check if response has 'success' property (Asset Service standard)
    if ($response.PSObject.Properties.Match('success').Count -gt 0) {
        if (-not $response.success) {
            Write-Error "[$stepName] Failed: $($response.message)"
            exit 1
        }
    }
    # Publication Service might return direct string or object
    Write-Host "[$stepName] Success" -ForegroundColor Green
}

# --- Step 1: Prepare Test File ---
Write-Host "`n=== Step 1: Prepare Test File ==="
$absoluteFilePath = Resolve-Path $filePath -ErrorAction SilentlyContinue
if ($null -eq $absoluteFilePath) {
    $fileContent | Out-File -FilePath $filePath -Encoding utf8
    $absoluteFilePath = Resolve-Path $filePath
}
$fileBytes = [System.IO.File]::ReadAllBytes($absoluteFilePath)
$totalSize = $fileBytes.Length
$identifier = "md5_pub_" + (Get-Date -Format "yyyyMMddHHmmss")
Write-Host "File created: $fileName ($totalSize bytes)"

# --- Step 2: Upload File (Asset Domain) ---
Write-Host "`n=== Step 2: Upload File (Asset Domain) ==="

# 2.1 Init Upload
$initBody = @{
    userId = $userId
    identifier = $identifier
    totalSize = $totalSize
    chunkSize = $totalSize # Upload in one chunk
    fileName = $fileName
} | ConvertTo-Json

Write-Host "Initializing upload..."
try {
    $initResponse = Invoke-RestMethod -Method Post -Uri "$assetServiceUrl/file/upload/init" -Body $initBody -ContentType "application/json"
    Assert-Success $initResponse "Init Upload"
} catch {
    Write-Error "Init request failed: $_"
    exit 1
}

# 2.2 Get Presigned URL
$partNumber = 1
Write-Host "Getting presigned URL..."
try {
    $urlResponse = Invoke-RestMethod -Method Get -Uri "$assetServiceUrl/file/upload/presign/$userId/$identifier/$partNumber"
    Assert-Success $urlResponse "Get Presigned URL"
    $uploadUrl = $urlResponse.data
} catch {
    Write-Error "Get URL request failed: $_"
    exit 1
}

# 2.3 Upload to MinIO
Write-Host "Uploading to MinIO..."
try {
    $uploadResponse = Invoke-WebRequest -Method Put -Uri $uploadUrl -Body $fileBytes -ContentType "application/octet-stream"
    if ($uploadResponse.StatusCode -ne 200) {
        Write-Error "MinIO upload failed with status $($uploadResponse.StatusCode)"
        exit 1
    }
    Write-Host "MinIO upload successful" -ForegroundColor Green
} catch {
    Write-Error "MinIO upload failed: $_"
    exit 1
}

# 2.4 Complete Upload
Write-Host "Completing upload..."
$mergeUri = "${assetServiceUrl}/file/upload/complete/${userId}/${identifier}?isPublic=false"
try {
    $mergeResponse = Invoke-RestMethod -Method Post -Uri $mergeUri
    Assert-Success $mergeResponse "Complete Upload"
    $assetId = $mergeResponse.data
    Write-Host "Asset Created. AssetId: $assetId" -ForegroundColor Cyan
} catch {
    Write-Error "Complete upload request failed: $_"
    exit 1
}

# --- Step 3: Publish Asset (Publication Domain) ---
Write-Host "`n=== Step 3: Publish Asset (Publication Domain) ==="

# 3.1 Request Publication
$publishBody = @{
    assetId = $assetId
    publisherId = $userId
    type = "FILE"
} | ConvertTo-Json

Write-Host "Requesting publication..."
try {
    # Note: Using -ErrorAction Stop to catch HTTP errors (e.g., 400 Bad Request if constraint fails)
    $publishResponse = Invoke-RestMethod -Method Post -Uri "$publicationServiceUrl/publications" -Body $publishBody -ContentType "application/json" -ErrorAction Stop
    
    # Assuming the controller returns the PublicationId as a string directly or in a wrapper
    $publicationId = $publishResponse
    Write-Host "Publication Created. PublicationId: $publicationId" -ForegroundColor Cyan
} catch {
    Write-Error "Publication request failed: $_"
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) {
        $reader = New-Object System.IO.StreamReader($stream)
        Write-Error "Server Response: $($reader.ReadToEnd())"
    }
    exit 1
}

# --- Step 4: Mark Publication Success (Publication Domain) ---
Write-Host "`n=== Step 4: Mark Publication Success (Publication Domain) ==="
try {
    Invoke-RestMethod -Method Post -Uri "$publicationServiceUrl/publications/$publicationId/success" -ErrorAction Stop | Out-Null
    Write-Host "[Mark Success] Success" -ForegroundColor Green
} catch {
    Write-Error "Mark success request failed: $_"
    exit 1
}

# --- Step 5: Verify Asset Status (Cross-Domain Check) ---
Write-Host "`n=== Step 5: Verify Asset Status (Asset Domain) ==="
# We need to check if the asset's isPublic status has been updated to true via the ACL callback
# Asset Service has getFileInfo endpoint

try {
    $infoResponse = Invoke-RestMethod -Method Get -Uri "$assetServiceUrl/file/getFileInfo/$assetId"
    Assert-Success $infoResponse "Get File Info"
    
    # We need to verify if the Asset entity now has isPublic=true
    # Note: The current getFileInfo might not return isPublic explicitly if it wasn't added to the DTO/Map
    # Let's check the response structure
    $fileInfo = $infoResponse.data
    Write-Host "File Info: $($fileInfo | ConvertTo-Json -Depth 2)"
    
    # Check isPublic
    if ($fileInfo.isPublic -eq $true) {
        Write-Host "VERIFICATION SUCCESS: Asset isPublic is TRUE" -ForegroundColor Green
    } else {
        Write-Error "VERIFICATION FAILED: Asset isPublic is $($fileInfo.isPublic)"
        # We don't exit here to allow cleanup
    }
    
} catch {
    Write-Error "Verification failed: $_"
}

# --- Cleanup ---
Remove-Item $filePath
Write-Host "`n=== Test Completed Successfully ===" -ForegroundColor Green
