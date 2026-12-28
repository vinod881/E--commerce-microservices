$services = @(
    "eureka-server",
    "api-gateway",
    "user-service",
    "product-service",
    "order-service",
    "payment-service",
    "notification-service",
    "address-service",
    "coupon-service",
    "checkout-service",
    "audit-service",
    "analytics-service"
)

foreach ($svc in $services) {
    Write-Host "==========================================" -ForegroundColor Cyan
    Write-Host "Building $svc..." -ForegroundColor Yellow
    Write-Host "==========================================" -ForegroundColor Cyan
    
    $pomPath = "$svc\pom.xml"
    if (Test-Path $pomPath) {
        $proc = Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "mvnw.cmd", "-f", $pomPath, "package", "-DskipTests" -NoNewWindow -Wait -PassThru
        if ($proc.ExitCode -ne 0) {
            Write-Host "Failed to build $svc! Exit code: $($proc.ExitCode)" -ForegroundColor Red
            exit $proc.ExitCode
        }
        Write-Host "$svc packaged successfully!" -ForegroundColor Green
    } else {
        Write-Host "Warning: $pomPath not found!" -ForegroundColor Red
    }
}

Write-Host "All services built successfully!" -ForegroundColor Green
