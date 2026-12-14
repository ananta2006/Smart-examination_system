package result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

import database.DataStore;
import database.DataStore.ExamResult;

public class ResultPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private final String username;

    public ResultPanel(String username) {
        this.username = username;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] cols = {"Student Username", "Obtained Marks", "Total Marks", "Date", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        JLabel heading = new JLabel(username == null
                ? "  All Examination Results"
                : "  My Results");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (username == null) {
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

            JButton addButton = new JButton("Add Result");
            JButton updateButton = new JButton("Update Result");
            JButton deleteButton = new JButton("Delete Result");

            addButton.addActionListener(e -> addResult());
            updateButton.addActionListener(e -> updateResult());
            deleteButton.addActionListener(e -> deleteResult());

            buttons.add(addButton);
            buttons.add(updateButton);
            buttons.add(deleteButton);
            add(buttons, BorderLayout.SOUTH);
        }

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);

        ArrayList<ExamResult> results = DataStore.results();

        for (ExamResult result : results) {
            if (username == null || result.student.equals(username)) {
                String status = result.total > 0 && (result.score * 100.0 / result.total) >= 40
                        ? "Pass" : "Fail";

                model.addRow(new Object[]{
                        result.student,
                        result.score,
                        result.total,
                        result.date,
                        status
                });
            }
        }
    }

    private void addResult() {
        JTextField studentField = new JTextField();
        JTextField scoreField = new JTextField();
        JTextField totalField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());

        JPanel panel = createForm(studentField, scoreField, totalField, dateField);

        int choice = JOptionPane.showConfirmDialog(
                this, panel, "Add New Result",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            try {
                String student = studentField.getText().trim();
                int score = Integer.parseInt(scoreField.getText().trim());
                int total = Integer.parseInt(totalField.getText().trim());
                String date = dateField.getText().trim();

                validateResult(student, score, total, date);

                ArrayList<ExamResult> results = DataStore.results();
                results.add(new ExamResult(student, score, total, date));
                DataStore.saveResults(results);

                refreshTable();
                JOptionPane.showMessageDialog(this, "Result added successfully.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Marks must be valid numbers.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateResult() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a result to update.");
            return;
        }

        ArrayList<ExamResult> results = DataStore.results();
        if (selectedRow >= results.size()) {
            refreshTable();
            return;
        }

        ExamResult oldResult = results.get(selectedRow);

        JTextField studentField = new JTextField(oldResult.student);
        JTextField scoreField = new JTextField(String.valueOf(oldResult.score));
        JTextField totalField = new JTextField(String.valueOf(oldResult.total));
        JTextField dateField = new JTextField(oldResult.date);

        JPanel panel = createForm(studentField, scoreField, totalField, dateField);

        int choice = JOptionPane.showConfirmDialog(
                this, panel, "Update Result",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            try {
                String student = studentField.getText().trim();
                int score = Integer.parseInt(scoreField.getText().trim());
                int total = Integer.parseInt(totalField.getText().trim());
                String date = dateField.getText().trim();

                validateResult(student, score, total, date);

                results.set(selectedRow, new ExamResult(student, score, total, date));
                DataStore.saveResults(results);

                refreshTable();
                JOptionPane.showMessageDialog(this, "Result updated successfully.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Marks must be valid numbers.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteResult() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a result to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this result?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            ArrayList<ExamResult> results = DataStore.results();

            if (selectedRow < results.size()) {
                results.remove(selectedRow);
                DataStore.saveResults(results);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Result deleted successfully.");
            }
        }
    }

    private JPanel createForm(JTextField student, JTextField score,
                              JTextField total, JTextField date) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));

        panel.add(new JLabel("Student Username:"));
        panel.add(student);
        panel.add(new JLabel("Obtained Marks:"));
        panel.add(score);
        panel.add(new JLabel("Total Marks:"));
        panel.add(total);
        panel.add(new JLabel("Date:"));
        panel.add(date);

        return panel;
    }

    private void validateResult(String student, int score, int total, String date) {
        if (student.isEmpty() || date.isEmpty()) {
            throw new IllegalArgumentException("Student username and date cannot be empty.");
        }

        if (total <= 0 || score < 0 || score > total) {
            throw new IllegalArgumentException(
                    "Marks must be valid. Obtained marks cannot exceed total marks."
            );
        }
    }
}
