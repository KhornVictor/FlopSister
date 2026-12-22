@echo off
setlocal enabledelayedexpansion

set "SCRIPT_DIR=%~dp0"
set "PROPS=%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.properties"
for /f "usebackq tokens=1,* delims==" %%A in ("!PROPS!") do (
    if "%%A"=="distributionUrl" set "DIST_URL=%%B"
)
if not defined DIST_URL (
    echo ERROR: distributionUrl missing in !PROPS! 1>&2
    exit /b 1
)

for %%F in ("!DIST_URL:/=\!") do set "ARCHIVE_NAME=%%~nxF"
set "MVN_VERSION=!ARCHIVE_NAME:-bin.zip=!"

for /f "usebackq delims=" %%H in (`powershell -NoProfile -Command "[BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($env:DIST_URL))).Replace('-','').ToLower()"`) do set "URL_HASH=%%H"

if defined MAVEN_USER_HOME (
    set "DIST_ROOT=!MAVEN_USER_HOME!\wrapper\dists\!MVN_VERSION!\!URL_HASH!"
) else (
    set "DIST_ROOT=!USERPROFILE!\.m2\wrapper\dists\!MVN_VERSION!\!URL_HASH!"
)

set "MVN_CMD="
if exist "!DIST_ROOT!\bin\mvn.cmd" (
    set "MVN_CMD=!DIST_ROOT!\bin\mvn.cmd"
) else if exist "!DIST_ROOT!\!MVN_VERSION!\bin\mvn.cmd" (
    set "MVN_CMD=!DIST_ROOT!\!MVN_VERSION!\bin\mvn.cmd"
)

if not defined MVN_CMD (
    if not exist "!DIST_ROOT!" mkdir "!DIST_ROOT!"
    set "TMP_ZIP=!DIST_ROOT!\!ARCHIVE_NAME!"
    powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -Uri $env:DIST_URL -OutFile $env:TMP_ZIP; Expand-Archive -Path $env:TMP_ZIP -DestinationPath $env:DIST_ROOT -Force; Remove-Item $env:TMP_ZIP -Force"
    if errorlevel 1 exit /b 1
    if exist "!DIST_ROOT!\bin\mvn.cmd" (
        set "MVN_CMD=!DIST_ROOT!\bin\mvn.cmd"
    ) else if exist "!DIST_ROOT!\!MVN_VERSION!\bin\mvn.cmd" (
        set "MVN_CMD=!DIST_ROOT!\!MVN_VERSION!\bin\mvn.cmd"
    ) else (
        echo ERROR: mvn.cmd not found under !DIST_ROOT! 1>&2
        exit /b 1
    )
)

call "!MVN_CMD!" %*
exit /b %ERRORLEVEL%
