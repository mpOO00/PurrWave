param(
    [string]$JavaHome = $env:JAVA_HOME,
    [switch]$SkipTests
)
$ErrorActionPreference = 'Stop'
$projectDirectory = Split-Path -Parent $PSScriptRoot
# The JDK only runs Gradle: the app is a GraalVM native executable (downloaded by the Nucleus plugin), built with
# the Visual Studio C++ tools.
if (-not $JavaHome -or -not (Test-Path -LiteralPath (Join-Path $JavaHome 'bin\java.exe'))) {
    throw 'Pass a JDK 21+ directory with -JavaHome, or set JAVA_HOME.'
}
$previousJavaHome = $env:JAVA_HOME
$env:JAVA_HOME = $JavaHome
Push-Location -LiteralPath $projectDirectory
try {
    $buildTasks = @('packageGraalvmExe', 'zipWindowsPortable')
    if (-not $SkipTests) { $buildTasks = @('headlessTest') + $buildTasks }
    & .\gradlew.bat @buildTasks -PdesktopOnly=true --no-daemon --max-workers=2 --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Desktop build failed with code $LASTEXITCODE" }
    $version = [regex]::Match((Get-Content build.gradle.kts -Raw), '(?m)^version = "([^"]+)"').Groups[1].Value
    $release = Join-Path $projectDirectory 'release'
    $exeDirectory = Join-Path $projectDirectory "build/compose/binaries/$version/main/graalvm-exe"
    $installer = Get-ChildItem -LiteralPath $exeDirectory -Filter "*-$version-win-x64.exe" -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($installer) {
        $setup = Join-Path $release "PurrWave-$version-Setup.exe"
        Copy-Item -LiteralPath $installer.FullName -Destination $setup -Force
    } else {
        Write-Warning "Windows Setup installer for $version was not found; only the portable ZIP was produced."
    }
    $artifacts = Get-ChildItem -LiteralPath $release -File | Where-Object {
        $_.Name -like '*-Windows-Portable-x64.zip' -or $_.Name -like 'PurrWave-*-Setup.exe'
    }
    foreach ($artifact in $artifacts) {
        $checksum = (Get-FileHash -LiteralPath $artifact.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        Set-Content -LiteralPath ($artifact.FullName + '.sha256') -Value "$checksum  $($artifact.Name)" -Encoding ascii
    }
    Write-Output "Built PurrWave $version: portable ZIP and Windows Setup installer in release/. Nothing was installed or launched."
} finally {
    Pop-Location
    $env:JAVA_HOME = $previousJavaHome
}
