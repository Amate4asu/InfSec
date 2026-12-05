package com.task.laboratornaya1.ui;

import com.task.laboratornaya1.util.Constants;

import javax.swing.*;
import java.awt.*;

/**
 * Пункт меню "Справка -> О программе": информация об авторе и индивидуальном задании.
 */
public final class AboutDialog {

    private AboutDialog() {
    }

    public static void show(Component parent) {
        JTextArea area = new JTextArea(Constants.AUTHOR_INFO);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFont(area.getFont().deriveFont(Font.PLAIN, 13f));
        JOptionPane.showMessageDialog(parent, area, "О программе", JOptionPane.INFORMATION_MESSAGE);
    }
}