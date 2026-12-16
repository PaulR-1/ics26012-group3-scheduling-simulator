package osfinals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class SchedulerChecks {
    private static int assertions;
    private static int cases;

    public static void main(String[] args) {
        checkCpuSamples();
        checkCpuEdges();
        checkDiskSamples();
        checkDiskEdges();
        checkValidation();
        checkGeneratedWorkloads();
        System.out.println("PASS: " + cases + " cases; " + assertions + " assertions.");
    }

    private static List<CpuProcess> cpuSample() {
        return Arrays.asList(new CpuProcess(1, 2, 5, 2), new CpuProcess(2, 4, 2, 1),
                new CpuProcess(3, 4, 1, 1));
    }

    // Practice Problem 2, the Priority module's Load Sample Data.
    private static List<CpuProcess> prioritySample() {
        return Arrays.asList(new CpuProcess(1, 2, 3, 2), new CpuProcess(2, 3, 2, 1),
                new CpuProcess(3, 3, 4, 3), new CpuProcess(4, 4, 6, 3), new CpuProcess(5, 4, 1, 3));
    }

    private static void checkCpuSamples() {
        checkCpu("Priority sample (Practice Problem 2)", PriorityScheduler.simulate(prioritySample()),
                "Idle:0-2 P1:2-5 P2:5-7 P3:7-11 P4:11-17 P5:17-18",
                new long[][] {{5, 3, 0, 0}, {7, 4, 2, 2}, {11, 8, 4, 4}, {17, 13, 7, 7}, {18, 14, 13, 13}},
                42.0 / 5, 26.0 / 5, 26.0 / 5, 16.0 / 18 * 100, 5.0 / 18);
        List<CpuProcess> reversedPriority = new ArrayList<CpuProcess>(prioritySample());
        Collections.reverse(reversedPriority);
        equal("Priority sample unsorted rows", trace(PriorityScheduler.simulate(prioritySample())),
                trace(PriorityScheduler.simulate(reversedPriority)));
        CpuResult priority = PriorityScheduler.simulate(cpuSample());
        checkCpu("Priority on RR sample", priority, "Idle:0-2 P1:2-7 P2:7-9 P3:9-10",
                new long[][] {{7, 5, 0, 0}, {9, 5, 3, 3}, {10, 6, 5, 5}},
                16.0 / 3, 8.0 / 3, 8.0 / 3, 80, 0.3);
        CpuResult robin = RoundRobinScheduler.simulate(cpuSample(), 2);
        checkCpu("RR sample / exact boundary", robin,
                "Idle:0-2 P1:2-4 P2:4-6 P3:6-7 P1:7-9 P1:9-10",
                new long[][] {{10, 8, 3, 0}, {6, 2, 0, 0}, {7, 3, 2, 2}},
                13.0 / 3, 5.0 / 3, 2.0 / 3, 80, 0.3);
        List<CpuProcess> reversed = new ArrayList<CpuProcess>(cpuSample());
        Collections.reverse(reversed);
        equal("Priority unsorted rows", trace(priority), trace(PriorityScheduler.simulate(reversed)));
        equal("RR unsorted rows", trace(robin), trace(RoundRobinScheduler.simulate(reversed, 2)));
        equal("RR repeat run", trace(robin), trace(RoundRobinScheduler.simulate(cpuSample(), 2)));
        equal("Priority original row order", 3, PriorityScheduler.simulate(reversed).metrics.get(0).process.pid);
        report("Unsorted rows and fresh reruns", "same execution; original metric row order", "matched");
    }

    private static void checkCpuEdges() {
        List<CpuProcess> ties = Arrays.asList(new CpuProcess(10, 0, 1, 3), new CpuProcess(2, 0, 1, 3));
        equal("Priority numeric PID", "P2:0-1 P10:1-2", trace(PriorityScheduler.simulate(ties)));
        equal("RR numeric PID", "P2:0-1 P10:1-2", trace(RoundRobinScheduler.simulate(ties, 1)));
        report("Simultaneous P10/P2", "P2 then P10", "P2 then P10 (both CPU algorithms)");

        List<CpuProcess> gaps = Arrays.asList(new CpuProcess(1, 0, 4, 2), new CpuProcess(2, 1, 1, 0),
                new CpuProcess(3, 7, 1, 0));
        CpuResult result = PriorityScheduler.simulate(gaps);
        equal("Non-preemption and idle", "P1:0-4 P2:4-5 Idle:5-7 P3:7-8", trace(result));
        near("Gap utilization", 75, result.utilization);
        checkCpuInvariants(result);
        report("Priority higher-priority arrival / idle", "P1 completes at 4; idle 5-7; 75%", trace(result) + "; 75%");
        CpuResult rrGap = RoundRobinScheduler.simulate(gaps, 10);
        equal("RR internal idle", "P1:0-4 P2:4-5 Idle:5-7 P3:7-8", trace(rrGap));
        checkCpuInvariants(rrGap);

        List<CpuProcess> boundary = Arrays.asList(new CpuProcess(1, 0, 5, 0), new CpuProcess(2, 1, 1, 0),
                new CpuProcess(3, 2, 1, 0));
        result = RoundRobinScheduler.simulate(boundary, 2);
        equal("RR arrivals during and at end", "P1:0-2 P2:2-3 P3:3-4 P1:4-6 P1:6-7", trace(result));
        equal("RR first response retained", 0L, result.metrics.get(0).response);
        equal("RR P1 waiting", 2L, result.metrics.get(0).waiting);
        checkCpuInvariants(result);
        report("RR arrivals during/end of slice", "P1 P2 P3 P1 P1; P1 waiting 2", trace(result) + "; waiting 2");

        List<CpuProcess> single = Arrays.asList(new CpuProcess(4, 3, 3, 0));
        checkCpu("Priority single", PriorityScheduler.simulate(single), "Idle:0-3 P4:3-6",
                new long[][] {{6, 3, 0, 0}}, 3, 0, 0, 50, 1.0 / 6);
        checkCpu("RR quantum 1", RoundRobinScheduler.simulate(single, 1), "Idle:0-3 P4:3-4 P4:4-5 P4:5-6",
                new long[][] {{6, 3, 0, 0}}, 3, 0, 0, 50, 1.0 / 6);
        checkCpu("RR large quantum", RoundRobinScheduler.simulate(single, 10), "Idle:0-3 P4:3-6",
                new long[][] {{6, 3, 0, 0}}, 3, 0, 0, 50, 1.0 / 6);

        List<CpuProcess> ten = new ArrayList<CpuProcess>();
        for (int i = 10; i >= 1; i--) {
            ten.add(new CpuProcess(i, 0, 1, 0));
        }
        for (CpuResult cpu : Arrays.asList(PriorityScheduler.simulate(ten), RoundRobinScheduler.simulate(ten, 1))) {
            equal("Ten completion", 10L, cpu.elapsedTime);
            near("Ten waiting", 4.5, cpu.averageWaiting);
            near("Ten response", 4.5, cpu.averageResponse);
            near("Ten utilization", 100, cpu.utilization);
            for (int i = 0; i < 10; i++) {
                equal("Ten PID order", Integer.valueOf(i + 1), cpu.intervals.get(i).pid);
            }
            checkCpuInvariants(cpu);
        }
        report("10 processes both CPU algorithms", "numeric order; elapsed 10; means 4.50; 100%", "matched");

        List<CpuProcess> wide = Arrays.asList(new CpuProcess(0, Integer.MAX_VALUE, Integer.MAX_VALUE, 0),
                new CpuProcess(2, Integer.MAX_VALUE, Integer.MAX_VALUE, 0));
        for (CpuResult cpu : Arrays.asList(PriorityScheduler.simulate(wide),
                RoundRobinScheduler.simulate(wide, Integer.MAX_VALUE))) {
            equal("Wide elapsed", 6442450941L, cpu.elapsedTime);
            checkCpuInvariants(cpu);
        }
        report("Wide CPU arithmetic / PID zero", "elapsed 6442450941; idle distinct from P0", "matched");
    }

    private static void checkDiskSamples() {
        List<Integer> queue = Arrays.asList(12, 3, 3, 16, 8);
        checkDisk("FCFS sample", FcfsDiskScheduler.simulate(queue, 10, 20), "12,3,3,16,8",
                "10,12,3,3,16,8", "2,9,0,13,8", "S,S,S,S,S", 32, 6.4);
        checkDisk("C-SCAN up sample", CScanDiskScheduler.simulate(queue, 10, 20, true), "12,16,3,3,8",
                "10,12,16,19,0,3,3,8", "2,4,3,19,3,0,5", "S,S,E,W,S,S,S", 36, 7.2);
        checkDisk("C-SCAN down sample", CScanDiskScheduler.simulate(queue, 10, 20, false), "8,3,3,16,12",
                "10,8,3,3,0,19,16,12", "2,5,0,3,19,3,4", "S,S,S,E,W,S,S", 36, 7.2);
        equal("Unchanged queue", Arrays.asList(12, 3, 3, 16, 8), queue);
    }

    private static void checkDiskEdges() {
        checkDisk("FCFS separated duplicates", FcfsDiskScheduler.simulate(Arrays.asList(6, 9, 6), 6, 20),
                "6,9,6", "6,6,9,6", "0,3,3", "S,S,S", 6, 2);
        checkDisk("FCFS endpoints", FcfsDiskScheduler.simulate(Arrays.asList(0, 0, 199), 199, 200),
                "0,0,199", "199,0,0,199", "199,0,199", "S,S,S", 398, 398.0 / 3);
        checkDisk("C-SCAN head/landing endpoint", CScanDiskScheduler.simulate(Arrays.asList(0, 0, 9), 9, 10, true),
                "9,0,0", "9,9,0,0,0", "0,9,0,0", "S,W,S,S", 9, 3);
        checkDisk("C-SCAN down landing endpoint", CScanDiskScheduler.simulate(Arrays.asList(9, 0, 9), 0, 10, false),
                "0,9,9", "0,0,9,9,9", "0,9,0,0", "S,W,S,S", 9, 3);
        checkDisk("C-SCAN one side down", CScanDiskScheduler.simulate(Arrays.asList(4, 2), 6, 10, false),
                "4,2", "6,4,2", "2,2", "S,S", 4, 2);
        checkDisk("C-SCAN one side up", CScanDiskScheduler.simulate(Arrays.asList(7, 9), 6, 10, true),
                "7,9", "6,7,9", "1,2", "S,S", 3, 1.5);
        checkDisk("C-SCAN both endpoints", CScanDiskScheduler.simulate(Arrays.asList(0, 9), 5, 10, true),
                "9,0", "5,9,0,0", "4,9,0", "S,W,S", 13, 6.5);
        for (boolean up : new boolean[] {true, false}) {
            DiskResult single = CScanDiskScheduler.simulate(Arrays.asList(5), 5, 10, up);
            checkDisk("C-SCAN single at head " + up, single, "5", "5,5", "0", "S", 0, 0);
        }
        checkDisk("FCFS single", FcfsDiskScheduler.simulate(Arrays.asList(2), 6, 10),
                "2", "6,2", "4", "S", 4, 4);
        List<Integer> zeros = new ArrayList<Integer>();
        for (int i = 0; i < 20; i++) {
            zeros.add(0);
        }
        for (DiskResult disk : Arrays.asList(FcfsDiskScheduler.simulate(zeros, 0, 1),
                CScanDiskScheduler.simulate(zeros, 0, 1, true), CScanDiskScheduler.simulate(zeros, 0, 1, false))) {
            equal("N=1 request count", 20, disk.requestCount);
            equal("N=1 total", 0L, disk.totalMovement);
            equal("N=1 path services", 20, disk.steps.size());
            checkDiskInvariants(disk, zeros);
        }
        report("20 requests / N=1 / all disk modes", "20 services; zero movement; no wrap", "matched");
        DiskResult wide = FcfsDiskScheduler.simulate(Arrays.asList(2147483646, 0, 2147483646), 0, Integer.MAX_VALUE);
        equal("Wide disk total", 6442450938L, wide.totalMovement);
        report("Wide disk arithmetic", "6442450938 cylinders", wide.totalMovement);
    }

    private static void checkValidation() {
        expectInvalid("blank", () -> InputValidation.getValidInteger("", "Burst", 1, Integer.MAX_VALUE));
        expectInvalid("nonnumeric", () -> InputValidation.getValidInteger("abc", "Burst", 1, Integer.MAX_VALUE));
        expectInvalid("oversized integer", () -> InputValidation.getValidInteger("2147483648", "Burst", 1, Integer.MAX_VALUE));
        expectInvalid("negative", () -> InputValidation.getValidInteger("-1", "Arrival", 0, Integer.MAX_VALUE));
        equal("Whitespace accepted", 2, InputValidation.getValidInteger(" 2 ", "PID", 0, Integer.MAX_VALUE));
        expectInvalid("empty CPU", () -> PriorityScheduler.simulate(new ArrayList<CpuProcess>()));
        expectInvalid("duplicate PID", () -> PriorityScheduler.simulate(Arrays.asList(new CpuProcess(2, 0, 1, 0), new CpuProcess(2, 1, 2, 0))));
        expectInvalid("zero burst", () -> RoundRobinScheduler.simulate(Arrays.asList(new CpuProcess(1, 0, 0, 0)), 1));
        expectInvalid("negative priority", () -> PriorityScheduler.simulate(Arrays.asList(new CpuProcess(1, 0, 1, -1))));
        expectInvalid("zero quantum", () -> RoundRobinScheduler.simulate(cpuSample(), 0));
        expectInvalid("impractical trace", () -> RoundRobinScheduler.simulate(Arrays.asList(new CpuProcess(1, 0, Integer.MAX_VALUE, 0)), 1));
        expectInvalid("zero size", () -> FcfsDiskScheduler.simulate(Arrays.asList(0), 0, 0));
        expectInvalid("head outside", () -> CScanDiskScheduler.simulate(Arrays.asList(0), 20, 20, true));
        expectInvalid("request outside", () -> FcfsDiskScheduler.simulate(Arrays.asList(20), 0, 20));
        expectInvalid("negative request", () -> CScanDiskScheduler.simulate(Arrays.asList(-1), 0, 20, false));
        expectInvalid("empty disk", () -> FcfsDiskScheduler.simulate(new ArrayList<Integer>(), 0, 20));
        List<Integer> tooMany = new ArrayList<Integer>(Collections.nCopies(1001, 0));
        expectInvalid("too many requests", () -> FcfsDiskScheduler.simulate(tooMany, 0, 20));
        List<CpuProcess> tooManyProcesses = new ArrayList<CpuProcess>();
        for (int i = 0; i < 101; i++) {
            tooManyProcesses.add(new CpuProcess(i, 0, 1, 0));
        }
        expectInvalid("too many processes", () -> PriorityScheduler.simulate(tooManyProcesses));
        report("Validation", "17 rejected cases; trimmed input accepted", "matched");
    }

    private static void checkGeneratedWorkloads() {
        Random random = new Random(302026);
        for (int run = 0; run < 100; run++) {
            List<CpuProcess> processes = new ArrayList<CpuProcess>();
            for (int i = 0; i < 10; i++) {
                processes.add(new CpuProcess(i, random.nextInt(40), 1 + random.nextInt(12), random.nextInt(5)));
            }
            checkCpuInvariants(PriorityScheduler.simulate(processes));
            checkCpuInvariants(RoundRobinScheduler.simulate(processes, 1 + random.nextInt(8)));
            List<Integer> requests = new ArrayList<Integer>();
            for (int i = 0; i < 20; i++) {
                requests.add(random.nextInt(20));
            }
            int head = random.nextInt(20);
            checkDiskInvariants(FcfsDiskScheduler.simulate(requests, head, 20), requests);
            checkDiskInvariants(CScanDiskScheduler.simulate(requests, head, 20, true), requests);
            checkDiskInvariants(CScanDiskScheduler.simulate(requests, head, 20, false), requests);
        }
        report("100 seeded workloads per mode", "CPU conservation/metrics; disk continuity/request multiplicity/distance", "all matched");
    }

    private static void checkCpu(String name, CpuResult result, String expectedTrace, long[][] rows,
            double turnaround, double waiting, double response, double utilization, double throughput) {
        equal(name + " trace", expectedTrace, trace(result));
        for (int i = 0; i < rows.length; i++) {
            CpuResult.Metrics row = result.metrics.get(i);
            equal(name + " completion row " + i, rows[i][0], row.completion);
            equal(name + " turnaround row " + i, rows[i][1], row.turnaround);
            equal(name + " waiting row " + i, rows[i][2], row.waiting);
            equal(name + " response row " + i, rows[i][3], row.response);
        }
        near(name + " mean turnaround", turnaround, result.averageTurnaround);
        near(name + " mean waiting", waiting, result.averageWaiting);
        near(name + " mean response", response, result.averageResponse);
        near(name + " utilization", utilization, result.utilization);
        near(name + " throughput", throughput, result.throughput);
        checkCpuInvariants(result);
        report(name, expectedTrace + "; means " + turnaround + "/" + waiting + "/" + response,
                trace(result) + "; means " + result.averageTurnaround + "/" + result.averageWaiting + "/" + result.averageResponse);
    }

    private static void checkDisk(String name, DiskResult result, String order, String path,
            String distances, String types, long total, double average) {
        equal(name + " order", order, join(result.serviceOrder));
        List<Integer> positions = new ArrayList<Integer>();
        List<Long> movement = new ArrayList<Long>();
        List<String> reasons = new ArrayList<String>();
        positions.add(result.initialHead);
        for (DiskResult.Step step : result.steps) {
            positions.add(step.destination);
            movement.add(step.distance);
            reasons.add(step.type.name().substring(0, 1));
        }
        equal(name + " path", path, join(positions));
        equal(name + " distances", distances, join(movement));
        equal(name + " types", types, join(reasons));
        equal(name + " total", total, result.totalMovement);
        near(name + " average", average, result.averageSeek);
        checkDiskInvariants(result, result.serviceOrder);
        report(name, "path " + path + "; total " + total + "; average " + average,
                "path " + join(positions) + "; total " + result.totalMovement + "; average " + result.averageSeek);
    }

    private static void checkCpuInvariants(CpuResult result) {
        long previousEnd = 0;
        long busy = 0;
        for (CpuResult.Interval interval : result.intervals) {
            equal("CPU continuity", previousEnd, interval.start);
            truth("CPU positive interval", interval.end > interval.start);
            if (interval.pid != null) {
                busy += interval.end - interval.start;
            }
            previousEnd = interval.end;
        }
        equal("CPU busy conservation", result.busyTime, busy);
        equal("CPU final completion", result.elapsedTime, previousEnd);
        for (CpuResult.Metrics row : result.metrics) {
            long allocated = 0;
            long first = -1;
            long last = -1;
            for (CpuResult.Interval interval : result.intervals) {
                if (interval.pid != null && interval.pid == row.process.pid) {
                    truth("No execution before arrival", interval.start >= row.process.arrival);
                    allocated += interval.end - interval.start;
                    if (first == -1) {
                        first = interval.start;
                    }
                    last = interval.end;
                }
            }
            equal("CPU burst conservation", (long) row.process.burst, allocated);
            equal("CPU first start", first, row.firstStart);
            equal("CPU completion matches trace", last, row.completion);
            equal("CPU response formula", first - row.process.arrival, row.response);
            equal("CPU turnaround formula", last - row.process.arrival, row.turnaround);
            equal("CPU waiting formula", row.turnaround - row.process.burst, row.waiting);
            truth("Nonnegative waiting", row.waiting >= 0);
        }
    }

    private static void checkDiskInvariants(DiskResult result, List<Integer> original) {
        long total = 0;
        int head = result.initialHead;
        int services = 0;
        for (DiskResult.Step step : result.steps) {
            equal("Disk continuity", head, step.from);
            equal("Disk distance", Math.abs((long) step.destination - head), step.distance);
            truth("Disk cylinder range", step.destination >= 0 && step.destination < result.diskSize);
            total += step.distance;
            head = step.destination;
            if (step.type == DiskResult.StepType.SERVICE) {
                services++;
            }
        }
        equal("Disk summed distance", total, result.totalMovement);
        equal("Disk service count", original.size(), services);
        List<Integer> expected = new ArrayList<Integer>(original);
        List<Integer> actual = new ArrayList<Integer>(result.serviceOrder);
        Collections.sort(expected);
        Collections.sort(actual);
        equal("Disk request multiplicity", expected, actual);
        near("Disk average denominator", total / (double) original.size(), result.averageSeek);
    }

    static String trace(CpuResult result) {
        StringBuilder text = new StringBuilder();
        for (CpuResult.Interval interval : result.intervals) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(interval.pid == null ? "Idle" : "P" + interval.pid);
            text.append(':').append(interval.start).append('-').append(interval.end);
        }
        return text.toString();
    }

    private static String join(List<?> values) {
        StringBuilder text = new StringBuilder();
        for (Object value : values) {
            if (text.length() > 0) {
                text.append(',');
            }
            text.append(value);
        }
        return text.toString();
    }

    private static void expectInvalid(String name, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            truth(name + " readable message", exception.getMessage() != null && exception.getMessage().length() > 10);
            return;
        }
        throw new AssertionError(name + ": expected a validation error, observed acceptance");
    }

    private static void equal(String name, Object expected, Object actual) {
        assertions++;
        if (!expected.equals(actual)) {
            throw new AssertionError(name + ": expected " + expected + ", observed " + actual);
        }
    }

    private static void near(String name, double expected, double actual) {
        assertions++;
        if (Math.abs(expected - actual) > 0.000000001) {
            throw new AssertionError(name + ": expected " + expected + ", observed " + actual);
        }
    }

    private static void truth(String name, boolean value) {
        assertions++;
        if (!value) {
            throw new AssertionError(name + ": expected true, observed false");
        }
    }

    private static void report(String name, Object expected, Object observed) {
        cases++;
        System.out.println("PASS " + name + " | expected: " + expected + " | observed: " + observed);
    }
}
