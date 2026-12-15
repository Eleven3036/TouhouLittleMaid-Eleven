$ErrorActionPreference = 'Stop'

$proj    = (Get-Item -LiteralPath '.').FullName
$inst    = 'E:\MC\李芒果空岛26.3\.minecraft\versions\李芒果空岛LiMango Skyblock'
$versions = Split-Path -Parent $inst
$dotMc   = Split-Path -Parent $versions
$build   = Join-Path $proj 'build'
$classes = Join-Path $build 'classes'
$stage   = Join-Path $build 'stage'
$fabDir  = Join-Path $build 'fabric-api'
$procDir = Join-Path $build 'processor'
$genDir  = Join-Path $build 'generated-src'
$javac   = 'C:\Program Files\Zulu\zulu-25\bin\javac.exe'
$jarTool = 'C:\Program Files\Zulu\zulu-25\bin\jar.exe'
$modVersion = '3.0.3'
# 交付文件名规范：[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-<版本号>.jar
# Windows 文件名不允许半角冒号，因此模组名中的冒号统一写作全角「：」
$modJarName = '[车万女仆：Eleven]Touhou Little Maid：Eleven-26.3Fabric-' + $modVersion + '.jar'

if (-not (Test-Path -LiteralPath $javac)) { throw "javac not found: $javac" }

foreach ($d in @($classes, $procDir, $genDir)) {
    if (Test-Path -LiteralPath $d) { Remove-Item -LiteralPath $d -Recurse -Force }
    New-Item -ItemType Directory -Path $d | Out-Null
}
if (-not (Test-Path -LiteralPath $stage)) { New-Item -ItemType Directory -Path $stage | Out-Null }

# ---------- Fabric API 子模块 ----------
if (-not (Test-Path -LiteralPath $fabDir)) {
    New-Item -ItemType Directory -Path $fabDir | Out-Null
    $fabApi = Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter 'fabric-api-*.jar' |
              Sort-Object Name | Select-Object -Last 1
    if (-not $fabApi) { throw 'fabric-api jar not found in mods' }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [IO.Compression.ZipFile]::OpenRead($fabApi.FullName)
    try {
        foreach ($e in $zip.Entries) {
            if ($e.FullName -like 'META-INF/jars/*.jar') {
                $target = Join-Path $fabDir ([IO.Path]::GetFileName($e.FullName))
                [IO.Compression.ZipFileExtensions]::ExtractToFile($e, $target, $true)
            }
        }
    }
    finally { $zip.Dispose() }
}

# ---------- Minecraft 主 jar ----------
$mcJar = Get-ChildItem -LiteralPath $inst -Filter '*.jar' -File |
         Where-Object { $_.Name -notmatch '^lmango-|^\[|^fabric-api|^customskin|backup|^carpetsky' } |
         Where-Object { $_.Length -gt 10MB } |
         Select-Object -First 1 -ExpandProperty FullName
if (-not $mcJar) { throw "Minecraft main jar not found in $inst" }

$libJars = Get-ChildItem -LiteralPath (Join-Path $dotMc 'libraries') -Filter '*.jar' -Recurse -File |
    Where-Object { $_.FullName -notmatch '\\libraries\\net\\neoforged\\' -and
                   $_.FullName -notmatch '\\libraries\\cpw\\mods\\' -and
                   $_.FullName -notmatch '\\libraries\\net\\minecraftforge\\' } |
    Select-Object -ExpandProperty FullName
$cpParts = @($mcJar)
# libraries 中并存多个 Guava 版本（20/32/33），必须固定用最新版，否则缺少 toImmutableSet 等 API
$guavaJar = Get-ChildItem -LiteralPath (Join-Path $dotMc 'libraries') -Filter 'guava-*.jar' -Recurse -File |
    Sort-Object { try { [version](($_.BaseName -replace '^guava-', '') -replace '-jre$', '') } catch { [version]'0.0' } } -Descending |
    Select-Object -First 1
