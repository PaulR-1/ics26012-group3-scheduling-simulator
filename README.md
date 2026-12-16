# Group 03 Operating Systems Simulator

> **Status:** the four algorithm files in `src/osfinals/` (`PriorityScheduler`, `RoundRobinScheduler`, `FcfsDiskScheduler`, `CScanDiskScheduler`) are placeholders until each one is added by pull request. Until all four are merged the app can't run those algorithms and `SchedulerChecks` fails.

One offline Java Swing application for non-preemptive Priority, Round Robin, disk FCFS, and C-SCAN. Java standard library only; no installation, network access, or extra libraries required. A desktop Java runtime 8 or later is required. A full JDK is needed to rebuild.

Download `SourceCode.zip` from this repository and extract it, or download `dist/OSFinals-Updated.jar` to run the application by itself. The ZIP includes the source, runnable application, build script, tests, and documentation.

## Launch

From a terminal in the extracted folder, with Java on PATH:

```powershell
java -jar dist/OSFinals-Updated.jar
```

On a lab computer with Java on PATH, after extracting SourceCode.zip:

```powershell
java -jar 'C:\path\to\extracted\dist\OSFinals-Updated.jar'
```

Do not run from inside the ZIP viewer. Extract the entire archive first. The JAR runs independently of the source files and README. There are no runtime data files to locate.

## Use the application

The main menu groups Priority and Round Robin under CPU Scheduling, and FCFS and C-SCAN under Disk Scheduling. About lists Torda (leader), Ancheta, Cariño, and Roa. Back returns to the menu; Exit closes the application.

For CPU scheduling, enter a process count and press **Apply Count**. Edit every table row: unique nonnegative numeric PID, arrival ≥ 0, burst > 0, and priority ≥ 0 when shown. The application displays PID 2 as P2. Round Robin has a positive quantum instead of a priority column. Press **Run**; an active cell edit is committed automatically. The output tabs contain a time-scaled Gantt chart, per-process metrics, and every exact interval. Times are integer time units; intervals include their start and exclude their end. Charts preserve separate RR slices and idle gaps. Hover a span for exact values. Scroll or use the interval table when labels are dense.

For disk scheduling, enter a positive disk size N, initial head, and comma-separated queue. Cylinders must lie in 0 through N−1. Spaces and line breaks around entries are accepted; blank entries, extra commas, and trailing commas are rejected. Repeated requests remain separate services. C-SCAN also has Up/Down. Press **Run** to see total movement, mean distance per input request, service order, a graph, and every movement step. Step 0 is the initial head. Endpoint travel is orange; wrap is dashed red and labeled. A request at the head still has its own visible service step.

Every module has **Load Sample Data**, **Reset / Clear**, and **Back**. Loading a sample fills editable inputs without running them. Changing inputs immediately clears the old output. Reset clears inputs and results, restores CPU count 3 and RR quantum 2, and restores disk N=200 and direction Up. Revisiting a module preserves its current form; rerunning replaces its results.

Supported workloads: 1–100 CPU processes; 1–1,000 disk requests; at most 5,000 RR execution slices. The slice limit is checked before simulation. Increase quantum or reduce bursts if exceeded. Input integers extend through 2,147,483,647, subject to these limits and cylinder bounds. Clocks, boundaries, metric sums, and movement totals use `long`. Averages use decimal division and round only for display. Small positive throughput uses scientific notation rather than displaying 0.00.

## Follow the four samples

These are the locally designed **Group 03 samples**, not facilitator-provided practice sets. All outputs are calculated from the editable inputs. Tests hold the independent expected answers separately from the application.

Context switches take no time. Lower priority number = higher priority.

**Priority (Practice Problem 2):** P1 (arrival 2, burst 3, priority 2), P2 (3, 2, 1), P3 (3, 4, 3), P4 (4, 6, 3), P5 (4, 1, 3). Nothing has arrived at zero, so Idle runs 0–2. At 2 only P1 is ready; its whole burst runs 2–5. P2 arrives at 3 with a higher priority but cannot interrupt it. At 5, P2 (priority 1) runs 5–7. At 7, P3, P4 and P5 all have priority 3; P3 arrived earliest and runs 7–11. At 11, P4 and P5 tie on priority and arrival 4; the lower PID makes P4 run 11–17, then P5 17–18.

