@echo off
rem Electrodynamics compile check. Usage: _build_now.bat
rem NOTE: gradlew.bat must be invoked via an ABSOLUTE path with "call".
rem NOTE: do NOT pass --offline; it breaks NeoGradle cacheVersionExecutableClient1.21.4.
rem NOTE: javac stderr is German here, so 2>&1 aborts PowerShell - hence separate err file.
cd /d "C:\Users\Bruker\Desktop\Modding 1.21\Electrodynamics"
call "C:\Users\Bruker\Desktop\Modding 1.21\Electrodynamics\gradlew.bat" compileJava --console=plain > build_a_out.txt 2> build_a_err.txt
echo EXITCODE=%ERRORLEVEL%>> build_a_out.txt