$libJars = $libJars | Where-Object { $_ -notmatch '\\guava-.*\.jar$' }
if ($guavaJar) { $cpParts += $guavaJar.FullName }
$cpParts += $libJars
$cpParts += (Get-ChildItem -LiteralPath $fabDir -Filter '*.jar' -File | Select-Object -ExpandProperty FullName)
# 运行期真实配置 API 由 ForgeConfigAPIPort 提供，nightconfig 由 Iceberg 提供
$cpParts += (Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter 'ForgeConfigAPIPort-*.jar' -File | Select-Object -First 1 -ExpandProperty FullName)
$cpParts += (Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter '*Iceberg-*.jar' -File | Select-Object -First 1 -ExpandProperty FullName)
# JEI（可选编译依赖）：用于祭坛配方展示。用 .NET 枚举，避免 PowerShell 跳过隐藏属性的 jar
$jeiJar = [System.IO.Directory]::GetFiles((Join-Path $inst 'mods'), '*.jar') |
          Where-Object { $_ -match 'jei-.*fabric' } | Select-Object -First 1
if ($jeiJar) { $cpParts += $jeiJar }
# openysm（可选编译依赖）：用于兼容 YSM 抱起动画
$ysmJar = Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter 'openysm-*.jar' -File -ErrorAction SilentlyContinue | Select-Object -First 1
if ($ysmJar) { $cpParts += $ysmJar.FullName }
# Patchouli optional compile dependency: task book jump and altar multiblock
$patchouliJar = Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter 'patchouli-*.jar' -File -ErrorAction SilentlyContinue | Select-Object -First 1
if ($patchouliJar) { $cpParts += $patchouliJar.FullName }
# Cloth Config optional compile dependency: maid GUI global config screen
$clothJar = Get-ChildItem -LiteralPath (Join-Path $inst 'mods') -Filter 'cloth-config-*.jar' -File -ErrorAction SilentlyContinue | Select-Object -First 1
if ($clothJar) { $cpParts += $clothJar.FullName }
$libDir = Join-Path $proj 'libs'
if (Test-Path -LiteralPath $libDir) {
    $cpParts += (Get-ChildItem -LiteralPath $libDir -Filter '*.jar' -File | Select-Object -ExpandProperty FullName)
}
$cp = ($cpParts -join ';') -replace '\\', '/'

# ---------- 注解处理器 ----------
$codegenSrc = Join-Path $proj 'modules\maid-manager-codegen\src\main\java'
$procCpParts = @((Join-Path $libDir 'javapoet-1.13.0.jar'), (Join-Path $libDir 'auto-service-annotations-1.1.1.jar'))
$procCp = ($procCpParts -join ';') -replace '\\', '/'
$codegenFiles = @()
if (Test-Path -LiteralPath $codegenSrc) {
    $codegenFiles = Get-ChildItem -LiteralPath $codegenSrc -Filter '*.java' -Recurse -File |
                    Select-Object -ExpandProperty FullName
}
if ($codegenFiles.Count -gt 0) {
    $cgArgs = @('-encoding', 'UTF-8', '--release', '25', '-proc:none',
                '-d', ('"' + ($procDir -replace '\\','/') + '"'),
                '-classpath', ('"' + $procCp + '"'))
    $cgArgs += ($codegenFiles | ForEach-Object { '"' + ($_ -replace '\\','/') + '"' })
    [IO.File]::WriteAllLines((Join-Path $build 'codegen.args'), $cgArgs, (New-Object Text.UTF8Encoding($false)))
    $ErrorActionPreference = 'Continue'
    & $javac '@build/codegen.args' 2>&1 | ForEach-Object { Write-Output $_ }
    $ErrorActionPreference = 'Stop'
}

# ---------- Generate @EventBusSubscriber manifest ----------
& (Join-Path $proj 'tools\gen_subscribers.ps1') | ForEach-Object { Write-Output $_ }

# ---------- Excluded dirs ----------
# compat is excluded except patchouli / cloth integration, which are compiled for real
$excludePatterns = @(
    '\\gametest\\',
    '\\debug\\'
)
$compatKeep = '\\compat\\(patchouli|cloth)\\'

