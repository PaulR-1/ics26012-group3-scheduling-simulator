package osfinals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

// Owner pending group assignment.
public final class RoundRobinScheduler {
    private RoundRobinScheduler() {
    }

    public static CpuResult simulate(final List<CpuProcess> processes, int quantum) {
        InputValidation.validateProcesses(processes);
        InputValidation.validateQuantum(processes, quantum);
        int processCount = processes.size();
        Integer[] incoming = new Integer[processCount];
        int[] remainingBurst = new int[processCount];
        long[] firstStart = new long[processCount];
        long[] completion = new long[processCount];
        Arrays.fill(firstStart, -1);
        for (int i = 0; i < processCount; i++) {
            incoming[i] = i;
            remainingBurst[i] = processes.get(i).burst;
        }
        Arrays.sort(incoming, new Comparator<Integer>() {
            public int compare(Integer left, Integer right) {
                CpuProcess first = processes.get(left);
                CpuProcess second = processes.get(right);
                int arrivalOrder = Integer.compare(first.arrival, second.arrival);
                return arrivalOrder != 0 ? arrivalOrder : Integer.compare(first.pid, second.pid);
            }
        });

        Queue<Integer> ready = new ArrayDeque<Integer>();
        List<CpuResult.Interval> intervals = new ArrayList<CpuResult.Interval>();
        int nextIncoming = 0;
        long currentTime = 0;
        while (nextIncoming < processCount || !ready.isEmpty()) {
            if (ready.isEmpty()) {
                long arrival = processes.get(incoming[nextIncoming]).arrival;
                if (arrival > currentTime) {
                    intervals.add(new CpuResult.Interval(null, currentTime, arrival));
                    currentTime = arrival;
                }
                while (nextIncoming < processCount
                        && processes.get(incoming[nextIncoming]).arrival <= currentTime) {
                    ready.add(incoming[nextIncoming++]);
                }
            }

            int selected = ready.remove();
            CpuProcess process = processes.get(selected);
            if (firstStart[selected] == -1) {
                firstStart[selected] = currentTime;
            }
            int slice = Math.min(remainingBurst[selected], quantum);
            intervals.add(new CpuResult.Interval(process.pid, currentTime, currentTime + slice));
            currentTime += slice;
            remainingBurst[selected] -= slice;

            // Include arrivals exactly at the slice end before requeuing the running process.
            while (nextIncoming < processCount
                    && processes.get(incoming[nextIncoming]).arrival <= currentTime) {
                ready.add(incoming[nextIncoming++]);
            }
            if (remainingBurst[selected] > 0) {
                ready.add(selected);
            } else {
                completion[selected] = currentTime;
            }
        }
        return new CpuResult(processes, intervals, firstStart, completion);
    }
}
