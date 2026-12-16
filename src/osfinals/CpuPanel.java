package osfinals;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

final class CpuPanel extends JPanel {
    final boolean roundRobin;
    final JTextField countField = new JTextField("3", 4);
    final JTextField quantumField = new JTextField("2", 10);
    final DefaultTableModel inputModel;
    final JTable inputTable;
    final DefaultTableModel metricsModel = UiSupport.resultModel("PID", "Arrival", "Burst", "First start",
            "Completion", "Turnaround", "Waiting", "Response");
    final DefaultTableModel intervalModel = UiSupport.resultModel("Interval", "Process", "Start (inclusive)",
            "End (exclusive)", "Duration");
    final JTextArea status = UiSupport.displayText(2);
    final ResultSummary summary = new ResultSummary();
    final GanttPanel chart = new GanttPanel();
    CpuResult result;

    CpuPanel(boolean roundRobin, Runnable back) {
        super(new BorderLayout(10, 10));
        this.roundRobin = roundRobin;
        setBackground(UiSupport.BASE);
        countField.setHorizontalAlignment(JTextField.CENTER);
        quantumField.setHorizontalAlignment(JTextField.CENTER);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        inputModel = new DefaultTableModel(roundRobin
                ? new String[] {"PID (numeric)", "Arrival", "Burst"}
                : new String[] {"PID (numeric)", "Arrival", "Burst", "Priority"}, 0);
        inputTable = new JTable(inputModel);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JPanel inputArea = new JPanel();
        inputArea.setLayout(new BoxLayout(inputArea, BoxLayout.Y_AXIS));
        inputArea.add(UiSupport.heading(roundRobin ? "CPU Scheduling / Round Robin" : "CPU Scheduling / Priority"));
        inputArea.add(UiSupport.hint(roundRobin
                ? "FIFO ready queue. Arrivals at a slice end join before the running process returns."
                : "Non-preemptive. Lowest priority number first, then arrival, then numeric PID."));
        inputArea.add(createSettings());
        inputArea.add(UiSupport.tableScroll(inputTable, 101));
        inputArea.add(createActions(back));
        inputArea.add(status);
        UiSupport.alignLeft(inputArea);
        add(inputArea, BorderLayout.NORTH);
        add(createOutput(), BorderLayout.CENTER);

        inputModel.addTableModelListener(event -> invalidateResult());
        inputTable.addPropertyChangeListener("tableCellEditor", event -> invalidateResult());
        UiSupport.watch(countField, () -> invalidateResult());
        UiSupport.watch(quantumField, () -> invalidateResult());
        reset();
    }

    private JPanel createSettings() {
        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        settings.add(UiSupport.fieldLabel("Processes (1–100):"));
        settings.add(countField);
        settings.add(UiSupport.button("Apply Count", () -> applyCount()));
        if (roundRobin) {
            settings.add(UiSupport.fieldLabel("Quantum (>0):"));
            settings.add(quantumField);
            settings.add(UiSupport.hint("5,000 slices max."));
        }
        return settings;
    }

