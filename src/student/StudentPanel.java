package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import database.DataStore;
import database.DataStore.Student;

public class StudentPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public StudentPanel() {
        setLayout(new BorderLayout(10,10));
        setBackground(new Color(245,247,250));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        String[] cols = {"Student ID","Name","Username"};
        model = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        refresh();

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Student");
        JButton update = new JButton("Update Student");
        JButton delete = new JButton("Delete Student");
        JButton refresh = new JButton("Refresh");
        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        refresh.addActionListener(e -> refresh());
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(refresh);

        add(new JLabel("  Student Management", SwingConstants.LEFT),BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        add(buttons,BorderLayout.SOUTH);
    }

    private void refresh() {
        model.setRowCount(0);
        for(Student s:DataStore.students()) model.addRow(new Object[]{s.id,s.name,s.username});
    }

    private void addStudent() {
        JTextField id=new JTextField(), name=new JTextField(), user=new JTextField(), pass=new JTextField();
        Object[] fields={"Student ID",id,"Full Name",name,"Username",user,"Password",pass};
        if(JOptionPane.showConfirmDialog(this,fields,"Add Student",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) {
            if(id.getText().trim().isEmpty() || name.getText().trim().isEmpty() || user.getText().trim().isEmpty() || pass.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this,"All fields are required."); return;
            }
            ArrayList<Student> list=DataStore.students();
            for(Student s:list) if(s.id.equals(id.getText().trim()) || s.username.equals(user.getText().trim())) {
                JOptionPane.showMessageDialog(this,"Student ID or username already exists."); return;
            }
            list.add(new Student(id.getText().trim(),name.getText().trim(),user.getText().trim(),pass.getText()));
            DataStore.saveStudents(list); refresh();
        }
    }

    private void updateStudent() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a student first.");return;}
        String id=model.getValueAt(row,0).toString();
        ArrayList<Student> list=DataStore.students();
        for(Student s:list) if(s.id.equals(id)) {
            JTextField name=new JTextField(s.name), user=new JTextField(s.username), pass=new JTextField(s.password);
            Object[] fields={"Name",name,"Username",user,"Password",pass};
            if(JOptionPane.showConfirmDialog(this,fields,"Update Student",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) {
                s.name=name.getText().trim(); s.username=user.getText().trim(); s.password=pass.getText();
                DataStore.saveStudents(list); refresh();
            }
            return;
        }
    }

    private void deleteStudent() {
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a student first.");return;}
        String id=model.getValueAt(row,0).toString();
        if(JOptionPane.showConfirmDialog(this,"Delete selected student?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            ArrayList<Student> list=DataStore.students();
            list.removeIf(s -> s.id.equals(id));
            DataStore.saveStudents(list); refresh();
        }
    }
}
