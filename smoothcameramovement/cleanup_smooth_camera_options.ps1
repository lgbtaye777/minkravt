param(
    [string]$OptionsPath = ".\options.txt"
)

$resolvedPath = Resolve-Path -LiteralPath $OptionsPath -ErrorAction Stop
$lines = Get-Content -LiteralPath $resolvedPath
$seen = @{}
$output = New-Object System.Collections.Generic.List[string]
$targets = @(
    "key_key.smoothcameramovement.settings",
    "key_key.smoothcameramovement.toggle"
)

foreach ($line in $lines) {
    $name = ($line -split ":", 2)[0]

    if ($targets -contains $name) {
        if ($seen.ContainsKey($name)) {
            continue
        }

        $seen[$name] = $true
    }

    $output.Add($line)
}

Set-Content -LiteralPath $resolvedPath -Value $output -Encoding UTF8
Write-Host "Cleaned Smooth Camera Movement duplicate keybinds in $resolvedPath"
