Set-Location $PSScriptRoot
if (Test-Path logs\pids.txt) {
    Get-Content logs\pids.txt | ForEach-Object {
        Get-Process -Id $_ -ErrorAction SilentlyContinue |
            Where-Object ProcessName -eq 'java' | Stop-Process -Force
    }
    Remove-Item logs\pids.txt
}
