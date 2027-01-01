# Windows x64, PowerShell 7
param(
 [Parameter(Mandatory)][string]$GameDir,
 [Parameter(Mandatory)][string]$Jdk,
 [Parameter(Mandatory)][string]$Zig,
 [Parameter(Mandatory)][string]$SeedCrackerApiJar,
 [string]$Libraries,
 [string]$ApiJar
)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
function Invoke-Checked {
 param([string]$Tool, [string[]]$Arguments)
 & $Tool @Arguments
 if ($LASTEXITCODE -ne 0) {throw "$Tool exited with $LASTEXITCODE"}
}
$GameDir=(Resolve-Path $GameDir).Path
$SeedCrackerApiJar=(Resolve-Path $SeedCrackerApiJar).Path
$Zig=(Resolve-Path $Zig).Path
$bin=(Resolve-Path "$Jdk\bin").Path
if (!$Libraries) {$Libraries="$GameDir\libraries"}
if (!$ApiJar) {$ApiJar=(Get-ChildItem "$GameDir\mods\fabric-api-*+1.21.11.jar" | Select-Object -First 1).FullName}
$ApiJar=(Resolve-Path $ApiJar).Path
$client=(Get-ChildItem "$GameDir\.fabric\remappedJars\minecraft-1.21.11-*\client-intermediary.jar" | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
if (!$client) {throw 'Launch 1.21.11 with Fabric once first'}
$b="$PWD\build\$([guid]::NewGuid().ToString('N'))"
New-Item -ItemType Directory -Force "$b\classes\seedlens","$b\api","$b\tests","dist" | Out-Null
$vendor="$PWD\build\seedforge"
if (!(Test-Path $vendor)) {
 Invoke-Checked git @('clone','https://github.com/fwsoapy/seedforge.git',$vendor)
 Invoke-Checked git @('-C',$vendor,'checkout','8cb704bbde7e0de557060be06d51d8305280f11b')
 Invoke-Checked git @('-C',$vendor,'submodule','update','--init','--recursive')
 Copy-Item "$vendor\vendor\patches\btree*.h" "$vendor\vendor\cubiomes\tables"
 Invoke-Checked git @('-C',"$vendor\vendor\cubiomes",'apply','--ignore-space-change','../patches/versions.patch')
 Set-Content "$vendor\.ready" 'ok'
}
if (!(Test-Path "$vendor\.ready")) {throw 'Incomplete dependency checkout under build/seedforge'}
$wrapper="$PWD\native\atlas.c"
Push-Location "$vendor\vendor\cubiomes"
try {
 Invoke-Checked $Zig @('cc','-shared','-O2','-fwrapv','-o',"$b\classes\seedlens\atlas.dll",$wrapper,'-I.','biomenoise.c','biomes.c','finders.c','generator.c','layers.c','noise.c','util.c','quadbase.c')
} finally {Pop-Location}
Push-Location "$b\api"
try {Invoke-Checked "$bin\jar.exe" @('xf',$ApiJar,'META-INF/jars')} finally {Pop-Location}
$dependencies=(Get-ChildItem "$b\api" -Recurse -Filter *.jar).FullName
$libs=(Get-ChildItem $Libraries -Recurse -Filter *.jar | Where-Object Name -NotMatch 'natives-' | Sort-Object LastWriteTime -Descending).FullName
$preferred = foreach ($pattern in 'gson-2.13.2.jar','jna-5.17.0.jar','jna-platform-5.17.0.jar','fabric-loader-0.20.1.jar','guava-33.5.0-jre.jar','brigadier-1.3.10.jar','datafixerupper-9.0.19.jar') {
 $libs | Where-Object { (Split-Path $_ -Leaf) -eq $pattern } | Select-Object -First 1
}
$cp=(@($client)+@($dependencies)+@($preferred)+@($libs)+@($SeedCrackerApiJar)) -join ';'
function Compile-Java([string]$folder,[string]$out,[string]$path) {
 $options=@('-proc:none','-encoding','UTF-8','--release','21','-cp',$path,'-d',$out)+(Get-ChildItem "$folder\*.java").FullName
 $options | ForEach-Object {'"'+$_.Replace('\','/')+'"'} | Set-Content "$b\javac.args" -Encoding utf8NoBOM
 Invoke-Checked "$bin\javac.exe" @("@$b\javac.args")
}
Compile-Java src "$b\classes" $cp
Copy-Item native\SeedForge-LICENSE "$b\classes\seedlens"
$jar="$PWD\dist\SeedLens-1.4.1+1.21.11.jar"
Invoke-Checked "$bin\jar.exe" @('cf',$jar,'-C',"$b\classes",'.','-C','resources','.')
Compile-Java tests "$b\tests" "$jar;$cp"
Push-Location $b
try {
 foreach ($test in 'SeedTest','LinkTest','TerrainTest','Check') {
  @('-cp',('"'+("$b\tests;$jar;$cp").Replace('\','/')+'"'),"seedlens.$test") | Set-Content "$b\test.args" -Encoding utf8NoBOM
  Invoke-Checked "$bin\java.exe" @("@$b\test.args")
 }
} finally {Pop-Location}
Get-FileHash $jar

