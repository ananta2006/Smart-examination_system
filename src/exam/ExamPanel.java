package exam;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import database.DataStore;
import database.DataStore.Question;
import database.DataStore.ExamResult;

public class ExamPanel extends JPanel {
    private String username;
    private boolean admin;
    private java.util.List<Question> questions;
    private int index = 0, score = 0, seconds;
    private ButtonGroup group;
    private JRadioButton[] options;
    private JLabel questionLabel, timerLabel;
    private javax.swing.Timer timer;
    private boolean finished = false;

    public ExamPanel(String username, boolean admin) {
        this.username = username;
        this.admin = admin;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));
        setBackground(new Color(245, 247, 250));

        if (admin) {
            showAdminTimeSettings();
            return;
        }

        seconds = DataStore.examDurationMinutes() * 60;
        questions = DataStore.questions();
        if (questions.isEmpty()) {
            add(new JLabel("No questions available. Please contact Admin."), BorderLayout.CENTER);
            return;
        }
        Collections.shuffle(questions);

        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("MCQ Examination");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        timerLabel = new JLabel(formatTime(seconds));
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        top.add(title, BorderLayout.WEST);
        top.add(timerLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(5, 1, 8, 8));
        center.setBackground(getBackground());
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        center.add(questionLabel);
        options = new JRadioButton[4];
        group = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            options[i].setBackground(getBackground());
            options[i].setFont(new Font("Arial", Font.PLAIN, 16));
            group.add(options[i]);
            center.add(options[i]);
        }
        add(center, BorderLayout.CENTER);

        JButton next = new JButton("Next / Submit");
        next.addActionListener(e -> nextQuestion());
        add(next, BorderLayout.SOUTH);
        showQuestion();

        timer = new javax.swing.Timer(1000, e -> {
            seconds--;
            timerLabel.setText(formatTime(seconds));
            if (seconds <= 0) finishExam();
        });
        timer.start();
    }

    private void showAdminTimeSettings() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        JLabel heading = new JLabel("Examination Settings");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        add(heading, c);

        c.gridy++;
        JLabel info = new JLabel("Set the time limit for student examinations.");
        info.setFont(new Font("Arial", Font.PLAIN, 15));
        add(info, c);

        c.gridy++;
        c.gridwidth = 1;
        c.gridx = 0;
        add(new JLabel("Exam Duration:"), c);

        String[] durations = {"5 Minutes", "10 Minutes", "15 Minutes", "20 Minutes", "30 Minutes", "45 Minutes", "60 Minutes"};
        JComboBox<String> durationBox = new JComboBox<>(durations);
        int current = DataStore.examDurationMinutes();
        durationBox.setSelectedItem(current + " Minutes");
        c.gridx = 1;
        add(durationBox, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        JButton saveButton = new JButton("Save Exam Time");
        saveButton.setFont(new Font("Arial", Font.BOLD, 15));
        saveButton.addActionListener(e -> {
            String selected = (String) durationBox.getSelectedItem();
            int minutes = Integer.parseInt(selected.split(" ")[0]);
            try {
                DataStore.saveExamDurationMinutes(minutes);
                JOptionPane.showMessageDialog(this,
                    "Exam time successfully saved: " + minutes + " minutes.\nStudents will get this time in their next exam.",
                    "Settings Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(saveButton, c);

        c.gridy++;
        JLabel currentLabel = new JLabel("Current exam time: " + current + " minutes");
        currentLabel.setForeground(new Color(30, 90, 150));
        add(currentLabel, c);
    }

    private String formatTime(int value) {
        return String.format("Time: %02d:%02d", value / 60, value % 60);
    }

    private void showQuestion() {
        Question q = questions.get(index);
        questionLabel.setText("Question " + (index + 1) + " of " + questions.size() + ": " + q.text);
        String[] values = {q.a, q.b, q.c, q.d};
        for (int i = 0; i < 4; i++) {
            options[i].setText((char) ('A' + i) + ". " + values[i]);
            options[i].setSelected(false);
        }
    }

    private void nextQuestion() {
        if (finished) return;
        String answer = null;
        for (int i = 0; i < 4; i++) {
            if (options[i].isSelected()) answer = String.valueOf((char) ('A' + i));
        }
        if (answer != null && answer.equals(questions.get(index).answer)) score++;
        index++;
        if (index >= questions.size()) finishExam();
        else showQuestion();
    }

    private void finishExam() {
        if (finished) return;
        finished = true;
        if (timer != null) timer.stop();
        ArrayList<ExamResult> list = DataStore.results();
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        list.add(new ExamResult(username, score, questions.size(), date));
        DataStore.saveResults(list);
        JOptionPane.showMessageDialog(this, "Exam submitted!\nYour score: " + score + " / " + questions.size());
        removeAll();
        add(new JLabel("Exam completed. Your result has been saved.", SwingConstants.CENTER), BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
