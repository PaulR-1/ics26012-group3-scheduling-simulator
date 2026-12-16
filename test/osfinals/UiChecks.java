package osfinals;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

// Exercises the real Swing controls on the event dispatch thread, using the packaged app classes.
public final class UiChecks {
    private static Main frame;
    private static File evidenceDirectory;
    private static int assertions;

    public static void main(String[] args) throws Exception {
        evidenceDirectory = new File(args.length == 0 ? "evidence/ui" : args[0]);
        if (!evidenceDirectory.isDirectory() && !evidenceDirectory.mkdirs()) {
            throw new IllegalStateException("Cannot create evidence directory");
        }
        try {
            SwingUtilities.invokeAndWait(() -> runChecks());
            System.out.println("PASS Swing controls: " + assertions + " assertions. Captures: " + evidenceDirectory);
        } catch (Exception exception) {
            exception.printStackTrace();
            System.exit(1);
        }
    }

    private static void runChecks() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            frame = new Main();
            frame.setVisible(true);
            frame.validate();
            capture("01-menu");
            check(findButton(frame, "Priority") != null, "Priority menu present");
            check(findButton(frame, "Round Robin") != null, "RR menu present");
            check(findButton(frame, "FCFS") != null, "FCFS menu present");
            check(findButton(frame, "C-SCAN") != null, "C-SCAN menu present");
            List<CpuPanel> cpuPanels = findAll(frame, CpuPanel.class);
            List<DiskPanel> diskPanels = findAll(frame, DiskPanel.class);
            for (CpuPanel panel : cpuPanels) {
                click(frame, panel.roundRobin ? "Round Robin" : "Priority");
                checkCpuPanel(panel);
                click(panel, "Back");
            }
            for (DiskPanel panel : diskPanels) {
                click(frame, panel.circularScan ? "C-SCAN" : "FCFS");
                checkDiskPanel(panel);
                click(panel, "Back");
            }
            checkAbout();
            click(frame, "Exit");
            check(!frame.isDisplayable(), "Exit closes window");
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        } finally {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        }
    }

    private static void checkCpuPanel(CpuPanel panel) throws Exception {
        String name = panel.roundRobin ? "rr" : "priority";
        capture(name + "-input");
        // A fresh entry verifies that Run does not depend on the sample button.
        panel.countField.setText("1");
        click(panel, "Apply Count");
        panel.inputModel.setValueAt(" 4 ", 0, 0);
        panel.inputModel.setValueAt("3", 0, 1);
        panel.inputModel.setValueAt("3", 0, 2);
        if (!panel.roundRobin) {
            panel.inputModel.setValueAt("0", 0, 3);
        }
        click(panel, "Run");
        check(panel.result != null && panel.result.elapsedTime == 6, name + " fresh input completion 6");
        check(panel.summary.getText().contains("50.00%"), name + " fresh input utilization");

        click(panel, "Load Sample Data");
        check(panel.result == null && panel.metricsModel.getRowCount() == 0, name + " load clears outputs");
        click(panel, "Run");
        check(panel.result != null && panel.result.elapsedTime == (panel.roundRobin ? 10 : 18), name + " sample completion");
        check(panel.metricsModel.getRowCount() == (panel.roundRobin ? 3 : 5), name + " metrics rows");
        check(panel.intervalModel.getRowCount() == 6, name + " exact intervals count");
        check(panel.chart.result == panel.result, name + " chart reads same result object");
        check(panel.summary.getText().contains(panel.roundRobin ? "4.33" : "8.40"), name + " display rounding");
        check(panel.summary.getText().contains(panel.roundRobin ? "80.00%" : "88.89%")
                && panel.summary.getText().contains(panel.roundRobin ? "0.30 processes" : "0.28 processes"), name + " summary units");
        capture(name + "-sample-chart");
        selectTab(panel, "Process metrics");
        capture(name + "-sample-metrics");
        selectTab(panel, "Exact execution intervals");
        capture(name + "-sample-intervals");
        selectTab(panel, "Time-scaled Gantt chart");

        long oldCompletion = panel.result.elapsedTime;
        check(panel.inputTable.editCellAt(0, 2), name + " start cell edit");
        check(panel.result == null && panel.chart.result == null, name + " starting edit invalidates chart");
        ((JTextField) panel.inputTable.getEditorComponent()).setText("6");
        click(panel, "Run");
        check(!panel.inputTable.isEditing(), name + " Run commits active cell");
        // RR sample P1 burst 5 -> 6 adds 1; Priority sample P1 burst 3 -> 6 adds 3.
        check(panel.result != null && panel.result.elapsedTime == oldCompletion + (panel.roundRobin ? 1 : 3), name + " edited sample recomputed");

        String[] invalid = {"", "word", "-1", "0", "2147483648"};
        for (String bad : invalid) {
            click(panel, "Load Sample Data");
            click(panel, "Run");
            panel.inputModel.setValueAt(bad, 0, 2);
            check(panel.result == null && panel.metricsModel.getRowCount() == 0, name + " edit clears stale result " + bad);
            click(panel, "Run");
            checkCpuError(panel, "Row 1 burst");
            check(panel.inputTable.isCellEditable(0, 2), name + " error keeps inputs editable");
            panel.inputModel.setValueAt("5", 0, 2);
            click(panel, "Run");
            check(panel.result != null, name + " corrected error reruns");
        }
        click(panel, "Load Sample Data");
        panel.inputModel.setValueAt("1", 1, 0);
        click(panel, "Run");
        checkCpuError(panel, "unique");
        capture(name + "-duplicate-pid-validation");
        if (!panel.roundRobin) {
            click(panel, "Load Sample Data");
            panel.inputModel.setValueAt("-1", 0, 3);
            click(panel, "Run");
            checkCpuError(panel, "Row 1 priority");
        }
        click(panel, "Load Sample Data");
        panel.inputModel.setValueAt("-1", 0, 1);
        click(panel, "Run");
        checkCpuError(panel, "Row 1 arrival");
        click(panel, "Load Sample Data");
        panel.countField.setText("4");
        click(panel, "Run");
        checkCpuError(panel, "Apply Count");
        for (String count : new String[] {"", "abc", "0", "101", "2147483648"}) {
            panel.countField.setText(count);
            click(panel, "Apply Count");
            checkCpuError(panel, "Process count");
        }

        if (panel.roundRobin) {
            click(panel, "Load Sample Data");
            panel.quantumField.setText("0");
            click(panel, "Run");
            checkCpuError(panel, "Quantum");
            panel.quantumField.setText("1");
            panel.inputModel.setValueAt("2147483647", 0, 2);
            click(panel, "Run");
            checkCpuError(panel, "5");
            check(panel.status.getText().contains("Increase the quantum"), "RR practical trace message");
            capture("rr-trace-limit-validation");
        }

        panel.countField.setText("10");
        click(panel, "Apply Count");
        fillCpu(panel, 10, 1);
        panel.quantumField.setText("1");
        click(panel, "Run");
        check(panel.result != null && panel.result.metrics.size() == 10, name + " 10 process GUI capacity");
        check(panel.result.elapsedTime == 10 && panel.result.averageWaiting == 4.5, name + " 10 process metrics");
        capture(name + "-10-processes");

        panel.countField.setText("100");
        click(panel, "Apply Count");
        fillCpu(panel, 100, 50);
        long started = System.nanoTime();
        click(panel, "Run");
        check(panel.result != null && panel.result.metrics.size() == 100, name + " maximum count");
        if (panel.roundRobin) {
            check(panel.result.intervals.size() == 5000, "RR accepts 5000 slices");
        }
        capture(name + "-maximum-trace");
        System.out.println("PASS " + name + " maximum supported workload compute+paint ms=" + (System.nanoTime() - started) / 1000000);

        panel.countField.setText("2");
        click(panel, "Apply Count");
        for (int row = 0; row < 2; row++) {
            panel.inputModel.setValueAt(row == 0 ? Integer.MAX_VALUE : 0, row, 0);
            panel.inputModel.setValueAt(Integer.MAX_VALUE, row, 1);
            panel.inputModel.setValueAt(Integer.MAX_VALUE, row, 2);
            if (!panel.roundRobin) {
                panel.inputModel.setValueAt(0, row, 3);
            }
        }
        panel.quantumField.setText(Integer.toString(Integer.MAX_VALUE));
        click(panel, "Run");
        check(panel.result != null && panel.result.elapsedTime == 6442450941L, name + " wide clock through GUI");
        check(panel.summary.getText().contains("e-10 processes"), name + " small throughput stays positive");
        capture(name + "-wide-values");

        click(panel, "Reset / Clear");
        check(panel.result == null && panel.inputModel.getRowCount() == 3, name + " reset default rows");
        check(panel.inputModel.getValueAt(0, 1) == null && panel.quantumField.getText().equals("2"), name + " reset empty values/default quantum");
        check(panel.summary.getText().isEmpty() && panel.intervalModel.getRowCount() == 0, name + " reset outputs");

        click(panel, "Load Sample Data");
        click(panel, "Run");
        click(panel, "Back");
        click(frame, panel.roundRobin ? "Round Robin" : "Priority");
        click(panel, "Run");
        check(panel.metricsModel.getRowCount() == (panel.roundRobin ? 3 : 5), name + " navigation/rerun no duplicate rows");
        frame.setSize(900, 680);
        frame.validate();
        capture(name + "-minimum-window");
        frame.setSize(1180, 850);
        frame.validate();
        System.out.println("PASS " + name + " | expected sample/edits/errors/reset/navigation/capacity | observed matched");
    }

    private static void fillCpu(CpuPanel panel, int count, int burst) {
        for (int row = 0; row < count; row++) {
            panel.inputModel.setValueAt(count - row, row, 0);
            panel.inputModel.setValueAt(0, row, 1);
            panel.inputModel.setValueAt(burst, row, 2);
            if (!panel.roundRobin) {
                panel.inputModel.setValueAt(0, row, 3);
            }
        }
    }

    private static void checkCpuError(CpuPanel panel, String messagePart) {
        check(panel.result == null && panel.chart.result == null && panel.metricsModel.getRowCount() == 0
                && panel.intervalModel.getRowCount() == 0, "CPU validation clears result/tables/chart");
        check(panel.status.getText().contains(messagePart), "CPU specific error: " + messagePart + " observed " + panel.status.getText());
    }

    private static void checkDiskPanel(DiskPanel panel) throws Exception {
        String name = panel.circularScan ? "cscan" : "fcfs";
        capture(name + "-input");
        panel.sizeField.setText("20");
        panel.headField.setText("6");
        panel.queueField.setText(" 6, 9, 6 ");
        click(panel, "Run");
        check(panel.result != null && panel.result.totalMovement == (panel.circularScan ? 3 : 6), name + " fresh input total");
        click(panel, "Load Sample Data");
        check(panel.result == null, name + " sample load clears result");
        click(panel, "Run");
        check(panel.result != null && panel.result.totalMovement == (panel.circularScan ? 36 : 32), name + " sample total");
        check(panel.summary.getText().contains(panel.circularScan ? "7.20" : "6.40"), name + " sample display rounding");
        check(panel.chart.result == panel.result, name + " chart uses same result");
        check(panel.stepModel.getRowCount() == (panel.circularScan ? 8 : 6), name + " path includes initial/synthetic rows");
        check(panel.serviceOrder.getText().split("\n").length == 5, name + " service order duplicates visible");
        capture(name + "-sample-chart");
        selectTab(panel, "Every movement step");
        capture(name + "-sample-steps");
        selectTab(panel, "Service order");
        capture(name + "-sample-order");
        selectTab(panel, "Head path");
        if (panel.circularScan) {
            panel.directionField.setSelectedIndex(1);
            check(panel.result == null, "C-SCAN direction change invalidates result");
            click(panel, "Run");
            check(panel.result.totalMovement == 36 && panel.result.serviceOrder.get(0) == 8, "C-SCAN down GUI");
            capture("cscan-down-sample-chart");
            panel.directionField.setSelectedIndex(0);
            click(panel, "Run");
        }
        long oldTotal = panel.result.totalMovement;
        panel.queueField.setText("12, 3, 3, 16, 9");
        check(panel.result == null && panel.chart.result == null && panel.stepModel.getRowCount() == 0, name + " edit clears result");
        click(panel, "Run");
        check(panel.result.totalMovement == (panel.circularScan ? oldTotal + 1 : oldTotal - 1), name + " edited sample recomputed");

        for (String bad : new String[] {"", "abc", "-1", "20", "2147483648", "1,", "1,,2"}) {
            click(panel, "Load Sample Data");
            click(panel, "Run");
            panel.queueField.setText(bad);
            click(panel, "Run");
            checkDiskError(panel);
            check(panel.queueField.isEditable(), name + " error remains editable");
            if (bad.equals("20")) {
                check(panel.status.getText().contains("0–19"), name + " range message");
                capture(name + "-range-validation");
            }
            if (bad.endsWith(",")) {
                check(panel.status.getText().contains("Request 2 is empty"), name + " trailing comma message");
            }
            panel.queueField.setText("12, 3, 3, 16, 8");
            click(panel, "Run");
            check(panel.result != null, name + " corrected error reruns");
        }
        for (String bad : new String[] {"", "abc", "0", "-1", "2147483648"}) {
            click(panel, "Load Sample Data");
            panel.sizeField.setText(bad);
            click(panel, "Run");
            checkDiskError(panel);
            check(panel.status.getText().contains("Disk size"), name + " size error identifies field");
        }
        for (String bad : new String[] {"", "abc", "-1", "20", "2147483648"}) {
            click(panel, "Load Sample Data");
            panel.headField.setText(bad);
            click(panel, "Run");
            checkDiskError(panel);
            check(panel.status.getText().contains("Initial head"), name + " head error identifies field");
        }
        panel.sizeField.setText("1");
        panel.headField.setText("0");
        panel.queueField.setText(repeatRequests(20));
        click(panel, "Run");
        check(panel.result != null && panel.result.requestCount == 20 && panel.result.totalMovement == 0, name + " N=1 / 20 requests");
        capture(name + "-single-cylinder");
        if (panel.circularScan) {
            panel.directionField.setSelectedIndex(1);
            click(panel, "Run");
            check(panel.result.requestCount == 20 && panel.result.steps.size() == 20, name + " N=1 down");
        }

        panel.queueField.setText(repeatRequests(1001));
        click(panel, "Run");
        checkDiskError(panel);
        check(panel.status.getText().contains("1,000"), name + " queue limit");
        panel.queueField.setText(repeatRequests(1000));
        long started = System.nanoTime();
        click(panel, "Run");
        check(panel.result != null && panel.result.requestCount == 1000, name + " maximum requests");
        capture(name + "-maximum-trace");
        System.out.println("PASS " + name + " maximum supported workload compute+paint ms=" + (System.nanoTime() - started) / 1000000);

        panel.sizeField.setText(Integer.toString(Integer.MAX_VALUE));
        panel.headField.setText("1");
        panel.directionField.setSelectedIndex(0);
        panel.queueField.setText("2147483646, 0, 2147483646");
        click(panel, "Run");
        check(panel.result != null && panel.result.totalMovement > Integer.MAX_VALUE, name + " wide disk total through GUI");
        capture(name + "-wide-values");

        click(panel, "Reset / Clear");
        check(panel.result == null && panel.stepModel.getRowCount() == 0 && panel.serviceOrder.getText().isEmpty(), name + " reset outputs");
        check(panel.sizeField.getText().equals("200") && panel.headField.getText().isEmpty()
                && panel.queueField.getText().isEmpty() && panel.directionField.getSelectedIndex() == 0, name + " reset defaults");
        click(panel, "Load Sample Data");
        click(panel, "Run");
        click(panel, "Back");
        click(frame, panel.circularScan ? "C-SCAN" : "FCFS");
        click(panel, "Run");
        check(panel.stepModel.getRowCount() == (panel.circularScan ? 8 : 6), name + " navigation/rerun no duplication");
        frame.setSize(900, 680);
        frame.validate();
        capture(name + "-minimum-window");
        frame.setSize(1180, 850);
        frame.validate();
        System.out.println("PASS " + name + " | expected sample/edits/errors/reset/navigation/capacity | observed matched");
    }

    private static String repeatRequests(int count) {
        StringBuilder text = new StringBuilder("0");
        for (int i = 1; i < count; i++) {
            text.append(",0");
        }
        return text.toString();
    }

    private static void checkDiskError(DiskPanel panel) {
        check(panel.result == null && panel.chart.result == null && panel.stepModel.getRowCount() == 0
                && panel.summary.getText().isEmpty() && panel.serviceOrder.getText().isEmpty(), "Disk invalid result cleared");
        check(panel.status.getText().length() > 15, "Disk readable validation message");
    }

    private static void checkAbout() {
        final boolean[] inspected = {false};
        Timer timer = new Timer(150, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof Dialog && window.isVisible()) {
                    try {
                        captureComponent(window, "about");
                        String text = collectLabels((Container) window);
                        check(text.contains("Cariño") && text.contains("Torda") && text.contains("Ancheta")
                                && text.contains("Roa"), "About supplied roster and accented name");
                        inspected[0] = true;
                    } catch (Exception exception) {
                        throw new RuntimeException(exception);
                    } finally {
                        window.dispose();
                    }
                }
            }
        });
        timer.setRepeats(false);
        timer.start();
        click(frame, "About");
        check(inspected[0], "About dialog inspected");
    }

    private static String collectLabels(Container container) {
        StringBuilder text = new StringBuilder();
        for (javax.swing.JLabel label : findAll(container, javax.swing.JLabel.class)) {
            text.append(label.getText());
        }
        return text.toString();
    }

    private static void selectTab(Container parent, String name) {
        for (JTabbedPane tabs : findAll(parent, JTabbedPane.class)) {
            int index = tabs.indexOfTab(name);
            if (index >= 0) {
                tabs.setSelectedIndex(index);
                frame.validate();
                return;
            }
        }
        throw new AssertionError("Tab missing: " + name);
    }

    private static JButton findButton(Container parent, String label) {
        for (JButton button : findAll(parent, JButton.class)) {
            if (label.equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("Button missing: " + label);
    }

    private static void click(Container parent, String label) {
        findButton(parent, label).doClick(0);
        frame.validate();
    }

    private static <T> List<T> findAll(Container parent, Class<T> type) {
        List<T> found = new ArrayList<T>();
        for (Component component : parent.getComponents()) {
            if (type.isInstance(component)) {
                found.add(type.cast(component));
            }
            if (component instanceof Container) {
                found.addAll(findAll((Container) component, type));
            }
        }
        return found;
    }

    private static void capture(String name) throws Exception {
        frame.validate();
        captureComponent(frame, name);
    }

    private static void captureComponent(Component component, String name) throws Exception {
        BufferedImage picture = new BufferedImage(component.getWidth(), component.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D drawing = picture.createGraphics();
        component.paintAll(drawing);
        drawing.dispose();
        ImageIO.write(picture, "png", new File(evidenceDirectory, name + ".png"));
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
