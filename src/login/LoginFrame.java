package login;

import javax.swing.*;
import java.awt.*;
import database.DataStore;
import database.DataStore.Student;
import dashboard.DashboardFrame;

public class LoginFrame extends JFrame {
    private JTextField username;
    private JPasswordField password;
    private JComboBox<String> role;

    public LoginFrame() {
        setTitle("Smart Examination System - Login");
        setSize(850, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(30, 58, 95));
        JLabel brand = new JLabel("<html><center>SMART EXAM<br><font size='4'>Examination System</font></center></html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 30));
        left.add(brand);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(new Color(245, 247, 250));
        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBackground(right.getBackground());
        form.setPreferredSize(new Dimension(300, 330));

        JLabel title = new JLabel("Welcome Back!");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(30, 58, 95));
        username = new JTextField();
        password = new JPasswordField();
        role = new JComboBox<>(new String[]{"Admin", "Student"});
        JButton show = new JButton("Show / Hide Password");
        show.addActionListener(e -> password.setEchoChar(password.getEchoChar() == 0 ? '\u2022' : (char)0));
        JButton login = new JButton("LOGIN");
        login.setBackground(new Color(30, 58, 95));
        login.setForeground(Color.WHITE);
        login.addActionListener(e -> authenticate());

        form.add(title);
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(show);
        form.add(new JLabel("Login As"));
        form.add(role);
        form.add(login);
        right.add(form);

        add(left);
        add(right);
        setVisible(true);
    }

    private void authenticate() {
        String u = username.getText().trim();
        String p = new String(password.getPassword());
        String r = (String) role.getSelectedItem();

        if ("Admin".equals(r) && u.equals("admin") && p.equals("admin123")) {
            openDashboard("Admin", u);
            return;
        }

        if ("Student".equals(r)) {
            for (Student s : DataStore.students()) {
                if (s.username.equals(u) && s.password.equals(p)) {
                    openDashboard("Student", s.username);
                    return;
                }
            }
        }

        JOptionPane.showMessageDialog(this,
            "Invalid login. Admin: admin / admin123. Students must be added by Admin.",
            "Login Failed", JOptionPane.ERROR_MESSAGE);
    }

    private void openDashboard(String role, String username) {
        dispose();
        new DashboardFrame(role, username);
    }
}
