$ErrorActionPreference = 'Stop'
$proj = Split-Path -Parent $PSScriptRoot
$srcDir = Join-Path $proj 'src'
$outDir = Join-Path $proj 'build\generated-src\com\github\tartaricacid\touhoulittlemaid\entity\passive'
if (-not (Test-Path -LiteralPath $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

$entries = @()
foreach ($file in (Get-ChildItem -LiteralPath $srcDir -Filter '*.java' -Recurse -File)) {
    $text = [IO.File]::ReadAllText($file.FullName)
    if ($text -notmatch '@MaidManagerDef\(') { continue }
    $pkgMatch = [regex]::Match($text, '(?m)^\s*package\s+([\w\.]+);')
    if (-not $pkgMatch.Success) { continue }
    $pkg = $pkgMatch.Groups[1].Value
    foreach ($m in [regex]::Matches($text, '@MaidManagerDef\s*\(([^)]*)\)')) {
        $args = $m.Groups[1].Value
        $aliasMatch = [regex]::Match($args, 'alias\s*=\s*"([^"]+)"')
        if (-not $aliasMatch.Success) { continue }
        $alias = $aliasMatch.Groups[1].Value
        $expose = [regex]::IsMatch($args, 'exposeView\s*=\s*true')
        $rest = $text.Substring($m.Index + $m.Length)
        $clsMatch = [regex]::Match($rest, '(?m)^\s*(?:public\s+|final\s+|abstract\s+)*class\s+(\w+)')
        if (-not $clsMatch.Success) { continue }
        $className = $clsMatch.Groups[1].Value
        $getter = 'get' + $alias.Substring(0, 1).ToUpper() + $alias.Substring(1)
        $entries += [pscustomobject]@{
            Alias = $alias
            Type  = "$pkg.$className"
            Getter = $getter
            Expose = $expose
        }
    }
}
if ($entries.Count -eq 0) { throw 'no @MaidManagerDef found' }
$entries = $entries | Sort-Object Alias
$passive = 'com.github.tartaricacid.touhoulittlemaid.entity.passive'
$utf8 = New-Object Text.UTF8Encoding($false)

$sb = New-Object Text.StringBuilder
[void]$sb.AppendLine("package $passive;")
[void]$sb.AppendLine()
[void]$sb.AppendLine('public final class MaidManagers {')
foreach ($e in $entries) { [void]$sb.AppendLine("  public final $($e.Type) $($e.Alias);") }
[void]$sb.AppendLine()
$params = ($entries | ForEach-Object { "$($_.Type) $($_.Alias)" }) -join ', '
[void]$sb.AppendLine("  public MaidManagers($params) {")
foreach ($e in $entries) { [void]$sb.AppendLine("    this.$($e.Alias) = $($e.Alias);") }
[void]$sb.AppendLine('  }')
[void]$sb.AppendLine('}')
[IO.File]::WriteAllText((Join-Path $outDir 'MaidManagers.java'), $sb.ToString(), $utf8)

$sb = New-Object Text.StringBuilder
[void]$sb.AppendLine("package $passive;")
[void]$sb.AppendLine()
[void]$sb.AppendLine('public final class MaidManagerBootstrap {')
[void]$sb.AppendLine('  public static MaidManagers create(EntityMaid maid) {')
foreach ($e in $entries) { [void]$sb.AppendLine("    $($e.Type) $($e.Alias) = new $($e.Type)(maid);") }
$args = ($entries | ForEach-Object { $_.Alias }) -join ', '
[void]$sb.AppendLine("    return new MaidManagers($args);")
[void]$sb.AppendLine('  }')
[void]$sb.AppendLine('}')
[IO.File]::WriteAllText((Join-Path $outDir 'MaidManagerBootstrap.java'), $sb.ToString(), $utf8)

$sb = New-Object Text.StringBuilder
[void]$sb.AppendLine("package $passive;")
[void]$sb.AppendLine()
[void]$sb.AppendLine('import net.minecraft.world.entity.EntityType;')
[void]$sb.AppendLine('import net.minecraft.world.entity.TamableAnimal;')
[void]$sb.AppendLine('import net.minecraft.world.level.Level;')
[void]$sb.AppendLine()
$ifaces = ($entries | Where-Object { $_.Expose } | ForEach-Object { "$($_.Type).View" })
$impl = ''
if ($ifaces.Count -gt 0) { $impl = ' implements ' + ($ifaces -join ', ') }
[void]$sb.AppendLine("public abstract class MaidManagerHost extends TamableAnimal$impl {")
[void]$sb.AppendLine('  protected MaidManagers managers;')
[void]$sb.AppendLine()
foreach ($e in $entries) { [void]$sb.AppendLine("  protected $($e.Type) $($e.Alias);") }
[void]$sb.AppendLine()
[void]$sb.AppendLine('  protected MaidManagerHost(EntityType<EntityMaid> type, Level world) {')
[void]$sb.AppendLine('    super(type, world);')
[void]$sb.AppendLine('  }')
[void]$sb.AppendLine()
[void]$sb.AppendLine('  public MaidManagers managers() {')
[void]$sb.AppendLine('    return managers;')
[void]$sb.AppendLine('  }')
foreach ($e in $entries) {
    [void]$sb.AppendLine()
    [void]$sb.AppendLine("  public $($e.Type) $($e.Getter)() {")
    [void]$sb.AppendLine("    return $($e.Alias);")
    [void]$sb.AppendLine('  }')
}
[void]$sb.AppendLine()
[void]$sb.AppendLine('  protected final void initMaidManagers(EntityMaid maid) {')
[void]$sb.AppendLine('    this.managers = MaidManagerBootstrap.create(maid);')
foreach ($e in $entries) { [void]$sb.AppendLine("    this.$($e.Alias) = this.managers.$($e.Alias);") }
[void]$sb.AppendLine('  }')
[void]$sb.AppendLine('}')
[IO.File]::WriteAllText((Join-Path $outDir 'MaidManagerHost.java'), $sb.ToString(), $utf8)

Write-Output ("generated " + $entries.Count + " managers")
