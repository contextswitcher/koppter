///usr/bin/env jbang "$0" "$@" ; exit $?
// Checks a todo.txt file: jbang .jbang/KoppterLint.kt <path of the todo.txt file>
// [impl->dsn~lint-jbang~1]
// The sources are listed one by one, as jbang reads no pattern from a web address.
//KOTLIN 2.5.0
//JAVA 21+
//DEPS org.jetbrains.kotlinx:kotlinx-datetime-jvm:0.8.0
//DEPS com.charleskorn.kaml:kaml-jvm:0.104.0
//DEPS org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.13.0
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/caldav/CalDav.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/latex/Latex.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/outlook/Outlook.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/outlook/OutlookCalendar.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/BusyTimes.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/CalendarTxt.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/Family.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/Holidays.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/Ics.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/Lanes.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/Planner.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/SidelinedEvents.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/TimeLog.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/plan/TimeMaps.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/ConfigFile.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/KeyValueStorage.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/Settings.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/SharedLists.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/TaskFlow.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/TodoStorage.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/storage/Zip.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/sync/LineMerge.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/sync/TaskHistory.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Archive.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/ContextSwitcherSync.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/ContextSwitcherTask.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/DatePhrase.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Dependencies.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Expiry.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Filter.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Grouping.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/IceRecur.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Links.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Lint.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Periods.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/PriorityNames.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/ProjectContexts.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Query.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Recurrence.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/ShareAction.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Task.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/TaskLink.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Templates.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/TodoFile.kt
//SOURCES ../core/src/commonMain/kotlin/io/github/koppor/koppter/todotxt/Urgency.kt
//SOURCES ../core/src/jvmMain/kotlin/io/github/koppor/koppter/storage/LintFiles.kt

import io.github.koppor.koppter.storage.lintMain

fun main(args: Array<String>) = lintMain(args)
