# Actual build and test record

## Current design update — 1 December 2026

The sections below this update record the initial release. The current application is `dist/OSFinals-Updated.jar`, SHA-256 `DE79C58F356A8095C07BDCDCADB1A073D3EE8DC4BAD9C132D78820A0B7043D30`. Current `evidence/ui/` captures show the revised design.

Requested fixes: smaller controls and chart blocks, aligned numbers, a simpler polished interface, and finding/downloading the frontend skill. Anthropic's frontend-design skill was downloaded to `tooling/skills/frontend-design`, statically scanned (0/100, no findings, no executable scripts), read, and used as design guidance. No application dependency was added.

Changes: one standard Swing theme with a 13-point logical font, compact menu choices, a blue Run button, centered numeric cells/editors, equal metric columns, wider numeric fields, and smaller timeline bars. Gantt boundaries now share one baseline; close labels are omitted only in dense charts, with exact intervals retained in the table. Small workloads use a compact plot width. Charts fill their white viewport rather than leaving a gray strip. Disk cylinder labels are right-aligned and step labels centered; repeated cylinder-scale ticks for very small disks are suppressed. Long summary values shrink within their column and retain full-value tooltips.

Verification command: `./build.ps1 -JarName OSFinals-Updated.jar -CheckGui`. **46,801 calculation assertions and 300 Swing assertions passed.** Current transcript: `evidence/design-build.txt`. All scheduling calculations remain the same. Later update: the Priority module's sample is now Practice Problem 2 (five processes, elapsed 18); its current check counts are in the next section. Representative full-size, minimum-size, wide-value, table and C-SCAN images were visually reviewed. At 900×680 the sample's time labels remain visible on one line; additional chart help may require scrolling.

The first packaging attempt reproduced a Windows file lock because the previous `dist/OSFinals.jar` was open. The exact exception is retained in `evidence/design-build-locked-jar.txt`. The current build supports `-JarName`, and the updated artifact uses a separate filename without closing the user's existing session. The initial build's old hash and launch evidence remain historical below.

The refreshed SourceCode.zip packages the updated JAR, source, README, build script, tests, evidence, and the downloaded skill with its license. The revised ZIP's extraction/hash and runner results are recorded in `evidence/design-package-verification.txt` in the working folder.

Executed by Codex on 1 December 2026, Asia/Shanghai. Results below describe actual tool runs, not member demonstrations or facilitator verification. See TOOL_USE.md for authorship and assistance disclosure.

## Environment and release

- Windows desktop; `.NET Environment.OSVersion` reports Microsoft Windows NT 10.0.26300.0. A CIM query for the marketing edition was unavailable; no edition is inferred.
- OpenJDK 25.0.3, runtime `25.0.3+-15898627-b508.16`, compiler 25.0.3; JDK directory `D:\Android_studio\jbr\bin`.
- `javac --release 8 -encoding UTF-8`; `javap -verbose` confirmed class major version **52**. Java 25 emits obsolete-release warnings but compilation succeeds.
- `jar cfe dist/OSFinals.jar osfinals.Main -C build/classes .`; `jar tf` showed the manifest and all application classes, with no external libraries or test classes.
- Release JAR SHA-256: `F6150CF921ECA8AF08A434996D62C72BBB780B31FC17A14BE30BCBE9C731E45C`.
- Final application build: `./build.ps1 -CheckGui`. Raw transcript: `evidence/release-build.txt`.

## Calculation checks

`SchedulerChecks` finished with **29 reported cases and 46,882 assertions, all passed**. Raw expected/observed output: `evidence/calculation-tests.txt`. In addition to the sequences below, assertions compare every sample per-process completion, turnaround, waiting and response, every disk step's distance and type, averages, utilization, throughput, and original input order for metric rows.

