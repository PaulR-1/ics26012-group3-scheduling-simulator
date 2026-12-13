package osfinals;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

final class HeadPathPanel extends UiSupport.TracePanel {
    DiskResult result;

    HeadPathPanel() {
        setToolTipText("Run a queue to draw its head path.");
    }

    void setResult(DiskResult result) {
        this.result = result;
        int width = result == null ? 720 : Math.min(16000, Math.max(720, result.steps.size() * 80 + 150));
        setPreferredSize(new Dimension(width, 270));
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
            drawing.drawString("Run the current queue to draw every movement step.", 25, 40);
            drawing.dispose();
            return;
        }
        drawing.drawString("Cylinder ↑    Blue: service    Orange: endpoint    Dashed red: wrap", 24, 24);
        int bottom = 210;
        int top = 52;
        int previousCylinder = -1;
        for (int i = 0; i <= (result.diskSize == 1 ? 0 : 4); i++) {
            int cylinder = result.diskSize == 1 ? 0 : (int) ((result.diskSize - 1L) * i / 4);
            if (cylinder == previousCylinder) {
                continue;
            }
            previousCylinder = cylinder;
            int y = cylinderPosition(cylinder, top, bottom);
            drawing.setColor(new Color(227, 232, 236));
            drawing.drawLine(100, y, getWidth() - 60, y);
            drawing.setColor(UiSupport.INK);
            String label = Integer.toString(cylinder);
            drawing.drawString(label, 90 - drawing.getFontMetrics().stringWidth(label), y + 4);
        }
        int previousX = stepPosition(0);
        int previousY = cylinderPosition(result.initialHead, top, bottom);
        drawing.setColor(UiSupport.INK);
        drawing.fillOval(previousX - 4, previousY - 4, 8, 8);
        drawing.drawString("Head " + result.initialHead, previousX - 20, previousY - 12);
        drawing.drawString("0", previousX - 3, bottom + 25);
        for (int i = 0; i < result.steps.size(); i++) {
            DiskResult.Step step = result.steps.get(i);
            int x = stepPosition(i + 1);
            int y = cylinderPosition(step.destination, top, bottom);
            Color color = step.type == DiskResult.StepType.WRAP ? new Color(170, 40, 57)
                    : step.type == DiskResult.StepType.ENDPOINT ? new Color(167, 100, 8) : UiSupport.BLUE;
            drawing.setColor(color);
            drawing.setStroke(step.type == DiskResult.StepType.WRAP
                    ? new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10, new float[] {7, 5}, 0)
                    : new BasicStroke(2));
            drawing.drawLine(previousX, previousY, x, y);
            drawing.fillOval(x - 4, y - 4, 8, 8);
            if (result.steps.size() <= 80) {
                String cylinderLabel = Integer.toString(step.destination);
                String stepLabel = Integer.toString(i + 1);
                drawing.drawString(cylinderLabel, x - drawing.getFontMetrics().stringWidth(cylinderLabel) / 2, y - 10);
                drawing.drawString(stepLabel, x - drawing.getFontMetrics().stringWidth(stepLabel) / 2, bottom + 25);
                if (step.type != DiskResult.StepType.SERVICE) {
                    drawing.drawString(step.type == DiskResult.StepType.WRAP ? "Wrap" : "Endpoint",
                            (previousX + x) / 2 - 15, (previousY + y) / 2 - 8);
                }
            }
            previousX = x;
            previousY = y;
        }
        drawing.setColor(UiSupport.INK);
        drawing.drawString("Movement step →    Initial head is step 0. Hover for details; see the table for exact values.", 24, 262);
        drawing.dispose();
    }

    private int stepPosition(int step) {
        return 115 + (int) Math.round(step / (double) result.steps.size() * (getWidth() - 180));
    }

    private int cylinderPosition(int cylinder, int top, int bottom) {
        if (result.diskSize == 1) {
            return (top + bottom) / 2;
        }
        return bottom - (int) Math.round(cylinder / (double) (result.diskSize - 1) * (bottom - top));
    }

    public String getToolTipText(MouseEvent event) {
        if (result == null) {
            return null;
        }
        int nearest = (int) Math.round((event.getX() - 115.0) / (getWidth() - 180) * result.steps.size());
        if (nearest == 0) {
            return "Initial head: " + result.initialHead + " (not a service)";
        }
        if (nearest > 0 && nearest <= result.steps.size()) {
            DiskResult.Step step = result.steps.get(nearest - 1);
            return "Step " + nearest + ": " + step.from + " → " + step.destination + "; distance "
                    + step.distance + "; " + UiSupport.stepReason(step.type);
        }
        return null;
    }
}
