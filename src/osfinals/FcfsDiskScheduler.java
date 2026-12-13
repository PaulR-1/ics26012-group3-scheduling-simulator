package osfinals;

import java.util.ArrayList;
import java.util.List;

// Owner pending group assignment.
public final class FcfsDiskScheduler {
    private FcfsDiskScheduler() {
    }

    public static DiskResult simulate(List<Integer> requests, int initialHead, int diskSize) {
        InputValidation.validateDisk(requests, initialHead, diskSize);
        List<DiskResult.Step> steps = new ArrayList<DiskResult.Step>();
        int headPosition = initialHead;
        for (int request : requests) {
            // Each input entry is a service, including adjacent or separated duplicates.
            steps.add(new DiskResult.Step(headPosition, request, DiskResult.StepType.SERVICE));
            headPosition = request;
        }
        return new DiskResult(initialHead, diskSize, steps);
    }
}
