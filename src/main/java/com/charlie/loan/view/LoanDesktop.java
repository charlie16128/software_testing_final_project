package com.charlie.loan.view;

import javax.swing.*;
import java.awt.*;

public final class LoanDesktop {
    private LoanDesktop() {}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("貸款評分與審核系統");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(new LoanPanel());
            frame.setMinimumSize(new Dimension(940, 650));
            frame.setSize(1160, 740);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
