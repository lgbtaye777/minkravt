param(
    [ValidateSet("watch", "convert")]
    [string]$Mode = "watch",

    [string]$InputPathOrCode = "",

    [string]$Label = "spark",

    [int]$PollSeconds = 2,

    [switch]$Once
)

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$WorkshopRoot = (Resolve-Path (Join-Path $ScriptDir "..\..\..")).Path
$GameDir = "C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\Optimized fps(1)\minecraft"
$Spark2JsonDir = Join-Path $WorkshopRoot "_work\tools\spark2json"
$Spark2JsonCli = Join-Path $Spark2JsonDir "src\cli.js"
$OutRoot = Join-Path $WorkshopRoot "_work\profiles\spark"
$RawDir = Join-Path $OutRoot "raw"
$JsonDir = Join-Path $OutRoot "json"
$LogDir = Join-Path $OutRoot "logs"
$InboxDir = Join-Path $OutRoot "incoming"
$StateFile = Join-Path $OutRoot "processed_keys.txt"

foreach ($dir in @($OutRoot, $RawDir, $JsonDir, $LogDir, $InboxDir)) {
    if (-not (Test-Path -LiteralPath $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
}

if (-not (Test-Path -LiteralPath $Spark2JsonCli)) {
    throw "spark2json CLI not found: $Spark2JsonCli"
}

$Processed = @{}
if (Test-Path -LiteralPath $StateFile) {
    Get-Content -LiteralPath $StateFile -Encoding UTF8 | ForEach-Object {
        if ($_.Trim().Length -gt 0) {
            $Processed[$_.Trim()] = $true
        }
    }
}

function Write-BridgeLog {
    param([string]$Message)
    $stamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $line = "[$stamp] $Message"
    Write-Host $line
    Add-Content -LiteralPath (Join-Path $LogDir "spark-profile-bridge.log") -Value $line -Encoding UTF8
}

function Add-ProcessedKey {
    param([string]$Key)
    if (-not $Processed.ContainsKey($Key)) {
        $Processed[$Key] = $true
        Add-Content -LiteralPath $StateFile -Value $Key -Encoding UTF8
    }
}

function Convert-ToSafeName {
    param([string]$Value)
    $safe = $Value -replace '[^\w\.-]+', '_'
    $safe = $safe.Trim("_")
    if ($safe.Length -eq 0) {
        return "spark"
    }
    if ($safe.Length -gt 96) {
        return $safe.Substring(0, 96)
    }
    return $safe
}

function Get-SparkCode {
    param([string]$Value)
    $trimmed = $Value.Trim()
    if ($trimmed -match 'spark\.lucko\.me/([A-Za-z0-9_-]{6,})(?:[/?#]|$)') {
        return $Matches[1]
    }
    if ($trimmed -match '^https?://') {
        throw "Not a spark.lucko.me URL: $trimmed"
    }
    if ($trimmed.Length -lt 6) {
        throw "Spark code is too short: $trimmed"
    }
    return $trimmed
}

function Test-JsonFile {
    param([string]$Path)
    & node -e "JSON.parse(require('fs').readFileSync(process.argv[1], 'utf8'))" $Path 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw "JSON validation failed: $Path"
    }
}

function ConvertTo-ProcessArgument {
    param([string]$Value)
    if ($Value.Length -eq 0) {
        return '""'
    }
    return '"' + ($Value -replace '"', '\"') + '"'
}

function Invoke-NodeToFile {
    param(
        [string]$ScriptPath,
        [string]$InputValue,
        [string]$StdoutPath,
        [string]$StderrPath
    )

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = "node"
    $psi.Arguments = @((ConvertTo-ProcessArgument $ScriptPath), (ConvertTo-ProcessArgument $InputValue)) -join " "
    $psi.WorkingDirectory = $Spark2JsonDir
    $psi.UseShellExecute = $false
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.CreateNoWindow = $true

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $psi

    $stdout = [System.IO.File]::Open($StdoutPath, [System.IO.FileMode]::Create, [System.IO.FileAccess]::Write, [System.IO.FileShare]::Read)
    $stderr = [System.IO.File]::Open($StderrPath, [System.IO.FileMode]::Create, [System.IO.FileAccess]::Write, [System.IO.FileShare]::Read)
    try {
        [void]$process.Start()
        $stdoutTask = $process.StandardOutput.BaseStream.CopyToAsync($stdout)
        $stderrTask = $process.StandardError.BaseStream.CopyToAsync($stderr)
        $process.WaitForExit()
        [void]$stdoutTask.GetAwaiter().GetResult()
        [void]$stderrTask.GetAwaiter().GetResult()

        if ($process.ExitCode -ne 0) {
            throw "spark2json exited with code $($process.ExitCode). See $StderrPath"
        }
    } finally {
        $stdout.Dispose()
        $stderr.Dispose()
        $process.Dispose()
    }
}

function Invoke-Spark2Json {
    param(
        [string]$InputValue,
        [string]$BaseName,
        [string]$SourceType,
        [string]$SourcePath = ""
    )

    $safeBase = Convert-ToSafeName $BaseName
    $jsonOut = Join-Path $JsonDir "$safeBase.json"
    $metaOut = Join-Path $JsonDir "$safeBase.meta.json"
    $errOut = Join-Path $LogDir "$safeBase.stderr.txt"

    Write-BridgeLog "Converting $SourceType -> $jsonOut"
    Invoke-NodeToFile -ScriptPath $Spark2JsonCli -InputValue $InputValue -StdoutPath $jsonOut -StderrPath $errOut
    Test-JsonFile $jsonOut

    $meta = [ordered]@{
        created_at = (Get-Date).ToString("o")
        source_type = $SourceType
        source = $InputValue
        source_path = $SourcePath
        json = $jsonOut
        spark2json_commit = (git -C $Spark2JsonDir rev-parse --short HEAD)
    }
    $meta | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath $metaOut -Encoding UTF8
    Copy-Item -LiteralPath $jsonOut -Destination (Join-Path $JsonDir "latest.json") -Force
    Copy-Item -LiteralPath $metaOut -Destination (Join-Path $JsonDir "latest.meta.json") -Force
    Write-BridgeLog "Ready: $jsonOut"
}

function Convert-SparkFile {
    param([System.IO.FileInfo]$File)

    $ageSeconds = ((Get-Date).ToUniversalTime() - $File.LastWriteTimeUtc).TotalSeconds
    if ($ageSeconds -lt 3) {
        return
    }

    $key = "file|$($File.FullName)|$($File.Length)|$($File.LastWriteTimeUtc.Ticks)"
    if ($Processed.ContainsKey($key)) {
        return
    }

    $stamp = Get-Date -Format "yyyyMMdd-HHmmss"
    $base = Convert-ToSafeName "$stamp`_$Label`_$($File.BaseName)"
    $rawOut = Join-Path $RawDir "$base$($File.Extension)"

    Copy-Item -LiteralPath $File.FullName -Destination $rawOut -Force
    try {
        Invoke-Spark2Json -InputValue $rawOut -BaseName $base -SourceType "local-file" -SourcePath $File.FullName
        Add-ProcessedKey $key
    } catch {
        Add-ProcessedKey $key
        throw
    }
}

function Convert-SparkLink {
    param([string]$UrlOrCode)

    $code = Get-SparkCode $UrlOrCode
    $key = "link|$code"
    if ($Processed.ContainsKey($key)) {
        return
    }

    $stamp = Get-Date -Format "yyyyMMdd-HHmmss"
    $base = Convert-ToSafeName "$stamp`_$Label`_link_$code"
    try {
        Invoke-Spark2Json -InputValue $code -BaseName $base -SourceType "spark-link" -SourcePath $UrlOrCode
        Add-ProcessedKey $key
    } catch {
        Add-ProcessedKey $key
        throw
    }
}

function Get-CandidateProfileFiles {
    $candidateDirs = @(
        $InboxDir,
        $GameDir,
        (Join-Path $GameDir "spark"),
        (Join-Path $GameDir "spark\profiles"),
        (Join-Path $GameDir "spark\heap"),
        (Join-Path $GameDir "config\spark"),
        (Join-Path $GameDir "config\spark\profiles"),
        (Join-Path $GameDir "config\spark\heap"),
        (Join-Path $GameDir "logs")
    ) | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -Unique

    foreach ($dir in $candidateDirs) {
        Get-ChildItem -LiteralPath $dir -File -Filter "*.sparkprofile" -ErrorAction SilentlyContinue
        Get-ChildItem -LiteralPath $dir -File -Filter "*.sparkheap" -ErrorAction SilentlyContinue

        if ($dir -like "*\spark*" -or $dir -eq $InboxDir) {
            Get-ChildItem -LiteralPath $dir -Recurse -File -Filter "*.sparkprofile" -ErrorAction SilentlyContinue
            Get-ChildItem -LiteralPath $dir -Recurse -File -Filter "*.sparkheap" -ErrorAction SilentlyContinue
        }
    }
}

function Get-SparkLinksFromLatestLog {
    $logPath = Join-Path $GameDir "logs\latest.log"
    if (-not (Test-Path -LiteralPath $logPath)) {
        return @()
    }

    $text = Get-Content -LiteralPath $logPath -Raw -Encoding UTF8 -ErrorAction SilentlyContinue
    if (-not $text) {
        return @()
    }

    $matches = [regex]::Matches($text, 'https?://spark\.lucko\.me/[A-Za-z0-9_-]{6,}(?:[/?#][^\s\]]*)?')
    $matches | ForEach-Object { $_.Value } | Select-Object -Unique
}

function Watch-SparkOutputs {
    Write-BridgeLog "Watching Spark outputs."
    Write-BridgeLog "Drop manual .sparkprofile/.sparkheap files into: $InboxDir"
    Write-BridgeLog "JSON output: $JsonDir"

    while ($true) {
        try {
            Get-CandidateProfileFiles | Sort-Object LastWriteTimeUtc | ForEach-Object {
                Convert-SparkFile $_
            }

            Get-SparkLinksFromLatestLog | ForEach-Object {
                Convert-SparkLink $_
            }
        } catch {
            Write-BridgeLog "ERROR: $($_.Exception.Message)"
        }

        if ($Once) {
            break
        }
        Start-Sleep -Seconds $PollSeconds
    }
}

if ($Mode -eq "convert") {
    if ($InputPathOrCode.Trim().Length -eq 0) {
        throw "Use -Mode convert -InputPathOrCode <spark link/code/path>"
    }

    if (Test-Path -LiteralPath $InputPathOrCode) {
        Convert-SparkFile (Get-Item -LiteralPath $InputPathOrCode)
    } else {
        Convert-SparkLink $InputPathOrCode
    }
} else {
    Watch-SparkOutputs
}
