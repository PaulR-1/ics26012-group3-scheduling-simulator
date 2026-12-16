package osfinals;

import java.util.ArrayList;
import java.util.List;

// Owner pending group assignment.
public final class PriorityScheduler {
    private PriorityScheduler() {
    }

    public static CpuResult simulate(List<CpuProcess> processes) {
        InputValidation.validateProcesses(processes);
        int processCount = processes.size();
        boolean[] completed = new boolean[processCount];
        long[] firstStart = new long[processCount];
        long[] completion = new long[processCount];
        List<CpuResult.Interval> intervals = new ArrayList<CpuResult.Interval>();
        long currentTime = 0;
        int completedCount = 0;

        while (completedCount < processCount) {
            int selected = -1;
            long nextArrival = Long.MAX_VALUE;
            for (int i = 0; i < processCount; i++) {
                if (completed[i]) {
                    continue;
                }
                CpuProcess process = processes.get(i);
                nextArrival = Math.min(nextArrival, process.arrival);
                if (process.arrival <= currentTime
                        && (selected == -1 || comesBefore(process, processes.get(selected)))) {
                    selected = i;
                }
            }

            if (selected == -1) {
                intervals.add(new CpuResult.Interval(null, currentTime, nextArrival));
                currentTime = nextArrival;
                continue;
            }

            CpuProcess process = processes.get(selected);
            firstStart[selected] = currentTime;
            // Non-preemptive: arrivals during this entire burst wait for the next selection.
            intervals.add(new CpuResult.Interval(process.pid, currentTime, currentTime + process.burst));
            currentTime += process.burst;
            completion[selected] = currentTime;
            completed[selected] = true;
            completedCount++;
        }
        return new CpuResult(processes, intervals, firstStart, completion);
    }

    private static boolean comesBefore(CpuProcess candidate, CpuProcess current) {
        if (candidate.priority != current.priority) {
            return candidate.priority < current.priority;
        }
        if (candidate.arrival != current.arrival) {
            return candidate.arrival < current.arrival;
        }
        return candidate.pid < current.pid;
    }
}
