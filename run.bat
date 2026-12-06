@echo off
REM Menjalankan Sistem Perpustakaan (Windows). Hanya butuh JDK 27.
REM Pemakaian:  run.bat          -> compile bila perlu, lalu jalankan
REM             run.bat --build  -> paksa compile ulang
setlocal
cd /d "%~dp0"
set "DRIVER=lib\mysql-connector-j-9.7.0.jar"
set "URL=https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar"

REM 1. Cek JDK 27
where javac >nul 2>&1
if errorlevel 1 (
  echo [ERROR] JDK tidak ditemukan. Pasang JDK 27 dan pastikan "bin" ada di PATH.
  pause & exit /b 1
)
set "VER="
for /f "tokens=2" %%v in ('javac -version 2^>^&1 ^| findstr /b "javac"') do if not defined VER set "VER=%%v"
for /f "delims=.-" %%m in ("%VER%") do set "MAJOR=%%m"
if %MAJOR% LSS 27 (
  echo [ERROR] Java terdeteksi versi %MAJOR%, dibutuhkan 27 atau lebih baru.
  pause & exit /b 1
)

REM 2. Siapkan db.properties
if not exist db.properties (
  copy db.properties.example db.properties >nul
  echo [INFO] db.properties dibuat dari contoh. Periksa db.password ^(Laragon: kosong^), lalu jalankan ulang.
  pause & exit /b 0
)

REM 3. Driver MySQL: harus ada di lib\ (bila tidak ada, coba unduh)
if not exist "%DRIVER%" (
  echo [INFO] Driver tidak ada di lib\, mencoba mengunduh...
  if not exist lib mkdir lib
  powershell -NoProfile -Command "[Net.ServicePointManager]::SecurityProtocol='Tls12'; Invoke-WebRequest -Uri '%URL%' -OutFile '%DRIVER%'"
  if errorlevel 1 (
    echo [ERROR] Gagal. Unduh manual dari: %URL%
    echo         lalu simpan di folder lib\
    pause & exit /b 1
  )
)

REM 4. Compile bila belum ada (atau diminta)
set "BUILD=0"
if not exist out\perpus\App.class set "BUILD=1"
if /i "%~1"=="--build" set "BUILD=1"
if "%BUILD%"=="1" (
  echo [INFO] Compile...
  if exist out rmdir /s /q out
  mkdir out
  dir /s /b src\main\java\*.java > sources.txt
  javac --release 27 -encoding UTF-8 -d out @sources.txt
  if errorlevel 1 ( del sources.txt & echo [ERROR] Compile gagal. & pause & exit /b 1 )
  del sources.txt
)

REM 5. Jalankan
java -cp "out;lib\*" perpus.App
if errorlevel 1 pause
endlocal
