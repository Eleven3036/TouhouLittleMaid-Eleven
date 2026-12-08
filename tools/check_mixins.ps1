$ErrorActionPreference = 'Stop'
$proj = 'e:\MC\李芒果空岛26.3\.minecraft\versions\李芒果空岛LiMango Skyblock\touhou-little-maid-26.3-src'
$jar = 'e:\MC\李芒果空岛26.3\.minecraft\versions\李芒果空岛LiMango Skyblock\李芒果空岛LiMango Skyblock.jar'
$javap = 'C:\Program Files\Zulu\zulu-25\bin\javap.exe'
$mixinDir = Join-Path $proj 'src\com\github\tartaricacid\touhoulittlemaid\mixin'

$cache = @{}
function Get-Javap([string]$cls) {
    if ($cache.ContainsKey($cls)) { return $cache[$cls] }
    $old = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $out = & $javap -classpath $jar -p $cls 2>&1 | Out-String
    $ErrorActionPreference = $old
    $cache[$cls] = $out
    return $out
}

$rows = @()
foreach ($f in (Get-ChildItem $mixinDir -Filter *.java -Recurse -File)) {
    $text = [IO.File]::ReadAllText($f.FullName)
    $imports = @{}
    foreach ($m in [regex]::Matches($text, '(?m)^import\s+([\w\.]+);')) {
        $fqn = $m.Groups[1].Value
        $simple = $fqn.Split('.')[-1]
        $imports[$simple] = $fqn
    }
    $targetMatch = [regex]::Match($text, '@Mixin\(\s*(?:targets\s*=\s*"([\w\.\$]+)"|(?:value\s*=\s*)?([\w\.\$]+)\.class)')
    $target = $null
    if ($targetMatch.Success) {
        if ($targetMatch.Groups[1].Success) {
            $target = $targetMatch.Groups[1].Value
        } else {
            $raw = $targetMatch.Groups[2].Value
            if ($raw -match '\.') { $target = $raw }
            elseif ($imports.ContainsKey($raw)) { $target = $imports[$raw] }
            else { $target = "net.minecraft.$raw" }
        }
    }
    foreach ($m in [regex]::Matches($text, 'method\s*=\s*"([\w<>$]+)(\([^"]*)?"')) {
        $name = $m.Groups[1].Value
        $desc = $m.Groups[2].Value
        if (-not $target) { continue }
        $out = Get-Javap $target
        if ($out -match 'Error|not found') {
            $rows += [pscustomobject]@{ File = $f.Name; Target = $target; Method = $name; Status = 'TARGET_MISSING' }
            continue
        }
        $ok = $out -match ('(?m)\b' + [regex]::Escape($name) + '\s*\(')
        $rows += [pscustomobject]@{ File = $f.Name; Target = $target; Method = $name; Status = $(if ($ok) { 'OK' } else { 'METHOD_MISSING' }) }
    }
}
$rows | Where-Object { $_.Status -ne 'OK' } | ForEach-Object { "{0}  {1} -> {2}.{3}" -f $_.Status, $_.File, $_.Target, $_.Method }
Write-Output ("--- total targets: " + $rows.Count + " ; broken: " + ($rows | Where-Object { $_.Status -ne 'OK' }).Count)
