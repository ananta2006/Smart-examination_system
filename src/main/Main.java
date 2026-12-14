package main;

import javax.swing.SwingUtilities;
import database.DataStore;
import login.LoginFrame;

public class Main {
    public static void main(String[] args) {
        DataStore.seedQuestions();
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