$sources = @()
$sources += Get-ChildItem -LiteralPath (Join-Path $proj 'src') -Filter '*.java' -Recurse -File |
            Where-Object {
                $p = $_.FullName
                if ($p -match '\\datagen\\' -and $p -notmatch '\\datagen\\tag\\') { return $false }
                if ($p -match '\\compat\\' -and $p -notmatch $compatKeep) { return $false }
                -not ($excludePatterns | Where-Object { $p -match $_ })
            } |
            Select-Object -ExpandProperty FullName
$stubDir = Join-Path $proj 'src_stubs'
if (Test-Path -LiteralPath $stubDir) {
    $sources += Get-ChildItem -LiteralPath $stubDir -Filter '*.java' -Recurse -File | Select-Object -ExpandProperty FullName
}
$projPrefix = $proj.TrimEnd('\') + '\'
$sources = $sources | ForEach-Object { ($_ -replace [regex]::Escape($projPrefix), '') -replace '\\', '/' }

$argLines = @(
    '-encoding UTF-8',
    '--release 25',
    '-proc:none',
    '-Xmaxerrs 100000',
    '-d "build/classes"',
    ('-classpath "' + $cp + '"')
)

# ---------- 生成 MaidManager 源码（脚本替代注解处理器） ----------
& (Join-Path $proj 'tools\gen_managers.ps1') | Out-Null
if (Test-Path -LiteralPath $genDir) {
    $sources += Get-ChildItem -LiteralPath $genDir -Filter '*.java' -Recurse -File |
                ForEach-Object { ($_.FullName -replace [regex]::Escape($projPrefix), '') -replace '\\', '/' }
}

[IO.File]::WriteAllLines((Join-Path $build 'compile.args'),
                         $argLines + ($sources | ForEach-Object { '"' + $_ + '"' }),
                         (New-Object Text.UTF8Encoding($false)))

$prevErrorAction = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$outLog = Join-Path $build 'compile.out'
$errLog = Join-Path $build 'compile.err'
$proc = Start-Process -FilePath $javac `
    -ArgumentList @('-J-Duser.language=en', '-J-Duser.country=US', '-J-Dstdout.encoding=UTF-8', '-J-Dstderr.encoding=UTF-8', '@build/compile.args') `
    -WorkingDirectory $proj -NoNewWindow -Wait -PassThru `
    -RedirectStandardOutput $outLog -RedirectStandardError $errLog
$javacExit = $proc.ExitCode
$merged = ''
if (Test-Path -LiteralPath $outLog) { $merged += [IO.File]::ReadAllText($outLog) }
if (Test-Path -LiteralPath $errLog) { $merged += [IO.File]::ReadAllText($errLog) }
[IO.File]::WriteAllText((Join-Path $build 'compile.log'), $merged, (New-Object Text.UTF8Encoding($false)))
$ErrorActionPreference = $prevErrorAction
if ($javacExit -ne 0) {
    $errs = @(Select-String -Path (Join-Path $build 'compile.log') -Pattern 'error:' -SimpleMatch)
    Write-Output ("javac exit: " + $javacExit + " ; error lines: " + $errs.Count)
    $errs | ForEach-Object { ($_.Line -split 'error:')[-1].Trim() } |
        Group-Object | Sort-Object Count -Descending | Select-Object -First 20 |
        ForEach-Object { Write-Output ("[{0}] {1}" -f $_.Count, $_.Name) }
    throw "javac failed with exit code $javacExit (see $build\compile.log)"
}

Write-Output 'compile ok'

# ---------- 打包 Fabric 模组 ----------
$stageJar = Join-Path $build 'touhou-little-maid-26.3-port.jar'
if (Test-Path -LiteralPath $stage) { [System.IO.Directory]::Delete("\\?\$stage", $true) }
[System.IO.Directory]::CreateDirectory("\\?\$stage") | Out-Null

function Copy-Tree([string]$from, [string]$to, [string[]]$skip) {
    $root = $from.TrimEnd('\')
    Get-ChildItem -LiteralPath $root -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($root.Length + 1)
        $relNorm = $rel -replace '\\', '/'
        foreach ($pattern in $skip) {
            if ($relNorm -like $pattern) { return }
        }
        $dest = Join-Path $to $rel
        $destDir = Split-Path -Parent $dest
        # mod id 变长后资源路径可能超过 260 字符，这里统一用 \\?\ 长路径 API
        [System.IO.Directory]::CreateDirectory("\\?\$destDir") | Out-Null
        [System.IO.File]::Copy("\\?\$($_.FullName)", "\\?\$dest", $true)
    }
}

Copy-Tree $classes $stage @()
Copy-Tree (Join-Path $proj 'resources') $stage @('META-INF/neoforge.mods.toml', 'META-INF/accesstransformer.cfg')

# Runtime libraries not provided by the instance classpath: unpack into the jar root.
$bundleJars = @('snakeyaml-2.4.jar', 'mp3spi-1.9.5.4.jar', 'jlayer-1.0.1.4.jar', 'concentus-1.0.2.jar', 'vorbis-java-core-0.8.jar')
Add-Type -AssemblyName System.IO.Compression.FileSystem
foreach ($jarName in $bundleJars) {
    $jarPath = Join-Path $libDir $jarName
    if (-not (Test-Path -LiteralPath $jarPath)) { continue }
    $zip = [IO.Compression.ZipFile]::OpenRead($jarPath)
    try {
        foreach ($entry in $zip.Entries) {
            $name = $entry.FullName
            if ($name.EndsWith('/') -or $name -like 'META-INF/*' -or $name -eq 'module-info.class') {
                continue
            }
            $dest = Join-Path $stage $name
            $destDir = Split-Path -Parent $dest
            if (-not (Test-Path -LiteralPath $destDir)) {
                New-Item -ItemType Directory -Path $destDir -Force | Out-Null
            }
            [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $dest, $true)
        }
    }
    finally { $zip.Dispose() }
}

if (Test-Path -LiteralPath $stageJar) { Remove-Item -LiteralPath $stageJar -Force }
& $jarTool --create --file $stageJar -C $stage .
if ($LASTEXITCODE -ne 0) { throw "jar create failed with exit code $LASTEXITCODE" }

$modsDir = Join-Path $inst 'mods'
$modJar = Join-Path $modsDir $modJarName
# Do not replace the jar while the game is running: the live ZipFile handle becomes invalid (invalid LOC header)
$running = Get-CimInstance Win32_Process -Filter "Name = 'javaw.exe' OR Name = 'java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -like '*LiMango*' }
if ($running) {
    throw 'Game is running. Close it completely before building, otherwise replacing the jar corrupts the live ZipFile handle.'
}
# 清理同模组的旧命名 jar，避免同一个 mod id 被重复加载
Get-ChildItem -LiteralPath $modsDir -Filter '*.jar' -File |
    Where-Object {
        $name = $_.Name
        $name -ne $modJarName -and
        ($name -like 'touhou-little-maid-eleven-*' -or ($name.StartsWith('[') -and $name -like '*Touhou Little Maid*'))
    } |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName -Force }
Copy-Item -LiteralPath $stageJar -Destination $modJar -Force
Write-Output ("jar: " + $stageJar)
Write-Output ("jar size: " + (Get-Item -LiteralPath $stageJar).Length)
Write-Output ("copied to: " + $modJar)

# ---------- 成品归档：复制到成品目录，只保留最新版本 ----------
$distDir = Join-Path (Split-Path -Parent $proj) '车万女仆：Eleven成品'
[System.IO.Directory]::CreateDirectory("\\?\$distDir") | Out-Null
Get-ChildItem -LiteralPath $distDir -Filter '*.jar' -File |
    Where-Object {
        $name = $_.Name
        $name -ne $modJarName -and
        ($name -like 'touhou-little-maid-eleven-*' -or ($name.StartsWith('[') -and $name -like '*Touhou Little Maid*'))
    } |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName -Force }
$distJar = Join-Path $distDir $modJarName
Copy-Item -LiteralPath $stageJar -Destination $distJar -Force
Write-Output ("dist: " + $distJar)
