package dashboard;

import javax.swing.*;
import java.awt.*;
import student.StudentPanel;
import question.QuestionPanel;
import exam.ExamPanel;
import result.ResultPanel;

public class DashboardFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private String role, username;
    private Color navy = new Color(30, 58, 95);
    private JLabel pageTitle;

    public DashboardFrame(String role, String username) {
        this.role = role;
        this.username = username;
        setTitle("Smart Examination System");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(225, 700));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  SMART EXAM");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 22));
        logo.setBorder(BorderFactory.createEmptyBorder(25, 5, 30, 5));
        sidebar.add(logo);

        if (role.equals("Admin")) {
            addMenu(sidebar, "Dashboard", this::showHome);
            addMenu(sidebar, "Students", () -> showPage("Students", new StudentPanel()));
            addMenu(sidebar, "Questions", () -> showPage("Questions", new QuestionPanel()));
            addMenu(sidebar, "Examinations", () -> showPage("Examinations", new ExamPanel(username, true)));
            addMenu(sidebar, "Results", () -> showPage("Results", new ResultPanel(null)));
        } else {
            addMenu(sidebar, "Dashboard", this::showHome);
            addMenu(sidebar, "Take Exam", () -> showPage("Take Exam", new ExamPanel(username, false)));
            addMenu(sidebar, "My Results", () -> showPage("My Results", new ResultPanel(username)));
        }

        sidebar.add(Box.createVerticalGlue());
        addMenu(sidebar, "Logout", () -> {
            dispose();
            new login.LoginFrame();
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Arial", Font.BOLD, 23));
        pageTitle.setForeground(navy);
        JLabel user = new JLabel("Welcome, " + username + "  (" + role + ")  ");
        header.add(pageTitle, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        content.add(homePanel(), "Dashboard");
        JPanel center = new JPanel(new BorderLayout());
        center.add(header, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        setVisible(true);
    }

    private void addMenu(JPanel side, String text, Runnable action) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(225, 48));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Color.WHITE);
        b.setBackground(navy);
        b.setFont(new Font("Arial", Font.PLAIN, 15));
        b.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 8));
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        side.add(b);
    }

    private JPanel homePanel() {
        JPanel p = new JPanel(new GridLayout(2, 2, 18, 18));
        p.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));
        p.setBackground(new Color(245, 247, 250));
        if (role.equals("Admin")) {
            p.add(card("STUDENTS", String.valueOf(database.DataStore.students().size()), new Color(52,152,219)));
            p.add(card("QUESTIONS", String.valueOf(database.DataStore.questions().size()), new Color(46,204,113)));
            p.add(card("EXAMS", "Available", new Color(243,156,18)));
            p.add(card("RESULTS", String.valueOf(database.DataStore.results().size()), new Color(155,89,182)));
        } else {
            p.add(card("WELCOME", username, new Color(52,152,219)));
            p.add(card("AVAILABLE QUESTIONS", String.valueOf(database.DataStore.questions().size()), new Color(46,204,113)));
            p.add(card("EXAM", "Ready", new Color(243,156,18)));
            p.add(card("MY RESULTS", String.valueOf(database.DataStore.results().stream().filter(x -> x.student.equals(username)).count()), new Color(155,89,182)));
        }
        return p;
    }

    private JPanel card(String title, String value, Color color) {
        JPanel p = new JPanel(new GridLayout(2,1,5,5));
        p.setBackground(color);
        p.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel v = new JLabel(value);
        v.setForeground(Color.WHITE);
        v.setFont(new Font("Arial", Font.BOLD, 28));
        p.add(t); p.add(v);
        return p;
    }

    private void showHome() { showPage("Dashboard", homePanel()); }

    private void showPage(String title, JPanel panel) {
        pageTitle.setText(title);
        content.add(panel, title);
        cards.show(content, title);
        content.revalidate();
        content.repaint();
    }
}
