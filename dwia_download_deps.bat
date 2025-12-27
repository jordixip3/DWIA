@echo off
echo ========================================
echo DWIA - Dependency Downloader
echo ========================================

if not exist dwia_lib mkdir dwia_lib

echo Downloading OkHttp (Networking)...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/4.12.0/okhttp-4.12.0.jar' -OutFile 'dwia_lib\okhttp-4.12.0.jar'}"

echo Downloading Okio (OkHttp Dependency)...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/squareup/okio/okio-jvm/3.6.0/okio-jvm-3.6.0.jar' -OutFile 'dwia_lib\okio-3.6.0.jar'}"

echo Downloading Kotlin Stdlib (OkHttp Dependency)...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.9.10/kotlin-stdlib-1.9.10.jar' -OutFile 'dwia_lib\kotlin-stdlib-1.9.10.jar'}"

echo Downloading Jsoup (HTML Parsing)...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/jsoup/jsoup/1.17.1/jsoup-1.17.1.jar' -OutFile 'dwia_lib\jsoup-1.17.1.jar'}"

echo Downloading SLF4J API...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar' -OutFile 'dwia_lib\slf4j-api-2.0.9.jar'}"

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo DWIA Dependencies downloaded successfully!
    echo ========================================
) else (
    echo.
    echo ========================================
    echo ERROR: Failed to download DWIA dependencies
    echo ========================================
)
pause
