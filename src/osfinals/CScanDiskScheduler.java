package osfinals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Owner pending group assignment.
public final class CScanDiskScheduler {
    private CScanDiskScheduler() {
    }

    public static DiskResult simulate(List<Integer> requests, int initialHead, int diskSize, boolean up) {
        InputValidation.validateDisk(requests, initialHead, diskSize);
        List<DiskResult.Step> steps = new ArrayList<DiskResult.Step>();
        List<Integer> below = new ArrayList<Integer>();
        List<Integer> above = new ArrayList<Integer>();
        for (int request : requests) {
            if (request == initialHead) {
                steps.add(new DiskResult.Step(initialHead, initialHead, DiskResult.StepType.SERVICE));
            } else if (request < initialHead) {
                below.add(request);
            } else {
                above.add(request);
            }
        }
        Collections.sort(below);
        Collections.sort(above);
        if (!up) {
            Collections.reverse(below);
            Collections.reverse(above);
        }

        List<Integer> firstSide = up ? above : below;
        List<Integer> otherSide = up ? below : above;
        int headPosition = addServices(steps, firstSide, initialHead);
        if (!otherSide.isEmpty()) {
            int departureEndpoint = up ? diskSize - 1 : 0;
            int landingEndpoint = up ? 0 : diskSize - 1;
            if (headPosition != departureEndpoint) {
                steps.add(new DiskResult.Step(headPosition, departureEndpoint, DiskResult.StepType.ENDPOINT));
            }
            // Count the entire physical wrap; endpoint services are separate zero-distance steps.
            steps.add(new DiskResult.Step(departureEndpoint, landingEndpoint, DiskResult.StepType.WRAP));
            addServices(steps, otherSide, landingEndpoint);
        }
        return new DiskResult(initialHead, diskSize, steps);
    }

    private static int addServices(List<DiskResult.Step> steps, List<Integer> requests, int headPosition) {
        for (int request : requests) {
            steps.add(new DiskResult.Step(headPosition, request, DiskResult.StepType.SERVICE));
            headPosition = request;
        }
        return headPosition;
    }
}
