param([switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
$file = "$PSScriptRoot/Paths.local.json"
if (!(Test-Path -LiteralPath $file)) { Copy-Item "$PSScriptRoot/Paths.example.json" $file }
$path = (Get-Content -Raw -Encoding UTF8 -LiteralPath $file | ConvertFrom-Json).client
if ([string]::IsNullOrWhiteSpace($path)) { throw "Set client in $file" }
if (![IO.Path]::IsPathRooted($path)) { $path = Join-Path $PSScriptRoot $path }
$client = (Resolve-Path -LiteralPath $path).Path
if (!(Test-Path -LiteralPath "$client/Assets/Game/Scenes/Bootstrap.unity")) { throw "Not a Game1 client: $client" }
if (!$SkipBuild) { & "$PSScriptRoot/Build.ps1" }
Push-Location "$PSScriptRoot/single-boot"
try {
    & java -jar target/single-boot-1.0.jar --generate
    if ($LASTEXITCODE -ne 0) { throw 'Protocol generation failed.' }
    $source = (Resolve-Path 'target/game1-generated/zfoocs').Path
    if (!(Test-Path "$source/ProtocolManager.cs")) { throw 'Missing protocol output.' }
    $out = "$client/Assets/Generated/Protocol"
    New-Item -ItemType Directory -Force -Path $out | Out-Null
    $out = (Resolve-Path -LiteralPath $out).Path
    foreach ($item in Get-ChildItem -LiteralPath $source -Recurse -File -Filter '*.cs') {
        $dest = $out + $item.FullName.Substring($source.Length)
        if ((Test-Path -LiteralPath $dest) -and (Get-FileHash -LiteralPath $dest).Hash -eq (Get-FileHash -LiteralPath $item.FullName).Hash) { continue }
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($dest)) | Out-Null
        Copy-Item -LiteralPath $item.FullName -Destination $dest -Force
    }
    foreach ($old in Get-ChildItem -LiteralPath $out -Filter '*.cs' -Recurse -File) {
        if (!(Test-Path -LiteralPath ($source + $old.FullName.Substring($out.Length)))) { Write-Warning "Extra protocol retained: $($old.Name)" }
    }
    Write-Host "Protocols synchronized to $out"
} finally { Pop-Location }