**Round Robin:** P1 (arrival 2, burst 5), P2 (4, 2), P3 (4, 1); quantum 2. Idle runs 0–2, then P1 uses 2–4. At exactly 4, P2 and P3 join before P1 is requeued, giving P2, P3, P1. P2 finishes 4–6; P3 finishes 6–7; P1 runs 7–9 and then 9–10. Its first start remains 2. Consecutive P1 slices remain distinct in the chart and interval table.

| Algorithm / PID | Completion | Turnaround | Waiting | Response |
| --- | ---: | ---: | ---: | ---: |
| Priority P1 | 5 | 3 | 0 | 0 |
| Priority P2 | 7 | 4 | 2 | 2 |
| Priority P3 | 11 | 8 | 4 | 4 |
| Priority P4 | 17 | 13 | 7 | 7 |
| Priority P5 | 18 | 14 | 13 | 13 |
| RR P1 | 10 | 8 | 3 | 0 |
| RR P2 | 6 | 2 | 0 | 0 |
| RR P3 | 7 | 3 | 2 | 2 |

Turnaround = completion − arrival; waiting = turnaround − burst; response = first start − arrival. For example, RR P1 has turnaround 10−2=8, waiting 8−5=3, response 2−2=0. The result row and the chart come from the same `CpuResult`.

| Algorithm | Mean turnaround | Mean waiting | Mean response | Busy / elapsed | Utilization | Throughput |
| --- | ---: | ---: | ---: | --- | ---: | ---: |
| Priority | 8.40 | 5.20 | 5.20 | 16 / 18 | 88.89% | 0.28 processes/time unit |
| RR | 4.33 | 1.67 | 0.67 | 8 / 10 | 80.00% | 0.30 processes/time unit |

The two modules use different samples, so their numbers are not a head-to-head comparison. Neither sample establishes that one algorithm is always better.

Disk input: N=20, head=10, queue=12, 3, 3, 16, 8.

**FCFS:** Follow the original order: 10→12→3→3→16→8. Distances are 2, 9, 0, 13, 8; total 32 cylinders. Each request counts, including the zero-distance repeated 3. Mean = 32/5 = 6.40 cylinders/request. Separated duplicates keep their original positions in FCFS.

**C-SCAN Up:** Serve 12, then 16. Since lower requests remain, continue to physical endpoint 19 (3 cylinders), wrap to 0 (19 cylinders), then serve 3, 3, 8. Full path: 10→12→16→19→0→3→3→8. Distances: 2, 4, 3, 19, 3, 0, 5. Total 36; mean 36/5 = 7.20. Endpoint and wrap are movement steps, not requests. The two services at 3 remain separate points and rows.

**C-SCAN Down:** Serve 8, 3, 3; go to 0, wrap to 19, serve 16 then 12. Path: 10→8→3→3→0→19→16→12. Distances: 2, 5, 0, 3, 19, 3, 4. Again total 36 and mean 7.20. A one-sided queue stops at its last request without an extra endpoint trip. Requests at the starting head are served first; requests at a wrap landing endpoint get separate zero-distance service steps.

On this identical workload, FCFS travels 32 versus C-SCAN's 36. C-SCAN Up pays 3+19 cylinders for endpoint travel and wrap. The result's typed steps drive both the table and graph; no endpoint request is lost or counted twice.

## Source guide

All application classes are in `src/osfinals/` using one package:

