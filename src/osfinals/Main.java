package osfinals;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screens = new JPanel(cardLayout);

    public Main() {
        super("Group 03 | Operating Systems Simulator");
        UiSupport.configureTheme();
        screens.setBackground(UiSupport.BASE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(screens);
        screens.add(createMenu(), "Menu");
        addModules();
        setMinimumSize(new Dimension(900, 680));
        setSize(1120, 800);
        setLocationRelativeTo(null);
    }

    private JPanel createMenu() {
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setBackground(UiSupport.BASE);
        JPanel content = new JPanel(new BorderLayout(0, 24));
        content.setPreferredSize(new Dimension(800, 390));
        content.setOpaque(false);
        JPanel introduction = new JPanel(new BorderLayout(0, 8));
        introduction.setOpaque(false);
        introduction.add(UiSupport.heading("Group 03 Operating Systems Simulator"), BorderLayout.NORTH);
        introduction.add(UiSupport.hint("Choose an algorithm, enter a workload, and follow each scheduling decision."), BorderLayout.SOUTH);
        content.add(introduction, BorderLayout.NORTH);

        JPanel groups = new JPanel(new GridLayout(1, 2, 20, 0));
        groups.setOpaque(false);
        groups.add(createGroup("CPU Scheduling", new String[] {"Priority", "Round Robin"}));
        groups.add(createGroup("Disk Scheduling", new String[] {"FCFS", "C-SCAN"}));
        content.add(groups, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(UiSupport.hint("Offline Java application"));
        JButton about = UiSupport.button("About", () -> showAbout());
        JButton exit = UiSupport.button("Exit", () -> dispose());
        footer.add(about);
        footer.add(exit);
        content.add(footer, BorderLayout.SOUTH);
        menu.add(content);
        return menu;
    }

    private JPanel createGroup(String title, String[] modules) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(Color.WHITE);
        group.setBorder(UiSupport.sectionBorder());
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 17f));
        group.add(label);
        group.add(Box.createVerticalStrut(6));
        group.add(UiSupport.hint(title.startsWith("CPU") ? "Process timing and CPU execution" : "Request order and disk head movement"));
        group.add(Box.createVerticalStrut(18));
        for (String module : modules) {
            JButton button = UiSupport.button(module, () -> cardLayout.show(screens, module));
            button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
            button.setPreferredSize(new Dimension(330, 43));
            group.add(button);
            group.add(Box.createVerticalStrut(10));
        }
        UiSupport.alignLeft(group);
        return group;
    }

    private void addModules() {
        screens.add(new CpuPanel(false, () -> showMenu()), "Priority");
        screens.add(new CpuPanel(true, () -> showMenu()), "Round Robin");
        screens.add(new DiskPanel(false, () -> showMenu()), "FCFS");
        screens.add(new DiskPanel(true, () -> showMenu()), "C-SCAN");
    }

    void showMenu() {
        cardLayout.show(screens, "Menu");
    }

    void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Group 03\nTorda (leader), Ancheta, Cariño, and Roa\n\n"
                + "Four scheduling algorithms · Java Swing · Offline\n"
                + "Owners, section, and repository: pending group confirmation.\n"
                + "AI implementation and test assistance is disclosed in TOOL_USE.md.",
                "About Group 03", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiSupport.configureTheme();
            new Main().setVisible(true);
        });
    }
}
