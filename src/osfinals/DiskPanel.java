package osfinals;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

final class DiskPanel extends JPanel {
    final boolean circularScan;
    final JTextField sizeField = new JTextField("200", 10);
    final JTextField headField = new JTextField(10);
    final JTextArea queueField = new JTextArea(3, 65);
    final JComboBox<String> directionField = new JComboBox<String>(new String[] {"Up", "Down"});
    final JTextArea status = UiSupport.displayText(2);
    final ResultSummary summary = new ResultSummary();
    final JTextArea serviceOrder = UiSupport.displayText(5);
    final DefaultTableModel stepModel = UiSupport.resultModel("Step", "From", "To cylinder", "Distance (cylinders)", "Reason");
    final HeadPathPanel chart = new HeadPathPanel();
    DiskResult result;

    DiskPanel(boolean circularScan, Runnable back) {
        super(new BorderLayout(10, 10));
        this.circularScan = circularScan;
        setBackground(UiSupport.BASE);
        sizeField.setHorizontalAlignment(JTextField.CENTER);
        headField.setHorizontalAlignment(JTextField.CENTER);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JPanel input = new JPanel();
        input.setLayout(new BoxLayout(input, BoxLayout.Y_AXIS));
        input.add(UiSupport.heading(circularScan ? "Disk Scheduling / C-SCAN" : "Disk Scheduling / FCFS"));
        input.add(UiSupport.hint(circularScan
                ? "Serve the starting head first. Sweep one direction; count endpoint travel and the full wrap."
                : "Serve every request in its entered order. Repeated cylinders remain separate requests."));
        input.add(createSettings());
        input.add(UiSupport.hint("Queue: comma-separated cylinders, e.g. 12, 3, 3. No empty entries. Limit: 1,000 requests."));
        queueField.setLineWrap(true);
        queueField.setWrapStyleWord(true);
        queueField.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        input.add(new JScrollPane(queueField));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(UiSupport.button("Run", () -> runSimulation()));
        actions.add(UiSupport.button("Load Sample Data", () -> loadSample()));
        actions.add(UiSupport.button("Reset / Clear", () -> reset()));
        actions.add(UiSupport.button("Back", back));
        input.add(actions);
        input.add(status);
        UiSupport.alignLeft(input);
        add(input, BorderLayout.NORTH);
        add(createOutput(), BorderLayout.CENTER);

        UiSupport.watch(sizeField, () -> invalidateResult());
        UiSupport.watch(headField, () -> invalidateResult());
        UiSupport.watch(queueField, () -> invalidateResult());
        directionField.addActionListener(event -> invalidateResult());
        reset();
    }

    private JPanel createSettings() {
        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        settings.add(UiSupport.fieldLabel("Disk size N (>0):"));
        settings.add(sizeField);
        settings.add(UiSupport.fieldLabel("Initial head (0 to N−1):"));
        settings.add(headField);
        if (circularScan) {
            settings.add(UiSupport.fieldLabel("Direction:"));
            settings.add(directionField);
        }
        return settings;
    }

    private JPanel createOutput() {
        JPanel output = new JPanel(new BorderLayout(0, 8));
        output.setBackground(java.awt.Color.WHITE);
        output.setBorder(UiSupport.sectionBorder());
        output.add(summary, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Head path", UiSupport.chartScroll(chart));
        tabs.addTab("Every movement step", UiSupport.tableScroll(new JTable(stepModel), 240));
        tabs.addTab("Service order", new JScrollPane(serviceOrder));
        output.add(tabs, BorderLayout.CENTER);
        output.add(UiSupport.hint("Every request has its own step, including duplicates. Dashed red marks the full wrap."),
                BorderLayout.SOUTH);
        return output;
    }

    void runSimulation() {
        invalidateResult();
        try {
            int size = InputValidation.getValidInteger(sizeField.getText(), "Disk size", 1, Integer.MAX_VALUE);
            int head = InputValidation.getValidInteger(headField.getText(), "Initial head", 0, size - 1);
            List<Integer> requests = readRequests();
            result = circularScan
                    ? CScanDiskScheduler.simulate(requests, head, size, directionField.getSelectedIndex() == 0)
                    : FcfsDiskScheduler.simulate(requests, head, size);
            displayResult();
            status.setForeground(UiSupport.BLUE);
            status.setText("Computed " + result.requestCount + " requests from the current inputs. Endpoint travel and wrap are not counted as services.");
        } catch (IllegalArgumentException exception) {
            status.setForeground(UiSupport.ERROR);
            status.setText(exception.getMessage());
        }
    }

    private List<Integer> readRequests() {
        String text = queueField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Request queue is blank. Enter at least one cylinder.");
        }
        String[] entries = text.split(",", -1);
        if (entries.length > InputValidation.MAX_REQUESTS) {
            throw new IllegalArgumentException("Request queue supports at most 1,000 entries. Reduce the queue.");
        }
        List<Integer> requests = new ArrayList<Integer>();
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Request " + (i + 1) + " is empty. Remove extra or trailing commas.");
            }
            requests.add(InputValidation.getValidInteger(entries[i], "Request " + (i + 1), 0, Integer.MAX_VALUE));
        }
        return requests;
    }

    private void displayResult() {
        stepModel.addRow(new Object[] {0, "—", result.initialHead, 0, "Initial head (not a service)"});
        int index = 1;
        int syntheticCount = 0;
        for (DiskResult.Step step : result.steps) {
            stepModel.addRow(new Object[] {index++, step.from, step.destination, step.distance, UiSupport.stepReason(step.type)});
            if (step.type != DiskResult.StepType.SERVICE) {
                syntheticCount++;
            }
        }
        summary.showDisk(result, syntheticCount, abbreviatedOrder());
        StringBuilder order = new StringBuilder();
        for (int i = 0; i < result.serviceOrder.size(); i++) {
            order.append(i + 1).append(". Cylinder ").append(result.serviceOrder.get(i)).append('\n');
        }
        serviceOrder.setText(order.toString());
        serviceOrder.setCaretPosition(0);
        chart.setResult(result);
    }

    private String abbreviatedOrder() {
        StringBuilder text = new StringBuilder();
        int count = Math.min(20, result.serviceOrder.size());
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                text.append(" → ");
            }
            text.append(result.serviceOrder.get(i));
        }
        if (count < result.requestCount) {
            text.append(" … (full order in Service order tab)");
        }
        return text.toString();
    }

    void loadSample() {
        sizeField.setText("20");
        headField.setText("10");
        queueField.setText("12, 3, 3, 16, 8");
        directionField.setSelectedIndex(0);
        invalidateResult();
        status.setText("Group 03 sample loaded. Edit the queue, head, size, or direction; press Run to calculate.");
    }

    void reset() {
        sizeField.setText("200");
        headField.setText("");
        queueField.setText("");
        directionField.setSelectedIndex(0);
        invalidateResult();
        status.setText("Enter disk details or load the Group 03 sample. Duplicate requests are allowed.");
    }

    private void invalidateResult() {
        result = null;
        stepModel.setRowCount(0);
        serviceOrder.setText("");
        summary.clear();
        chart.setResult(null);
        status.setForeground(UiSupport.INK);
        status.setText("Inputs changed. Press Run to calculate the current queue.");
    }
}
