package osfinals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DiskResult {
    public enum StepType { SERVICE, ENDPOINT, WRAP }

    public static final class Step {
        public final int from;
        public final int destination;
        public final StepType type;
        public final long distance;

        Step(int from, int destination, StepType type) {
            this.from = from;
            this.destination = destination;
            this.type = type;
            distance = Math.abs((long) destination - from);
        }
    }

    public final int initialHead;
    public final int diskSize;
    public final int requestCount;
    public final List<Step> steps;
    public final List<Integer> serviceOrder;
    public final long totalMovement;
    public final double averageSeek;

    DiskResult(int initialHead, int diskSize, List<Step> steps) {
        this.initialHead = initialHead;
        this.diskSize = diskSize;
        this.steps = Collections.unmodifiableList(new ArrayList<Step>(steps));
        List<Integer> serviced = new ArrayList<Integer>();
        long total = 0;
        for (Step step : steps) {
            total += step.distance;
            if (step.type == StepType.SERVICE) {
                serviced.add(step.destination);
            }
        }
        serviceOrder = Collections.unmodifiableList(serviced);
        requestCount = serviced.size();
        totalMovement = total;
        averageSeek = total / (double) requestCount;
    }
}
