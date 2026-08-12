package com.finance.manager;

import com.finance.manager.ui.MainFrame;
import com.finance.manager.util.Database;

import javax.swing.SwingUtilities;

public class PersonalFinanceManagerApplication {

    public static void main(String[] args) {
        try {
            Database.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
