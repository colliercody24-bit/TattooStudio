$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
Set-Location $PSScriptRoot
cmd.exe /c "gradlew.bat assembleDebug"
exit $LASTEXITCODE
</parameter>
