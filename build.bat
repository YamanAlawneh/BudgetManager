@echo off
setlocal
cd /d "%~dp0"
set "bin="
if defined JAVA_HOME set "bin=%JAVA_HOME%\bin\"
if not defined bin if exist "..\Testing\jdk17.0.21_1\bin\javac.exe" set "bin=..\Testing\jdk17.0.21_1\bin\"
if not defined bin if exist "..\jdk17.0.21_1\bin\javac.exe" set "bin=..\jdk17.0.21_1\bin\"
set "out=build\run-%RANDOM%-%RANDOM%"
mkdir "%out%\main" || exit /b 1
"%bin%javac" --release 17 -encoding UTF-8 -g -cp "lib/*" -d "%out%\main" src\*.java || exit /b 1
if /i "%1"=="test" goto tests
"%bin%java" -cp "%out%\main;lib/*" App
exit /b %errorlevel%
:tests
mkdir "%out%\test"
"%bin%javac" --release 17 -encoding UTF-8 -g -cp "%out%\main;lib/*" -d "%out%\test" test\*.java || exit /b 1
"%bin%java" -javaagent:lib/org.jacoco.agent-0.8.13-runtime.jar=destfile=build/coverage.exec,append=false,includes=Accounts:Categories:Transactions:Reports:Db:App:Module -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path "%out%\main;%out%\test;lib/h2-2.3.232.jar" --scan-class-path --fail-if-no-tests --details=summary
set "result=%errorlevel%"
"%bin%java" -jar lib/org.jacoco.cli-0.8.13-nodeps.jar report build/coverage.exec --classfiles "%out%\main" --sourcefiles src --html build/coverage --xml build/coverage.xml || exit /b 1
exit /b %result%