| Workload | Expected | Observed | Result |
| --- | --- | --- | --- |
| Priority CPU sample (Practice Problem 2) | Idle 0–2; P1 2–5; P2 5–7; P3 7–11; P4 11–17; P5 17–18. P1=(5,3,0,0), P2=(7,4,2,2), P3=(11,8,4,4), P4=(17,13,7,7), P5=(18,14,13,13) | Exact sequence and all tuples matched | PASS |
| Priority on RR sample | Idle 0–2; P1 2–7; P2 7–9; P3 9–10. P1=(7,5,0,0), P2=(9,5,3,3), P3=(10,6,5,5) | Exact sequence and all tuples matched | PASS |
| RR sample, quantum 2 | Idle 0–2; P1 2–4; P2 4–6; P3 6–7; P1 7–9; P1 9–10. P1=(10,8,3,0), P2=(6,2,0,0), P3=(7,3,2,2) | Exact sequence and all tuples matched | PASS |
| CPU sample summaries | Priority sample means 8.4/5.2/5.2, busy 16, elapsed 18, utilization 88.89%, throughput 5/18; RR 4.333333/1.666667/0.666667, busy 8, elapsed 10, utilization 80%, throughput 0.3 | Matched within 1e−9 for decimal values; integers exact | PASS |
| Reversed CPU sample rows / repeat calls | Same execution order; metric rows retain entered order; fresh-state reruns agree | Matched | PASS |
| P10 before P2, both arrival 0/burst 1/priority 3 | Numeric tie: P2 0–1, P10 1–2 in both CPU algorithms | Matched | PASS |
| Priority P1=(0,4,2), P2=(1,1,0), P3=(7,1,0) | P1 0–4, P2 4–5, Idle 5–7, P3 7–8; busy 6, utilization 75% | Matched; the higher-priority arrival did not interrupt P1 | PASS |
| Same gap input with RR quantum 10 | Same internal idle span 5–7 | Matched | PASS |
| RR P1=(0,5), P2=(1,1), P3=(2,1), q=2 | P1 0–2, P2 2–3, P3 3–4, P1 4–6, P1 6–7; P1 waiting 2, response 0 | Matched; arrivals during and exactly at the end precede P1 | PASS |
| Single P4 arrival 3/burst 3 | Priority and RR q=10: Idle 0–3, P4 3–6; RR q=1 retains 3 slices; completion 6, waiting/response 0, utilization 50% | Matched | PASS |
| Ten descending input PIDs, unit bursts at 0 | Both CPU algorithms run numeric PID order; elapsed 10, mean waiting/response 4.5, utilization 100% | Matched | PASS |
| CPU arrival/burst Integer.MAX_VALUE; PID 0 also present | Elapsed 6,442,450,941; Idle and P0 distinct; no 32-bit wrap | Matched in both CPU algorithms | PASS |
| FCFS disk sample | Service 12,3,3,16,8; path 10,12,3,3,16,8; distances 2,9,0,13,8; total 32; mean 6.4 | Matched | PASS |
| C-SCAN Up sample | Service 12,16,3,3,8; path 10,12,16,19,0,3,3,8; distances 2,4,3,19,3,0,5; total 36; mean 7.2 | Matched; endpoint and wrap types correct | PASS |
| C-SCAN Down sample | Service 8,3,3,16,12; path 10,8,3,3,0,19,16,12; distances 2,5,0,3,19,3,4; total 36; mean 7.2 | Matched | PASS |
| FCFS head 6, queue 6,9,6 | Distances 0,3,3; total 6; mean 2 | Matched; separated duplicate preserved | PASS |
| FCFS N=200/head199/queue0,0,199 | Distances 199,0,199; total 398; mean 398/3 | Matched | PASS |
| C-SCAN Up N=10/head9/queue0,0,9 | Service 9,0,0; types Service,Wrap,Service,Service; total 9, mean 3 | Matched; no redundant departure step, landing services visible | PASS |
| Mirrored C-SCAN Down head0/queue9,0,9 | Service 0,9,9; same type structure and total 9 | Matched | PASS |
| C-SCAN one side Down head6/queue4,2 | Path 6,4,2; total4; stop at2 | Matched; no extra trip | PASS |
| C-SCAN one side Up head6/queue7,9 | Path6,7,9; total3 | Matched | PASS |
| C-SCAN Up head5/queue0,9/N10 | Path5,9,0,0; service9,0; total13 | Matched; departure endpoint request and landing endpoint service distinct | PASS |
| Single request at head, both directions; single FCFS request away | Zero movement at head; FCFS 6→2 costs4 | Matched | PASS |
| N=1, head0, twenty zeros | All three disk modes have twenty services, twenty steps, zero total | Matched | PASS |
| FCFS large disk distances | Total6,442,450,938 | Matched | PASS |
| 17 invalid calculation/parser cases | Blank/nonnumeric/oversized/negative integers, empty lists, duplicate PID, zero burst/quantum/size, negative priority, invalid cylinders, count limits, impractical RR trace rejected | All rejected with nonempty readable messages; trimmed integer accepted | PASS |
| 100 seeded workloads per mode | 200 CPU results: time continuity, burst conservation, no execution before arrival, formulas. 300 disk results: path continuity, sum of distances, input multiplicity, correct denominator | All invariants passed | PASS |

