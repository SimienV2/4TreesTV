$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not $env:JAVA_HOME) {
    $jdkCandidates = @(
        "C:\Program Files\Java\jdk-17",
        "C:\Program Files\Java\jdk-21",
        "C:\Program Files\Eclipse Adoptium\jdk-17*",
        "C:\Program Files\Microsoft\jdk-17*",
        "C:\Users\asen4\AppData\Local\Programs\Microsoft\jdk-17.0.10.7-hotspot"
    )
    foreach ($cand in $jdkCandidates) {
        $found = Get-Item $cand -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($found -and (Test-Path "$($found.FullName)\bin\javac.exe")) {
            $env:JAVA_HOME = $found.FullName
            break
        }
    }
}
if ($env:JAVA_HOME) {
    $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
}

$SDK = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { "$env:LOCALAPPDATA\Android\Sdk" }
$BT = "$SDK\build-tools\34.0.0"
$JAR = "$SDK\platforms\android-34\android.jar"

if (Test-Path "build") { Get-ChildItem -Path "build" | Remove-Item -Recurse -Force }
New-Item -ItemType Directory -Force -Path "build\gen", "build\classes", "build\dex" | Out-Null

# Libraries: downloaded once, and used only if they match the SHA-256 in libs\libs.txt.
$LIBS = @()
foreach ($line in Get-Content "libs\libs.txt") {
    if (-not $line.Trim() -or $line.StartsWith("#")) { continue }
    $sum, $path = $line.Trim() -split " ", 2
    $lib = "libs\" + ($path -split "/")[-1]
    if (-not (Test-Path $lib) -or (Get-FileHash $lib -Algorithm SHA256).Hash -ne $sum) {
        Invoke-WebRequest -UseBasicParsing -Uri "https://repo1.maven.org/maven2/$path" -OutFile $lib
        if ((Get-FileHash $lib -Algorithm SHA256).Hash -ne $sum) { Remove-Item $lib; throw "$lib does not match libs\libs.txt" }
    }
    $LIBS += $lib
}

& "$BT\aapt2.exe" compile --dir res -o build\res.zip
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

& "$BT\aapt2.exe" link -o build\linked.apk -I "$JAR" --manifest AndroidManifest.xml `
    --java build\gen --min-sdk-version 23 --target-sdk-version 34 `
    --version-code 1 --version-name "$((Get-Content version.txt -Raw).Trim())" build\res.zip
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

# Preserve dynamic getIdentifier() drawable names (provider_*) while collapsing long string key names
$keepLines = @()
Get-ChildItem -Recurse -File -Path res -Filter "provider_*" -ErrorAction SilentlyContinue | ForEach-Object {
    $keepLines += "drawable/$($_.BaseName)#no_collapse"
}
$keepLines | Set-Content -Encoding ascii build\aapt2_keep.cfg

& "$BT\aapt2.exe" optimize -o build\unsigned.apk `
    --collapse-resource-names --shorten-resource-paths `
    --resources-config-path build\aapt2_keep.cfg build\linked.apk
if ($LASTEXITCODE -ne 0) { throw "aapt2 optimize failed" }

$javaFiles = Get-ChildItem -Recurse -Path src, build\gen -Filter "*.java" | Select-Object -ExpandProperty FullName
$javaFiles | Out-File -Encoding ascii build\sources.txt
& javac -encoding UTF-8 --release 11 -classpath "$JAR;$($LIBS -join ';')" -d build\classes "@build\sources.txt"
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

& jar cf build\classes.jar -C build\classes .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

# R8 comes with build-tools, in the same file as d8.
& java -cp "$BT\lib\d8.jar" com.android.tools.r8.R8 --release --min-api 23 --lib "$JAR" `
    --pg-conf libs\r8.pro --output build\dex build\classes.jar @LIBS
if ($LASTEXITCODE -ne 0) { throw "R8 failed" }

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [System.IO.Compression.ZipFile]::Open((Resolve-Path "build\unsigned.apk").Path, [System.IO.Compression.ZipArchiveMode]::Update)
try {
    Get-ChildItem "build\dex\classes*.dex" | ForEach-Object {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $_.FullName, $_.Name, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
    # The license and the credits go inside the APK, as the license asks.
    foreach ($doc in "LICENSE", "NOTICE", "FEATURES.md") {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, (Resolve-Path $doc).Path, "assets/$doc", [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }

    # Package assets with POSIX forward slashes (Windows aapt2 -A writes backslashes which Android AssetManager cannot open)
    $assetsRoot = (Resolve-Path "assets").Path
    $noCompressExts = @(".mp3", ".wav", ".ogg", ".mp4", ".webm")
    Get-ChildItem -Recurse -File -Path $assetsRoot | ForEach-Object {
        $rel = $_.FullName.Substring($assetsRoot.Length + 1).Replace('\', '/')
        $entryName = "assets/$rel"
        $existing = $archive.GetEntry($entryName)
        if ($existing) { $existing.Delete() }
        $ext = $_.Extension.ToLowerInvariant()
        $level = if ($noCompressExts -contains $ext) {
            [System.IO.Compression.CompressionLevel]::NoCompression
        } else {
            [System.IO.Compression.CompressionLevel]::Optimal
        }
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $_.FullName, $entryName, $level) | Out-Null
    }
} finally {
    $archive.Dispose()
}

& "$BT\zipalign.exe" -f 4 build\unsigned.apk build\aligned.apk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

$KS = "debug.keystore"
if (-not (Test-Path $KS)) {
    & keytool -genkeypair -keystore $KS -storepass android -keypass android -alias debug `
        -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=4TreesTV debug" | Out-Null
}

& "$BT\apksigner.bat" sign --ks $KS --ks-pass pass:android --key-pass pass:android `
    --out build\4TreesTV.apk build\aligned.apk
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host "Built build\4TreesTV.apk"
