package osfinals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CpuResult {
    public static final class Interval {
        public final Integer pid;
        public final long start;
        public final long end;

        public Interval(Integer pid, long start, long end) {
            // A null PID marks idle time; numeric PID 0 remains valid.
            this.pid = pid;
            this.start = start;
            this.end = end;
        }
    }

    public static final class Metrics {
        public final CpuProcess process;
        public final long firstStart;
        public final long completion;
        public final long turnaround;
        public final long waiting;
        public final long response;

        Metrics(CpuProcess process, long firstStart, long completion) {
            this.process = process;
            this.firstStart = firstStart;
            this.completion = completion;
            turnaround = completion - process.arrival;
            waiting = turnaround - process.burst;
            response = firstStart - process.arrival;
        }
    }

    public final List<Interval> intervals;
    public final List<Metrics> metrics;
    public final long busyTime;
    public final long elapsedTime;
    public final double averageTurnaround;
    public final double averageWaiting;
    public final double averageResponse;
    public final double utilization;
    public final double throughput;

    CpuResult(List<CpuProcess> processes, List<Interval> intervals,
            long[] firstStart, long[] completion) {
        this.intervals = Collections.unmodifiableList(new ArrayList<Interval>(intervals));
        List<Metrics> rows = new ArrayList<Metrics>();
        long busy = 0;
        long elapsed = 0;
        long totalTurnaround = 0;
        long totalWaiting = 0;
        long totalResponse = 0;
        for (int i = 0; i < processes.size(); i++) {
            CpuProcess process = processes.get(i);
            Metrics row = new Metrics(process, firstStart[i], completion[i]);
            rows.add(row);
            busy += process.burst;
            elapsed = Math.max(elapsed, completion[i]);
            totalTurnaround += row.turnaround;
            totalWaiting += row.waiting;
            totalResponse += row.response;
        }
        metrics = Collections.unmodifiableList(rows);
        busyTime = busy;
        elapsedTime = elapsed;
        averageTurnaround = totalTurnaround / (double) rows.size();
        averageWaiting = totalWaiting / (double) rows.size();
        averageResponse = totalResponse / (double) rows.size();
        utilization = 100.0 * busy / elapsed;
        throughput = rows.size() / (double) elapsed;
    }
}