    private JPanel createActions(Runnable back) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(UiSupport.button("Run", () -> runSimulation()));
        actions.add(UiSupport.button("Load Sample Data", () -> loadSample()));
        actions.add(UiSupport.button("Reset / Clear", () -> reset()));
        actions.add(UiSupport.button("Back", back));
        return actions;
    }

    private JPanel createOutput() {
        JPanel output = new JPanel(new BorderLayout(0, 8));
        output.setBackground(java.awt.Color.WHITE);
        output.setBorder(UiSupport.sectionBorder());
        output.add(summary, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Time-scaled Gantt chart", UiSupport.chartScroll(chart));
        tabs.addTab("Process metrics", UiSupport.tableScroll(new JTable(metricsModel), 220));
        tabs.addTab("Exact execution intervals", UiSupport.tableScroll(new JTable(intervalModel), 220));
        output.add(tabs, BorderLayout.CENTER);
        output.add(UiSupport.hint("All times are in time units. Use Exact execution intervals for dense workloads."),
                BorderLayout.SOUTH);
        return output;
    }

    void applyCount() {
        finishEditing();
        invalidateResult();
        try {
            int count = InputValidation.getValidInteger(countField.getText(), "Process count", 1, InputValidation.MAX_PROCESSES);
            while (inputModel.getRowCount() > count) {
                inputModel.removeRow(inputModel.getRowCount() - 1);
            }
            while (inputModel.getRowCount() < count) {
                addBlankRow();
            }
            status.setText("Edit each process, then press Run. Arrival ≥ 0; burst > 0; priority ≥ 0.");
        } catch (IllegalArgumentException exception) {
            showError(exception);
        }
    }

    private void addBlankRow() {
        Object[] row = new Object[inputModel.getColumnCount()];
        row[0] = inputModel.getRowCount() + 1;
        inputModel.addRow(row);
    }

    void runSimulation() {
        finishEditing();
        invalidateResult();
        try {
            List<CpuProcess> processes = readProcesses();
            if (roundRobin) {
                int quantum = InputValidation.getValidInteger(quantumField.getText(), "Quantum", 1, Integer.MAX_VALUE);
                result = RoundRobinScheduler.simulate(processes, quantum);
            } else {
                result = PriorityScheduler.simulate(processes);
            }
            displayResult();
            status.setForeground(UiSupport.BLUE);
            status.setText("Computed " + result.metrics.size() + " processes from the current inputs. View the chart, metrics, and intervals below.");
        } catch (IllegalArgumentException exception) {
            showError(exception);
        }
    }

    private List<CpuProcess> readProcesses() {
        int count = InputValidation.getValidInteger(countField.getText(), "Process count", 1, InputValidation.MAX_PROCESSES);
        if (count != inputModel.getRowCount()) {
            throw new IllegalArgumentException("Process count is " + count + " but the table has "
                    + inputModel.getRowCount() + " rows. Press Apply Count, then fill every row.");
        }
        List<CpuProcess> processes = new ArrayList<CpuProcess>();
        for (int row = 0; row < count; row++) {
            int pid = readCell(row, 0, "PID", 0);
            int arrival = readCell(row, 1, "arrival", 0);
            int burst = readCell(row, 2, "burst", 1);
            int priority = roundRobin ? 0 : readCell(row, 3, "priority", 0);
            processes.add(new CpuProcess(pid, arrival, burst, priority));
        }
        return processes;
    }

    private int readCell(int row, int column, String name, int minimum) {
        Object value = inputModel.getValueAt(row, column);
        return InputValidation.getValidInteger(value == null ? "" : value.toString(),
                "Row " + (row + 1) + " " + name, minimum, Integer.MAX_VALUE);
    }

    private void displayResult() {
        for (CpuResult.Metrics row : result.metrics) {
            metricsModel.addRow(new Object[] {"P" + row.process.pid, row.process.arrival, row.process.burst,
                    row.firstStart, row.completion, row.turnaround, row.waiting, row.response});
        }
        int index = 1;
        for (CpuResult.Interval interval : result.intervals) {
            intervalModel.addRow(new Object[] {index++, interval.pid == null ? "Idle" : "P" + interval.pid,
                    interval.start, interval.end, interval.end - interval.start});
        }
        summary.showCpu(result);
        chart.setResult(result);
    }

    void loadSample() {
        cancelEditing();
        inputModel.setRowCount(0);
        quantumField.setText("2");
        if (roundRobin) {
            countField.setText("3");
            inputModel.addRow(new Object[] {1, 2, 5});
            inputModel.addRow(new Object[] {2, 4, 2});
            inputModel.addRow(new Object[] {3, 4, 1});
        } else {
            // Practice Problem 2: idle start, a higher-priority arrival while P1 runs,
            // a priority tie broken by arrival (P3), and a full tie broken by PID (P4, P5).
            countField.setText("5");
            inputModel.addRow(new Object[] {1, 2, 3, 2});
            inputModel.addRow(new Object[] {2, 3, 2, 1});
            inputModel.addRow(new Object[] {3, 3, 4, 3});
            inputModel.addRow(new Object[] {4, 4, 6, 3});
            inputModel.addRow(new Object[] {5, 4, 1, 3});
        }
        invalidateResult();
        status.setText("Group 03 sample loaded. Every value is editable; press Run to calculate.");
    }

    void reset() {
        cancelEditing();
        inputModel.setRowCount(0);
        countField.setText("3");
        quantumField.setText("2");
        for (int i = 0; i < 3; i++) {
            addBlankRow();
        }
        invalidateResult();
        status.setText("Enter process details or load the Group 03 sample. Times are whole numbers.");
    }

    private void finishEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

    private void cancelEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().cancelCellEditing();
        }
    }

    private void invalidateResult() {
        result = null;
        metricsModel.setRowCount(0);
        intervalModel.setRowCount(0);
        summary.clear();
        chart.setResult(null);
        status.setForeground(UiSupport.INK);
        status.setText("Inputs changed. Press Run to calculate the current workload.");
    }

    private void showError(IllegalArgumentException exception) {
        status.setForeground(UiSupport.ERROR);
        status.setText(exception.getMessage());
    }
}
