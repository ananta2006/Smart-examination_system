package question;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import database.DataStore;
import database.DataStore.Question;

public class QuestionPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public QuestionPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        model=new DefaultTableModel(new String[]{"Question","Option A","Option B","Option C","Option D","Answer"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        table=new JTable(model); table.setRowHeight(26); refresh();
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add=new JButton("Add Question"), del=new JButton("Delete Question"), ref=new JButton("Refresh");
        add.addActionListener(e->addQuestion()); del.addActionListener(e->deleteQuestion()); ref.addActionListener(e->refresh());
        buttons.add(add);buttons.add(del);buttons.add(ref);
        add(new JLabel("  Question Management"),BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);add(buttons,BorderLayout.SOUTH);
    }

    private void refresh(){
        model.setRowCount(0);
        for(Question q:DataStore.questions()) model.addRow(new Object[]{q.text,q.a,q.b,q.c,q.d,q.answer});
    }

    private void addQuestion(){
        JTextField q=new JTextField(),a=new JTextField(),b=new JTextField(),c=new JTextField(),d=new JTextField();
        JComboBox<String> ans=new JComboBox<>(new String[]{"A","B","C","D"});
        Object[] fields={"Question",q,"Option A",a,"Option B",b,"Option C",c,"Option D",d,"Correct Answer",ans};
        if(JOptionPane.showConfirmDialog(this,fields,"Add MCQ",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(q.getText().trim().isEmpty()||a.getText().trim().isEmpty()||b.getText().trim().isEmpty()||c.getText().trim().isEmpty()||d.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Please fill all fields.");return;
            }
            ArrayList<Question> list=DataStore.questions();
            list.add(new Question(q.getText().trim(),a.getText().trim(),b.getText().trim(),c.getText().trim(),d.getText().trim(),ans.getSelectedItem().toString()));
            DataStore.saveQuestions(list);refresh();
        }
    }

    private void deleteQuestion(){
        int row=table.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a question first.");return;}
        if(JOptionPane.showConfirmDialog(this,"Delete selected question?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            ArrayList<Question> list=DataStore.questions();
            list.remove(row);DataStore.saveQuestions(list);refresh();
        }
    }
}
