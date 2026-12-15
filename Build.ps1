$ErrorActionPreference = 'Stop'
& "$PSScriptRoot/Tools/Maven.ps1" -pl :single-boot -am '-DskipTests' '-Dmaven.javadoc.skip=true' package
