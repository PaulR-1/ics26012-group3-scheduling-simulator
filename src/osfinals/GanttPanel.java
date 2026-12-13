package osfinals;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

final class GanttPanel extends UiSupport.TracePanel {
    CpuResult result;
    private static final Color[] COLORS = {new Color(194, 222, 244), new Color(204, 234, 216),
        new Color(251, 225, 182), new Color(226, 212, 241), new Color(247, 206, 204), new Color(191, 234, 235)};

    GanttPanel() {
        setToolTipText("Run a workload to draw its execution intervals.");
    }

    void setResult(CpuResult result) {
        this.result = result;
        int width = result == null ? 720 : Math.min(16000, Math.max(720, result.intervals.size() * 78 + 96));
        setPreferredSize(new Dimension(width, 170));
        revalidate();
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D drawing = (Graphics2D) graphics.create();
        drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawing.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawing.setFont(getFont().deriveFont(12f));
        drawing.setColor(UiSupport.INK);
        if (result == null) {
            drawing.drawString("Run the current inputs to draw the CPU timeline.", 25, 40);
            drawing.dispose();
            return;
        }
        drawing.setColor(UiSupport.MUTED);
        drawing.drawString("Execution timeline", 24, 24);
        int left = 44;
        int right = getPlotRight();
        int top = 46;
        int barHeight = 38;
        FontMetrics font = drawing.getFontMetrics();
        int lastLabelEnd = -1000;
        String finalBoundary = Long.toString(result.elapsedTime);
        int finalLabelLeft = right - font.stringWidth(finalBoundary) / 2;
        for (int i = 0; i < result.intervals.size(); i++) {
            CpuResult.Interval interval = result.intervals.get(i);
            int start = timePosition(interval.start, left, right);
            int end = timePosition(interval.end, left, right);
            String label = interval.pid == null ? "Idle" : "P" + interval.pid;
            drawing.setColor(interval.pid == null ? new Color(232, 235, 238) : COLORS[interval.pid % COLORS.length]);
            drawing.fillRect(start, top, Math.max(1, end - start), barHeight);
            drawing.setColor(new Color(126, 147, 165));
            drawing.drawRect(start, top, Math.max(1, end - start), barHeight);
            drawing.setColor(UiSupport.INK);
            if (font.stringWidth(label) + 8 < end - start) {
                drawing.drawString(label, start + (end - start - font.stringWidth(label)) / 2,
                        top + (barHeight - font.getHeight()) / 2 + font.getAscent());
            }
            drawing.setColor(UiSupport.MUTED);
            drawing.drawLine(start, top + barHeight, start, top + barHeight + 6);
            String boundary = Long.toString(interval.start);
            int labelLeft = start - font.stringWidth(boundary) / 2;
            // Use one baseline; skip colliding labels in dense traces, which retain exact table rows.
            if (labelLeft > lastLabelEnd + 8
                    && labelLeft + font.stringWidth(boundary) + 10 < finalLabelLeft) {
                drawing.drawString(boundary, labelLeft, top + barHeight + 24);
                lastLabelEnd = labelLeft + font.stringWidth(boundary);
            }
        }
        drawing.drawLine(right, top + barHeight, right, top + barHeight + 6);
        drawing.drawString(finalBoundary, finalLabelLeft, top + barHeight + 24);
        drawing.drawString("Time units   •   Hover a span for exact bounds. Each Round Robin slice stays separate.", 24, 148);
        drawing.dispose();
    }

    private int getPlotRight() {
        // Keep small workloads compact instead of stretching each slice across a large window.
        return Math.max(45, Math.min(getWidth(), getPreferredSize().width) - 64);
    }

    private int timePosition(long time, int left, int right) {
        return left + (int) Math.round(time / (double) result.elapsedTime * (right - left));
    }

    public String getToolTipText(MouseEvent event) {
        if (result != null) {
            for (CpuResult.Interval interval : result.intervals) {
                int start = timePosition(interval.start, 44, getPlotRight());
                int end = timePosition(interval.end, 44, getPlotRight());
                if (event.getY() >= 46 && event.getY() <= 84
                        && event.getX() >= start && event.getX() < end) {
                    return (interval.pid == null ? "Idle" : "P" + interval.pid) + ": "
                            + interval.start + "–" + interval.end + " (duration " + (interval.end - interval.start) + ")";
                }
            }
        }
        return null;
    }
}
