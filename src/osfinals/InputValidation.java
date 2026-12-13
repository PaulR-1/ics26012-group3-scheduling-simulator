package osfinals;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class InputValidation {
    public static final int MAX_PROCESSES = 100;
    public static final int MAX_REQUESTS = 1000;
    public static final int MAX_SLICES = 5000;

    private InputValidation() {
    }

    public static int getValidInteger(String text, String field, int minimum, int maximum) {
        int value;
        try {
            value = Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(field + " must be a whole number from "
                    + minimum + " to " + maximum + ".");
        }
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(field + " must be from " + minimum + " to " + maximum + ".");
        }
        return value;
    }

    public static void validateProcesses(List<CpuProcess> processes) {
        if (processes == null || processes.isEmpty() || processes.size() > MAX_PROCESSES) {
            throw new IllegalArgumentException("Enter 1 to " + MAX_PROCESSES + " processes.");
        }
        Set<Integer> identifiers = new HashSet<Integer>();
        for (int i = 0; i < processes.size(); i++) {
            CpuProcess process = processes.get(i);
            String row = "Row " + (i + 1);
            if (process == null) {
                throw new IllegalArgumentException(row + " needs process details.");
            }
            if (process.pid < 0 || !identifiers.add(process.pid)) {
                throw new IllegalArgumentException(row + " PID must be unique and nonnegative.");
            }
            if (process.arrival < 0 || process.burst <= 0 || process.priority < 0) {
                throw new IllegalArgumentException(row
                        + " needs arrival and priority >= 0, and burst > 0.");
            }
        }
    }

    public static void validateQuantum(List<CpuProcess> processes, int quantum) {
        if (quantum <= 0) {
            throw new IllegalArgumentException("Quantum must be greater than 0.");
        }
        long sliceCount = 0;
        for (CpuProcess process : processes) {
            sliceCount += 1L + (process.burst - 1L) / quantum;
        }
        if (sliceCount > MAX_SLICES) {
            throw new IllegalArgumentException("This workload needs " + sliceCount + " slices. Limit: "
                    + MAX_SLICES + ". Increase the quantum or reduce bursts.");
        }
    }

    public static void validateDisk(List<Integer> requests, int initialHead, int diskSize) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0.");
        }
        validateCylinder(initialHead, diskSize, "Initial head");
        if (requests == null || requests.isEmpty() || requests.size() > MAX_REQUESTS) {
            throw new IllegalArgumentException("Enter 1 to " + MAX_REQUESTS + " requests.");
        }
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i) == null) {
                throw new IllegalArgumentException("Request " + (i + 1) + " is blank.");
            }
            validateCylinder(requests.get(i), diskSize, "Request " + (i + 1));
        }
    }

    private static void validateCylinder(int cylinder, int diskSize, String field) {
        if (cylinder < 0 || cylinder >= diskSize) {
            throw new IllegalArgumentException(field + " cylinder " + cylinder
                    + " is outside the range 0–" + (diskSize - 1) + ".");
        }
    }
}
