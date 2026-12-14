package database;

import java.io.*;
import java.util.*;

public class DataStore {

    private static final String DIR = "data";

    public static class Student implements Serializable {
        private static final long serialVersionUID = 1L;
        public String id, name, username, password;
        public Student(String id, String name, String username, String password) {
            this.id = id; this.name = name; this.username = username; this.password = password;
        }
    }

    public static class Question implements Serializable {
        private static final long serialVersionUID = 1L;
        public String text, a, b, c, d, answer;
        public Question(String text, String a, String b, String c, String d, String answer) {
            this.text=text; this.a=a; this.b=b; this.c=c; this.d=d; this.answer=answer;
        }
    }

    public static class ExamResult implements Serializable {
        private static final long serialVersionUID = 1L;
        public String student, date;
        public int score, total;
        public ExamResult(String student, int score, int total, String date) {
            this.student=student; this.score=score; this.total=total; this.date=date;
        }
    }

    private static String path(String name) {
        new File(DIR).mkdirs();
        return DIR + File.separator + name;
    }

    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> read(String file) {
        File f = new File(path(file));
        if (!f.exists()) return new ArrayList<T>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (ArrayList<T>) in.readObject();
        } catch (Exception e) {
            return new ArrayList<T>();
        }
    }

    private static void write(String file, ArrayList<?> data) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path(file)))) {
            out.writeObject(data);
        } catch (IOException e) {
            throw new RuntimeException("Could not save data: " + e.getMessage());
        }
    }

    public static ArrayList<Student> students() { return read("students.dat"); }
    public static ArrayList<Question> questions() { return read("questions.dat"); }
    public static ArrayList<ExamResult> results() { return read("results.dat"); }

    public static void saveStudents(ArrayList<Student> x) { write("students.dat", x); }
    public static void saveQuestions(ArrayList<Question> x) { write("questions.dat", x); }
    public static void saveResults(ArrayList<ExamResult> x) { write("results.dat", x); }

    // Exam duration is stored separately so it remains saved after closing the application.
    public static int examDurationMinutes() {
        Properties settings = new Properties();
        File f = new File(path("exam_settings.properties"));
        if (f.exists()) {
            try (FileInputStream in = new FileInputStream(f)) {
                settings.load(in);
                int minutes = Integer.parseInt(settings.getProperty("durationMinutes", "5"));
                if (minutes == 5 || minutes == 10 || minutes == 15 || minutes == 20 ||
                    minutes == 30 || minutes == 45 || minutes == 60) return minutes;
            } catch (Exception e) {
                // Use the default duration if the settings file is missing or invalid.
            }
        }
        return 5;
    }

    public static void saveExamDurationMinutes(int minutes) {
        if (!(minutes == 5 || minutes == 10 || minutes == 15 || minutes == 20 ||
              minutes == 30 || minutes == 45 || minutes == 60)) {
            throw new IllegalArgumentException("Invalid exam duration.");
        }
        Properties settings = new Properties();
        settings.setProperty("durationMinutes", String.valueOf(minutes));
        try (FileOutputStream out = new FileOutputStream(path("exam_settings.properties"))) {
            settings.store(out, "Smart Examination System Settings");
        } catch (IOException e) {
            throw new RuntimeException("Could not save exam time: " + e.getMessage());
        }
    }

    public static void seedQuestions() {
        ArrayList<Question> q = questions();
        if (!q.isEmpty()) return;
        q.add(new Question("Which language is used for Android development?", "Java", "HTML", "CSS", "SQL", "A"));
        q.add(new Question("Which component creates a button in Swing?", "JLabel", "JButton", "JFrame", "JTextField", "B"));
        q.add(new Question("What is the size of int in Java?", "8 bit", "16 bit", "32 bit", "64 bit", "C"));
        q.add(new Question("Which keyword is used for inheritance?", "implements", "extends", "inherits", "super", "B"));
        q.add(new Question("Which method starts a Java application?", "start()", "run()", "main()", "init()", "C"));
        saveQuestions(q);
    }
}
