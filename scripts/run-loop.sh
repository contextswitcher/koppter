#!/bin/sh
# Runs koppter from this checkout until it is quit.
# The exit code 55 means that "Restart to update" was clicked: pull, build and start again.
# Any other exit code ends the loop.
set -e
restarted=
cd "$(dirname "$0")/.."
while :; do
    # Without a network, the application starts as it is.
    git pull --no-rebase || echo "run-loop: not pulled, starting what is here" >&2
    # The news of the changelog, if jbang is there; after "Restart to update", the application has shown them
    # already, so they are only printed, which marks them as seen. "Cancel" in the window ends the loop.
    if command -v jbang >/dev/null 2>&1; then
        if [ -n "$restarted" ]; then
            jbang changelog-news@koppor/changelog-news --stdout || true
        else
            # Only its exit code 1 is "Cancel"; a failure of jbang itself, such as an untrusted source, starts koppter.
            news=0
            jbang changelog-news@koppor/changelog-news --icon app/src/desktopMain/resources/koppter.png || news=$?
            if [ "$news" -eq 1 ]; then
                echo "koppter not started"
                exit 0
            fi
        fi
    fi
    # Tells the application which commit it runs, and that its exit with 55 starts it again.
    KOPPTER_RUN_LOOP=$(git rev-parse HEAD)
    export KOPPTER_RUN_LOOP
    # No file system watching: it starts by listing every mount and can hang on an unreachable network one.
    # No daemon: the next build is a restart away, so an idle one would only hold memory.
    ./gradlew --no-daemon --no-watch-fs :app:createDistributable
    # The window may open on another desktop; the line tells that the application runs.
    echo "Running koppter..."
    set +e
    if [ "$(uname -s)" = Darwin ]; then
        app/build/compose/binaries/main/app/koppter.app/Contents/MacOS/koppter
    else
        app/build/compose/binaries/main/app/koppter/bin/koppter
    fi
    code=$?
    set -e
    if [ "$code" -ne 55 ]; then
        echo "koppter finished"
        exit "$code"
    fi
    restarted=1
done
