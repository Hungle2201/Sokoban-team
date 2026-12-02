$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$javac = Get-Command javac -ErrorAction SilentlyContinue
$jar = Get-Command jar -ErrorAction SilentlyContinue
if (-not $javac -or -not $jar) {
    throw 'Install JDK 21 and add its bin directory to PATH.'
}

$work = Join-Path ([System.IO.Path]::GetTempPath()) ('sokoban-build-' + [guid]::NewGuid())
$classes = Join-Path $work 'classes'
$jarPath = Join-Path $work 'Sokoban.jar'
try {
    New-Item -ItemType Directory -Path $classes | Out-Null
    $sources = @(Get-ChildItem -Path 'src' -Recurse -Filter '*.java' -File | ForEach-Object { $_.FullName })
    & $javac.Source --release 21 -encoding UTF-8 -d $classes @sources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }

    & $jar.Source --create --file $jarPath --main-class Sokoban -C $classes . -C rsc .
    if ($LASTEXITCODE -ne 0) { throw 'Could not package the application.' }
    Copy-Item -LiteralPath $jarPath -Destination 'Sokoban.jar' -Force
    Write-Host 'Built Sokoban.jar. Run it with java -jar .\Sokoban.jar'
}
finally {
    if (Test-Path -LiteralPath $work) {
        Remove-Item -LiteralPath $work -Recurse -Force
    }
}
