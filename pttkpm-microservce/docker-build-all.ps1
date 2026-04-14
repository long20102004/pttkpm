param(
  [string]$Tag = "latest",
  [string]$Prefix = "pttkpm"
)

$ErrorActionPreference = "Stop"

# Ensure BuildKit (needed for Maven cache mount)
$env:DOCKER_BUILDKIT = "1"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$services = @(
  @{ Name = "api-gateway";       Dockerfile = "api-gateway/Dockerfile" },
  @{ Name = "customer-service";  Dockerfile = "customer-service/Dockerfile" },
  @{ Name = "booking-service";   Dockerfile = "booking-service/Dockerfile" },
  @{ Name = "room-service";      Dockerfile = "room-service/Dockerfile" },
  @{ Name = "room-asset-service";Dockerfile = "room-asset-service/Dockerfile" },
  @{ Name = "contract-service";  Dockerfile = "contract-service/Dockerfile" },
  @{ Name = "deposit-service";   Dockerfile = "deposit-service/Dockerfile" },
  @{ Name = "payment-service";   Dockerfile = "payment-service/Dockerfile" },
  @{ Name = "hotel-demo-ui";     Dockerfile = "hotel-demo-ui-node/Dockerfile" }
)

Write-Host "Building $($services.Count) images with Prefix=$Prefix Tag=$Tag" -ForegroundColor Cyan
Write-Host "Workspace: $root" -ForegroundColor DarkGray

foreach ($s in $services) {
  $name = $s.Name
  $dockerfile = $s.Dockerfile
  $image = "$Prefix/$name`:$Tag"

  Write-Host ""
  Write-Host "==> $image" -ForegroundColor Green
  docker build -f $dockerfile -t $image .
}

Write-Host ""
Write-Host "Done. Images:" -ForegroundColor Cyan
docker images "$Prefix/*" | Out-Host

