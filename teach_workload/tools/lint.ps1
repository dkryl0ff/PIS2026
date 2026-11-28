param([switch]$Format)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$cache = Join-Path ([IO.Path]::GetTempPath()) 'teach-workload-lint'
New-Item -ItemType Directory -Path $cache -Force | Out-Null

function Get-ToolJar($name, $url, $sha256) {
    $jar = Join-Path $cache $name
    if (!(Test-Path -LiteralPath $jar)) {
        $download = "$jar.$([guid]::NewGuid().ToString('N')).tmp"
        try {
            Invoke-WebRequest -Uri $url -OutFile $download -UseBasicParsing
            if ((Get-FileHash -LiteralPath $download).Hash -ne $sha256) {
                throw "Invalid checksum: $name"
            }
            Move-Item -LiteralPath $download -Destination $jar -Force
        } finally {
            if (Test-Path -LiteralPath $download) {
                Remove-Item -LiteralPath $download
            }
        }
    }
    if ((Get-FileHash -LiteralPath $jar).Hash -ne $sha256) {
        throw "Invalid checksum: $jar"
    }
    return $jar
}

$formatter = Get-ToolJar 'google-java-format-1.37.0-all-deps.jar' `
    'https://repo.maven.apache.org/maven2/com/google/googlejavaformat/google-java-format/1.37.0/google-java-format-1.37.0-all-deps.jar' `
    '834B2A0C38CB774953322A84B5CA3F2F40DD3156650B3CD44D3B744345962F7A'
$checkstyle = Get-ToolJar 'checkstyle-14.4.0-all.jar' `
    'https://github.com/checkstyle/checkstyle/releases/download/checkstyle-14.4.0/checkstyle-14.4.0-all.jar' `
    'C0A521E54EABD1ECE4FF7BD84CF231B012615745ED3AA4FB27AB0CA73097250C'
$sources = (Get-ChildItem -LiteralPath "$project/src" -Filter '*.java' -File).FullName

if ($Format) {
    java -jar $formatter --aosp --replace @sources
} else {
    java -jar $formatter --aosp --dry-run --set-exit-if-changed @sources
}
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

java -jar $checkstyle -c "$PSScriptRoot/checkstyle.xml" @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$classes = Join-Path $cache ('classes-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classes | Out-Null
try {
    # Existing third-party JARs reference optional annotations absent from lib.
    javac --release 17 -encoding UTF-8 -Xlint:all,-classfile -Werror -cp "$project/lib/*" -d $classes @sources
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally {
    $resolved = (Resolve-Path -LiteralPath $classes).Path
    if ($resolved -eq $classes -and
            !(Get-Item -LiteralPath $resolved -Force).Attributes.HasFlag([IO.FileAttributes]::ReparsePoint)) {
        Remove-Item -LiteralPath $resolved -Recurse
    }
}
