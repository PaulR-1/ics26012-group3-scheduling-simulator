package osfinals;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

final class ResultSummary extends JPanel {
    private String summaryText = "";

    ResultSummary() {
        super(new BorderLayout(0, 6));
        setBackground(Color.WHITE);
    }

    void showCpu(CpuResult result) {
        clear();
        JPanel values = createValues(6);
        addMetric(values, "Avg. turnaround", UiSupport.decimal(result.averageTurnaround), "time units");
        addMetric(values, "Avg. waiting", UiSupport.decimal(result.averageWaiting), "time units");
        addMetric(values, "Avg. response", UiSupport.decimal(result.averageResponse), "time units");
        addMetric(values, "CPU utilization", UiSupport.decimal(result.utilization) + "%", "busy / elapsed");
        addMetric(values, "Throughput", UiSupport.throughput(result.throughput), "processes / time unit");
        addMetric(values, "Elapsed time", Long.toString(result.elapsedTime), "time units from zero");
        addDetails("Busy: " + result.busyTime + " time units    |    Idle: "
                + (result.elapsedTime - result.busyTime) + " time units    |    Context switch cost: 0");
        revalidate();
        repaint();
    }

    void showDisk(DiskResult result, int syntheticCount, String serviceOrder) {
        clear();
        JPanel values = createValues(4);
        addMetric(values, "Total movement", Long.toString(result.totalMovement), "cylinders");
        addMetric(values, "Average seek", UiSupport.decimal(result.averageSeek), "cylinders / request");
        addMetric(values, "Initial head", Integer.toString(result.initialHead), "cylinder");
        addMetric(values, "Requests serviced", Integer.toString(result.requestCount), "input requests");
        addDetails("Disk range: 0–" + (result.diskSize - 1) + "    |    Endpoint / wrap steps: "
                + syntheticCount + "\nService order: " + serviceOrder);
        revalidate();
        repaint();
    }

    private JPanel createValues(int columns) {
        JPanel values = new JPanel(new GridLayout(1, columns, 12, 0));
        values.setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(values, BorderLayout.CENTER);
        return values;
    }

    private void addMetric(JPanel values, String title, String value, String unit) {
        JPanel metric = new JPanel(new BorderLayout(0, 2));
        metric.setOpaque(false);
        metric.add(UiSupport.hint(title), BorderLayout.NORTH);
        JLabel number = new MetricValue(value);
        number.setFont(number.getFont().deriveFont(Font.BOLD, 18f));
        number.setForeground(UiSupport.INK);
        metric.add(number, BorderLayout.CENTER);
        JLabel units = UiSupport.hint(unit);
        units.setFont(units.getFont().deriveFont(11f));
        metric.add(units, BorderLayout.SOUTH);
        values.add(metric);
        summaryText += title + ": " + value + " " + unit + "\n";
    }

    private void addDetails(String text) {
        JTextArea details = UiSupport.displayText(text.contains("\n") ? 2 : 1);
        details.setText(text);
        details.setFont(details.getFont().deriveFont(12f));
        details.setForeground(UiSupport.MUTED);
        add(details, BorderLayout.SOUTH);
        summaryText += text;
    }

    void clear() {
        removeAll();
        summaryText = "";
        setBorder(BorderFactory.createEmptyBorder());
        revalidate();
        repaint();
    }

    String getText() {
        return summaryText;
    }

    private static final class MetricValue extends JLabel {
        MetricValue(String value) {
            super(value);
            setToolTipText(value);
        }

        protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D drawing = (java.awt.Graphics2D) graphics.create();
            Font numberFont = getFont();
            // A large valid total must remain readable inside the same aligned column.
            while (numberFont.getSize2D() > 10
                    && drawing.getFontMetrics(numberFont).stringWidth(getText()) > getWidth()) {
                numberFont = numberFont.deriveFont(numberFont.getSize2D() - 1);
            }
            drawing.setFont(numberFont);
            drawing.setColor(getForeground());
            drawing.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            java.awt.FontMetrics metrics = drawing.getFontMetrics();
            drawing.drawString(getText(), 0, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            drawing.dispose();
        }
    }
}
