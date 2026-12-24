@echo off
rem Runs koppter from this checkout until it is quit.
rem The exit code 55 means that "Restart to update" was clicked: pull, build and start again.
rem Any other exit code ends the loop.
cd /d "%~dp0.."
set restarted=
:loop
rem Without a network, the application starts as it is.
call git pull --no-rebase || echo run-loop: not pulled, starting what is here
rem The news of the changelog, if jbang is there; after "Restart to update", the application has shown them
rem already, so they are only printed, which marks them as seen. "Cancel" in the window ends the loop.
where jbang >nul 2>&1 || goto build
if defined restarted (
    call jbang changelog-news@koppor/changelog-news --stdout
) else (
    call jbang changelog-news@koppor/changelog-news --icon app/src/desktopMain/resources/koppter.png
)
rem Only its exit code 1 is "Cancel"; a failure of jbang itself, such as an untrusted source, starts koppter.
if not defined restarted if %errorlevel% equ 1 (
    echo koppter not started
    exit /b 0
)
:build
rem Tells the application which commit it runs, and that its exit with 55 starts it again.
for /f %%c in ('git rev-parse HEAD') do set KOPPTER_RUN_LOOP=%%c
rem No file system watching: it starts by listing every drive and hangs on an unreachable network one.
rem No daemon: the next build is a restart away, so an idle one would only hold memory.
call gradlew.bat --no-daemon --no-watch-fs :app:createDistributable || exit /b 1
rem The window may open on another desktop; the line tells that the application runs.
echo Running koppter...
app\build\compose\binaries\main\app\koppter\koppter.exe
if %errorlevel% equ 55 (set restarted=1& goto loop)
set code=%errorlevel%
echo koppter finished
exit /b %code%
