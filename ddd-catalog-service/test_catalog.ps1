# Catalog Service Test Script
$baseUrl = $env:CATALOG_BASE_URL
if (-not $baseUrl) { $baseUrl = "http://localhost:8992/dsc-catalog" }

$userId = $env:CATALOG_USER_ID
if (-not $userId) { $userId = "test_user_001" }
$testCatalogName = "TestFolder_" + (Get-Date -Format "yyyyMMddHHmmss")
$testTaskId = "test_task_001"

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

function Ensure-WorkflowRootCatalogId ($baseUrl, $userId) {
    $getUri = "$baseUrl/getWorkflowModelCatalogId/$userId"
    try {
        $getRes = Invoke-RestMethod -Method Get -Uri $getUri
        if ($getRes.success -and $getRes.data) {
            return [string]$getRes.data
        }
    } catch {
    }

    $createUri = "$baseUrl/createWorkflowModelCatalog/$userId"
    $createRes = Invoke-RestMethod -Method Post -Uri $createUri
    if (-not $createRes.success) {
        throw "createWorkflowModelCatalog failed: $($createRes.message)"
    }

    $getRes2 = Invoke-RestMethod -Method Get -Uri $getUri
    if (-not ($getRes2.success -and $getRes2.data)) {
        throw "getWorkflowModelCatalogId failed: $($getRes2.message)"
    }
    return [string]$getRes2.data
}

$rootCatalogId = Ensure-WorkflowRootCatalogId $baseUrl $userId

# Helper function to print colored messages
function Log-Info ($message) {
    Write-Host "[INFO] $message" -ForegroundColor Cyan
}

function Log-Success ($message) {
    Write-Host "[SUCCESS] $message" -ForegroundColor Green
}

function Log-Error ($message) {
    Write-Host "[ERROR] $message" -ForegroundColor Red
}

# 1. Create a Folder
Log-Info "1. Creating folder '$testCatalogName' under root '$rootCatalogId'..."
$createBody = @{
    parentCatalogId = $rootCatalogId
    catalogName = $testCatalogName
    userId = $userId
    taskId = $testTaskId
} | ConvertTo-Json

try {
    $createResponse = Invoke-RestMethod -Method Post -Uri "$baseUrl" -Body $createBody -ContentType "application/json"
    if ($createResponse.success) {
        $createdCatalogId = $createResponse.data
        Log-Success "Folder created successfully. CatalogId: $createdCatalogId"
    } else {
        Log-Error "Failed to create folder: $($createResponse.message)"
        exit
    }
} catch {
    Log-Error "Create request failed: $_"
    exit
}

# 2. List Children of Root to verify creation
Log-Info "`n2. Listing children of root catalog..."
try {
    $listResponse = Invoke-RestMethod -Method Get -Uri "$baseUrl/getChildren/$rootCatalogId"
    if ($listResponse.success) {
        $children = $listResponse.data
        $found = $children | Where-Object { $_.id -eq $createdCatalogId }
        if ($found) {
            Log-Success "Verified: New folder found in root children list."
        } else {
            Log-Error "New folder NOT found in root children list."
        }
    } else {
        Log-Error "Failed to list children: $($listResponse.message)"
    }
} catch {
    Log-Error "List children request failed: $_"
}

# 3. Get Catalog Tree (Only Folders)
Log-Info "`n3. Getting catalog tree (folders only)..."
try {
    $treeResponse = Invoke-RestMethod -Method Get -Uri "$baseUrl/getOnlyCatalogTree/$rootCatalogId"
    if ($treeResponse.success) {
        Log-Success "Catalog tree retrieved successfully. Root nodes count: $($treeResponse.data.Count)"
    } else {
        Log-Error "Failed to get catalog tree: $($treeResponse.message)"
    }
} catch {
    Log-Error "Get tree request failed: $_"
}

# 4. Get Breadcrumb (pwd)
Log-Info "`n4. Getting breadcrumb path..."
try {
    $pwdResponse = Invoke-RestMethod -Method Get -Uri "$baseUrl/pwd/$createdCatalogId"
    if ($pwdResponse.success) {
        $labels = $pwdResponse.data | ForEach-Object { $_.label }
        Log-Success "Breadcrumb retrieved: $($labels -join ' > ')"
    } else {
        Log-Error "Failed to get breadcrumb: $($pwdResponse.message)"
    }
} catch {
    Log-Error "Get breadcrumb request failed: $_"
}

# 5. Delete the Folder
Log-Info "`n5. Deleting folder '$createdCatalogId'..."
try {
    $deleteResponse = Invoke-RestMethod -Method Delete -Uri "$baseUrl/delete/$createdCatalogId"
    if ($deleteResponse.success) {
        Log-Success "Folder deleted successfully."
    } else {
        Log-Error "Failed to delete folder: $($deleteResponse.message)"
    }
} catch {
    Log-Error "Delete request failed: $_"
}

# 6. Verify Deletion
Log-Info "`n6. Verifying deletion..."
try {
    $listResponseAfter = Invoke-RestMethod -Method Get -Uri "$baseUrl/getChildren/$rootCatalogId"
    if ($listResponseAfter.success) {
        $foundAfter = $listResponseAfter.data | Where-Object { $_.id -eq $createdCatalogId }
        if (-not $foundAfter) {
            Log-Success "Verified: Folder is no longer in the list."
        } else {
            Log-Error "Folder STILL EXISTS in the list!"
        }
    } else {
        Log-Error "Failed to list children after deletion: $($listResponseAfter.message)"
    }
} catch {
    Log-Error "List children verification request failed: $_"
}

Log-Info "`nTest sequence completed."