The seeded checks are invariants, not an independent optimality proof or a second complete scheduler implementation. Explicit expected sequences test the specified scheduling decisions.

## Swing checks and visual review

`UiChecks` loaded the actual application classes from `dist/OSFinals.jar`, created the normal window, and operated real buttons, table editors, text fields and tabs on the event dispatch thread. **300 assertions passed.** This is programmatic application testing, not a claim that a human manually entered every case.

| Screen checks | Expected | Observed | Result |
| --- | --- | --- | --- |
| Menu, Back, Exit, About | Four grouped modules, working navigation/close; supplied roster including Cariño | Matched; About captured and inspected | PASS |
| Fresh manual-form values in all four modules | CPU P4 arrival3/burst3 completes6; FCFS head6 queue6,9,6 totals6; C-SCAN same queue totals3 | Matched without sample loading | PASS |
| All editable samples | Counts, tables, totals, means and display rounding match calculation results; chart has same result object | Matched; chart/metrics/interval or step/order captures saved | PASS |
| Edit after successful run | Clear stale chart, summary and tables; rerun recomputes | RR sample P1 burst5→6 makes elapsed10→11; Priority sample P1 burst3→6 makes elapsed18→21; FCFS last8→9 makes32→31; C-SCAN Up last8→9 makes36→37 | PASS |
| Active CPU cell editing | Clear stale output when editing begins; Run commits active text before parsing | Matched | PASS |
| CPU errors | Specific row/field message; form stays editable; corrected input runs | Blank, word, negative, zero and overflow burst; duplicate PID; negative arrival/priority; count mismatch; invalid/too-large count; zero quantum; excess slices all rejected | PASS |
| Disk errors | Specific request/field/range message; old outputs absent; corrected queue runs | Blank, word, negative, out-of-range and overflow requests; trailing/extra commas; invalid size/head; 1,001 requests all rejected | PASS |
| Defaults and reruns | Reset restores applicable defaults and empties results; Back/reentry adds no duplicate rows | Matched in all four modules | PASS |
| Both sweep directions / N=1 | Down sample total36, begins8; twenty zeros stay visible at N1 | Matched | PASS |
| Required capacities | Ten CPU jobs yield elapsed10/meanwaiting4.5; twenty disk requests accepted | Matched | PASS |
| Supported maxima | 100 CPU processes; RR 5,000 slices; 1,000 requests per disk mode stay practical | Passed; release compute+paint observations: Priority46ms, RR66ms, FCFS68ms, C-SCAN52ms | PASS |
| Wide inputs and long labels | Large PIDs/clocks render; small throughput stays positive; disk totals exceed 32-bit safely | Matched; `*-wide-values.png` captures saved | PASS |
| Resize | 900×680 and 1180×850 usable with scrolling and exact tables | Captured and visually inspected representative screens; charts scroll at minimum size | PASS |

PNG evidence is under `evidence/ui/` and `evidence/extracted-ui/`: menu, About, each blank form, each sample chart and result table, representative validation, minimum size, capacities, single-cylinder disk, wide inputs. These images were rendered with Swing `paintAll` from the packaged classes. Codex visually reviewed CPU chart bounds, adjacent RR slices, metric tables, C-SCAN wrap labeling, error messages, and the accented roster. The first capture revealed clipped headings; left alignment and full-width labels corrected them, and refreshed captures were inspected.

