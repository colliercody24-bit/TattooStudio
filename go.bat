@echo off
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jre-17.0.19.10-hotspot
cd /d %~dp0
call gradlew.bat assembleDebug
exit /b %ERRORLEVEL%
</parameter>
