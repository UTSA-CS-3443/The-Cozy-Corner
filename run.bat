@echo off
rem =====================================================================
rem The Cozy Corner - build and run (Windows)
rem
rem Needs only a JDK (17 or newer). The first run downloads the matching
rem JavaFX SDK (about 50 MB) into .\javafx-sdk; after that no internet is needed.
rem =====================================================================
setlocal
cd /d "%~dp0"

rem ---- 1. Check the JDK ------------------------------------------------
where javac >nul 2>nul
if errorlevel 1 goto :nojava
set "JAVA_VERSION="
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i /c:"version"') do set "JAVA_VERSION=%%~v"
if not defined JAVA_VERSION goto :nojava
for /f "delims=.-+" %%m in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%m"
if "%JAVA_MAJOR%"=="1" goto :oldjava
if %JAVA_MAJOR% LSS 17 goto :oldjava

rem ---- 2. Get the JavaFX SDK (first run only) ---------------------------
if exist "javafx-sdk\lib\javafx.controls.jar" goto :build
rem JavaFX 25 needs JDK 23+; JavaFX 21 runs on JDK 17 and newer.
if %JAVA_MAJOR% GEQ 23 (set "VERSIONS=25.0.5.1 25.0.6 25.0.5 25.0.4 25.0.1") else (set "VERSIONS=21.0.13.1 21.0.14 21.0.13 21.0.12 21.0.9")
echo Downloading the JavaFX SDK (one time only, about 50 MB)...
if not exist out mkdir out
if exist out\javafx.zip del /q out\javafx.zip
for %%V in (%VERSIONS%) do (
  if not exist out\javafx.zip call :download %%V
)
if not exist out\javafx.zip goto :nodownload
if exist out\unzip rmdir /s /q out\unzip
mkdir out\unzip
pushd out\unzip
tar -xf ..\javafx.zip 2>nul || jar xf ..\javafx.zip
popd
if exist javafx-sdk rmdir /s /q javafx-sdk
for /d %%D in (out\unzip\javafx-sdk-*) do move "%%D" javafx-sdk >nul
rmdir /s /q out\unzip
del /q out\javafx.zip
if not exist "javafx-sdk\lib\javafx.controls.jar" goto :nodownload
echo JavaFX is ready in .\javafx-sdk

rem ---- 3. Compile --------------------------------------------------------
:build
echo Building The Cozy Corner...
if exist out\cli rmdir /s /q out\cli
mkdir out\cli
javac -encoding UTF-8 -d out\cli --module-path javafx-sdk\lib src\module-info.java src\com\teamprism\cozycorner\*.java src\com\teamprism\cozycorner\model\*.java src\com\teamprism\cozycorner\view\*.java src\com\teamprism\cozycorner\controller\*.java
if errorlevel 1 (
  echo Compiling failed - see the messages above.
  pause
  exit /b 1
)
rem Copy the FXML screens, stylesheet and fonts next to the compiled classes.
robocopy src out\cli /E /XF *.java /NFL /NDL /NJH /NJS /NP >nul

rem ---- 4. Run ------------------------------------------------------------
java --module-path "javafx-sdk\lib;out\cli" -m com.teamprism.cozycorner/com.teamprism.cozycorner.MainApp
if errorlevel 1 pause
exit /b 0

rem ---- helpers ----------------------------------------------------------
:download
set "URL=https://download2.gluonhq.com/openjfx/%1/openjfx-%1_windows-x64_bin-sdk.zip"
where curl >nul 2>nul
if errorlevel 1 (
  powershell -NoProfile -Command "try { Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -OutFile 'out\javafx.zip' } catch { exit 1 }" >nul 2>nul
) else (
  curl -fsSL -o out\javafx.zip "%URL%"
)
if errorlevel 1 if exist out\javafx.zip del /q out\javafx.zip
if exist out\javafx.zip echo Got JavaFX %1.
exit /b 0

:nojava
echo Java (JDK 17 or newer) isn't installed or isn't on your PATH.
echo Install it from https://adoptium.net/temurin/releases and try again.
pause
exit /b 1

:oldjava
echo Found Java %JAVA_VERSION%, but The Cozy Corner needs JDK 17 or newer.
echo Install it from https://adoptium.net/temurin/releases and try again.
pause
exit /b 1

:nodownload
echo.
echo Couldn't download JavaFX automatically (no internet, or the version moved).
echo Download the SDK yourself from https://gluonhq.com/products/javafx/ ,
echo unzip it, rename the folder to "javafx-sdk", put it in this folder, and run this again.
pause
exit /b 1
