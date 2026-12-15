$ErrorActionPreference='Stop'
$server = (Resolve-Path "$PSScriptRoot/..").Path
$mvn = (Get-Command mvn.cmd -ErrorAction SilentlyContinue | Select-Object -First 1).Source
if (!$mvn) {
    $mvn = Get-ChildItem 'D:/application/IntelliJ IDEA */plugins/maven-plugin/lib/maven3/bin/mvn.cmd' | Select-Object -Last 1 -ExpandProperty FullName
}
if (!$mvn) { throw 'Install Maven 3.9 or add mvn.cmd to PATH.' }
& $mvn -B -ntp -f "$server/Workspace/pom.xml" "-Dmaven.repo.local=$server/.cache/m2" @args
if ($LASTEXITCODE -ne 0) { throw 'Maven build failed.' }
