try {
    $ErrorActionPreference = 'Stop'
    Set-Location $PSScriptRoot
    Get-Content .env | Where-Object { $_ -match '^\s*[^#\s][^=]*=' } | ForEach-Object {
        $name, $value = $_ -split '=', 2
        Set-Item "env:$($name.Trim())" $value.Trim()
    }
    $env:SPRING_PROFILES_ACTIVE = 'dev'
    $env:SERVER_ADDRESS = '127.0.0.1'
    docker compose -f compose.dev.yml up -d --wait
    if ($LASTEXITCODE -ne 0) { throw 'Database did not start' }
    & .\stop-dev.ps1
    New-Item -ItemType Directory -Force logs | Out-Null
    $services = [ordered]@{ 'config-server' = 8888; 'discovery-server' = 8761; 'auth-service' = 8081; 'hotel-service' = 8082; 'booking-service' = 8083; 'ai-service' = 8084; 'api-gateway' = 8080 }
    foreach ($name in $services.Keys) {
        Write-Host "Starting $name ..."
        $jar = (Get-ChildItem "$name\target\*.jar" | Select-Object -First 1).FullName
        $p = Start-Process java -ArgumentList '-Xmx256m', '-jar', "`"$jar`"" -PassThru -WindowStyle Hidden `
            -RedirectStandardOutput "logs\$name.log" -RedirectStandardError "logs\$name.err.log"
        Add-Content logs\pids.txt $p.Id
        $up = $false
        for ($i = 0; $i -lt 60 -and -not $up -and -not $p.HasExited; $i++) {
            Start-Sleep 3
            try { $up = (Invoke-RestMethod "http://127.0.0.1:$($services[$name])/actuator/health").status -eq 'UP' } catch { }
        }
        if (-not $up) {
            Get-Content "logs\$name.log" -Tail 60
            throw "$name did not become healthy. See logs\$name.log"
        }
        if ($name -eq 'config-server') {
            $cfg = Invoke-RestMethod http://127.0.0.1:8888/hotel-service/dev
            if ($cfg.propertySources.Count -eq 0) { throw 'Config Server returned no configuration' }
        }
    }
    Write-Host 'All services are UP' -ForegroundColor Green
} catch {
    Write-Host $_ -ForegroundColor Red
    exit 1
}
