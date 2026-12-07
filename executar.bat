@echo off
cd /d "%~dp0"

set "JAVAC="
set "JAVA="

rem 1) JDK no PATH
where javac >nul 2>nul
if not errorlevel 1 (
    set "JAVAC=javac"
    set "JAVA=java"
)

rem 2) JAVA_HOME
if not defined JAVAC if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)

rem 3) JDKs baixados pelo IntelliJ e instalacoes comuns
if not defined JAVAC (
    for /d %%D in ("%USERPROFILE%\.jdks\*" "%ProgramFiles%\Java\*" "%ProgramFiles%\Eclipse Adoptium\*" "%ProgramFiles%\Microsoft\*" "%ProgramFiles%\Zulu\*") do (
        if exist "%%~D\bin\javac.exe" (
            set "JAVAC=%%~D\bin\javac.exe"
            set "JAVA=%%~D\bin\java.exe"
        )
    )
)

if not defined JAVAC (
    echo Nao encontrei o JDK. Instale o JDK 21 ou baixe um pelo IntelliJ.
    pause
    exit /b 1
)

if not exist lib mkdir lib
if not exist lib\mysql-connector-j-8.4.0.jar (
    echo Baixando o driver do MySQL...
    powershell -NoProfile -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar' -OutFile 'lib\mysql-connector-j-8.4.0.jar'"
)
if not exist lib\mysql-connector-j-8.4.0.jar (
    echo Nao foi possivel baixar o driver. Veja o LEIA-ME.txt.
    pause
    exit /b 1
)

if not exist out mkdir out
"%JAVAC%" -encoding UTF-8 -cp "lib\*" -d out src\academia\*.java
if errorlevel 1 (
    echo Erro ao compilar.
    pause
    exit /b 1
)

"%JAVA%" -cp "out;lib\*" academia.TelaCadastroAluno
if errorlevel 1 pause