## Retained failures and corrections

1. The first outside-directory test command used relative **compile** paths while already in `D:\`. Javac reported `file not found: test\osfinals\UiChecks.java`. Absolute project paths corrected the command; compilation and execution then passed. This was a command-path error.
2. The first GUI suite expected C-SCAN to total6 on head6/queue6,9,6. The requirement serves both head requests first, producing service6,6,9 and total3. The test expectation was wrong; it was corrected to3, while FCFS retains6. Original failing output: `evidence/ui-tests-first-failure.txt`. The corrected entire GUI suite passed.
3. An added wide-total GUI check used head0 with only upward requests and incorrectly assumed C-SCAN's movement would exceed Integer.MAX_VALUE. A one-sided sweep needs no wrap and totals2,147,483,646. The test was changed to head1 and Up with requests on both sides, which requires a wrap and totals4,294,967,291. Retained output: `evidence/ui-tests-wide-case-failure.txt`. The corrected suite passed300 assertions. No algorithm changes were needed for either C-SCAN expectation error.

## Outside-directory and extracted-package verification

From working directory **`D:\`**, the release was launched with:

```powershell
& 'D:\Android_studio\jbr\bin\java.exe' -jar 'D:\OSFinals\dist\OSFinals.jar'
```

Codex activated the desktop window with the computer-use skill and clicked Priority → Load Sample Data → Run. The normal menu and sample result were observed, including idle0–2, P1/P2/P3, elapsed10, 80%, and0.30 throughput. The window was closed.

A ZIP candidate containing src/test/dist/README/build instructions/evidence was created and extracted to `D:\OSFinals\build\package-check`. Its JAR hash matched the release. The tests **from the extracted `test/` directory** were compiled against the extracted JAR, then both runners were executed with working directory `D:\`:

```powershell
& 'D:\Android_studio\jbr\bin\java.exe' -cp 'D:\OSFinals\build\package-check\dist\OSFinals.jar;D:\OSFinals\build\package-check\test-classes' osfinals.SchedulerChecks
& 'D:\Android_studio\jbr\bin\java.exe' -cp 'D:\OSFinals\build\package-check\dist\OSFinals.jar;D:\OSFinals\build\package-check\test-classes' osfinals.UiChecks 'D:\OSFinals\evidence\extracted-ui'
& 'D:\Android_studio\jbr\bin\java.exe' -jar 'D:\OSFinals\build\package-check\dist\OSFinals.jar'
```

Observed: calculation46,801 assertions passed, Swing300 assertions passed. Raw files: `evidence/extracted-calculation-tests.txt` and `evidence/extracted-ui-tests.txt`. Extracted maximum-workload compute+paint observations were58/83/81/59ms for Priority/RR/FCFS/C-SCAN.

For the extracted `java -jar` desktop smoke test, Codex clicked each of the four modules, Load Sample Data, Run and Back. Priority and RR timelines matched the sequences above; FCFS displayed32/6.40 and consecutive duplicate points; C-SCAN Up displayed36/7.20 and separately labeled endpoint and wrap. Its step table showed endpoint16→19 distance3 and wrap19→0 distance19. The window was closed after all four checks. No source directory, loose classes or external service was required by the running JAR.

The final `SourceCode.zip` adds the completed test log and milestone record to that verified application. Final extraction/hash verification and repeat runner output are recorded in `evidence/final-package-verification.txt` in the working folder. Application/test sources and JAR match the previously tested copy; documentation additions do not change the application.

## Limits and group follow-up

No reproducible application calculation or control failure remains in the exercised cases. Testing was on this Windows/JDK25 desktop only. Java8 runtime behavior, the actual lab runtime, other operating systems, other display scales, assistive technologies and unseen defense workloads remain unverified. Fonts and screen sizes may differ on other machines; precise tables remain available for dense charts.

No network APIs or external dependencies exist in the application; it was exercised without using a service. The host network adapter was not disabled for a separate network-isolation experiment.

Member algorithm ownership, section, full names if required, repository URL, contributions, signatures, hand solutions, Documentation.pdf and member-recorded Presentation.mp4 remain for the group. No source authorship or contribution is assigned to members by this test record.
