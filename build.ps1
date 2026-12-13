param(
    [string] $JdkBin = 'D:\Android_studio\jbr\bin',
    [string] $JarName = 'OSFinals.jar',
    [switch] $CheckGui
)

$ErrorActionPreference = 'Stop'
$projectDirectory = $PSScriptRoot
$buildDirectory = Join-Path $projectDirectory 'build'
$classesDirectory = Join-Path $buildDirectory 'classes'
$checksDirectory = Join-Path $buildDirectory 'checks'
$distDirectory = Join-Path $projectDirectory 'dist'
$evidenceDirectory = Join-Path $projectDirectory 'evidence'
if ([IO.Path]::GetFileName($JarName) -ne $JarName -or -not $JarName.EndsWith('.jar')) {
    throw 'JarName must be a .jar filename within dist.'
}
$jarPath = Join-Path $distDirectory $JarName

foreach ($outputDirectory in @($classesDirectory, $checksDirectory)) {
    $resolvedOutput = [IO.Path]::GetFullPath($outputDirectory)
    $expectedParent = [IO.Path]::GetFullPath($buildDirectory) + [IO.Path]::DirectorySeparatorChar
    if (-not $resolvedOutput.StartsWith($expectedParent, [StringComparison]::OrdinalIgnoreCase)) {
        throw 'Build output must stay inside the project build directory.'
    }
    if (Test-Path -LiteralPath $resolvedOutput) {
        Remove-Item -LiteralPath $resolvedOutput -Recurse -Force
    }
}

New-Item -ItemType Directory -Force $classesDirectory, $checksDirectory, $distDirectory, $evidenceDirectory | Out-Null
$applicationSources = @(Get-ChildItem -LiteralPath (Join-Path $projectDirectory 'src') -Recurse -Filter '*.java' | ForEach-Object FullName)
$testSources = @(Get-ChildItem -LiteralPath (Join-Path $projectDirectory 'test') -Recurse -Filter '*.java' | ForEach-Object FullName)

& "$JdkBin/java.exe" -version
& "$JdkBin/javac.exe" --release 8 -encoding UTF-8 -d $classesDirectory @applicationSources
if ($LASTEXITCODE -ne 0) { throw 'Application compilation failed' }

& "$JdkBin/javac.exe" --release 8 -encoding UTF-8 -cp $classesDirectory -d $checksDirectory @testSources
if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }

& "$JdkBin/java.exe" -cp "$classesDirectory;$checksDirectory" osfinals.SchedulerChecks |
    Tee-Object -FilePath (Join-Path $evidenceDirectory 'calculation-tests.txt')
if ($LASTEXITCODE -ne 0) { throw 'Calculation checks failed' }

& "$JdkBin/jar.exe" cfe $jarPath osfinals.Main -C $classesDirectory .
if ($LASTEXITCODE -ne 0) { throw 'JAR creation failed' }

if ($CheckGui) {
    & "$JdkBin/java.exe" -cp "$jarPath;$checksDirectory" osfinals.UiChecks (Join-Path $evidenceDirectory 'ui') |
        Tee-Object -FilePath (Join-Path $evidenceDirectory 'ui-tests.txt')
    if ($LASTEXITCODE -ne 0) { throw 'Swing checks failed' }
}

Write-Output "Built $jarPath"