| File | Responsibility |
| --- | --- |
| Main.java | Event-dispatch-thread startup, menu, navigation, About, Exit |
| CpuProcess.java / CpuResult.java | Immutable input fields, intervals, original-order metrics, common CPU formulas |
| DiskResult.java | Initial head, typed steps, service order, total and average distance |
| PriorityScheduler.java | Fixed-priority, non-preemptive selection with arrival and numeric PID tie breaks |
| RoundRobinScheduler.java | Arrival-sorted indexes, ordinary FIFO queue, remaining bursts, fresh state per call |
| FcfsDiskScheduler.java | One service per request in input order |
| CScanDiskScheduler.java | Head services, sorted sides, conditional endpoint and wrap, both directions |
| InputValidation.java | Shared integer/domain validation and workload limits; no Swing dependency |
| CpuPanel.java / DiskPanel.java | Parsing, controls, validation messages, result tables |
| GanttPanel.java / HeadPathPanel.java | Drawing from results; no scheduling inside painting |
| UiSupport.java | Small shared Swing helpers and display formatting |
| ResultSummary.java | Aligned metric columns, units, and readable long numeric values |
| test/osfinals/SchedulerChecks.java | Plain-Java calculation checks, sample expectations, edge cases and seeded invariants |
| test/osfinals/UiChecks.java | Swing control checks against JAR classes, form lifecycle and rendered captures |

Each algorithm exposes a static `simulate` method callable without opening a window. Input lists are not modified. Every run uses fresh local state. Algorithm owners remain pending group assignment.

## Build and verify

Tested on Windows with OpenJDK **25.0.3**, build `25.0.3+-15898627-b508.16`, using `D:\Android_studio\jbr\bin`. Source and bytecode target Java 8 through `--release 8`. Java 8 itself, the lab runtime, macOS, and Linux were not exercised. A desktop session is required for Swing checks.

From the project directory:

Replace the example JDK path with the `bin` folder of your own JDK (9 or later supports `--release`). The packaged application itself targets Java 8.

```powershell
.\build.ps1 -JdkBin 'D:\Android_studio\jbr\bin' -JarName OSFinals-Updated.jar -CheckGui
```

The script replaces only `build/classes` and `build/checks`, compiles application and tests, runs the calculation checks, creates `dist/OSFinals-Updated.jar`, and optionally runs the Swing checks. Java 25 reports that release 8 is obsolete; these are compatibility warnings, not compilation errors. No downloaded build tools are used.

`-JarName` selects the output filename (default `OSFinals.jar`). Use the explicit updated name in the command above while the older JAR is running. Close a running copy before trying to overwrite that same JAR file on Windows.

Equivalent explicit JDK commands, after creating fresh `build/classes`, `build/checks`, and `dist` directories:

```powershell
$jdkBin = 'D:\Android_studio\jbr\bin'
$appSources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
$testSources = @(Get-ChildItem test -Recurse -Filter '*.java' | ForEach-Object FullName)
& "$jdkBin/javac.exe" --release 8 -encoding UTF-8 -d build/classes @appSources
& "$jdkBin/javac.exe" --release 8 -encoding UTF-8 -cp build/classes -d build/checks @testSources
& "$jdkBin/java.exe" -cp 'build/classes;build/checks' osfinals.SchedulerChecks
& "$jdkBin/jar.exe" cfe dist/OSFinals-Updated.jar osfinals.Main -C build/classes .
& "$jdkBin/java.exe" -cp 'dist/OSFinals-Updated.jar;build/checks' osfinals.UiChecks evidence/ui
& "$jdkBin/jar.exe" tf dist/OSFinals-Updated.jar
```

Stop after any failing command. See `TEST_LOG.md` for recorded outcomes, outside-directory launch, ZIP extraction checks, and limitations. Historical raw evidence and captures are not included in this compact repository package. Running the build script creates fresh local evidence; Swing captures are component-rendered, not claims of manual user testing.

## Handoff and coursework

Repository: https://github.com/Jebi21/ics26012-group3-scheduling-simulator. No member contributions, signatures, or ownership have been invented. About uses the supplied surnames only.

`SourceCode.zip` contains `src/`, `test/`, the executable `dist/OSFinals-Updated.jar`, this README, build script, test log, and tool-use disclosure. Members should review and practise explaining and changing every line before deciding what may be submitted under their course rules. `TOOL_USE.md` records that Codex generated the implementation and tests; this must not be described as only learning/debugging assistance.

The group still supplies the actual member contributions, owner assignments, section, repository, signatures, independently prepared hand solutions, Letter-size illustrated **Documentation.pdf**, and member-presented **Presentation.mp4** (≤15 minutes, ≥720p), then performs the leader's submission. Those group-authored deliverables are not fabricated by this application build. The assessment rules in AGENTS.md remain applicable.

