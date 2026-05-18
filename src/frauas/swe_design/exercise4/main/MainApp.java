package frauas.swe_design.exercise4.main;

import frauas.swe_design.exercise4.controller.*;
import frauas.swe_design.exercise4.ui.*;

import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        Controller controller = new Controller();

        TimeTrigger timer = new TimeTrigger(controller, 20);
        timer.start();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Gui window = new Gui(controller);
                window.setLocationRelativeTo(null); // Center on screen
                window.setVisible(true);
            }
        });
    }
}