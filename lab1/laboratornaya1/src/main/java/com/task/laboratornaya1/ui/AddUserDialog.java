package com.task.laboratornaya1.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог добавления нового пользователя администратором.
 * Пользователь добавляется с пустым паролем (строка нулевой длины) -
 * обязательная смена пароля произойдёт при первом входе этого пользователя.
 */
public final class AddUserDialog {

    private AddUserDialog() {
    }

    /**
     * @return введённое имя пользователя, либо {@code null}, если ввод отменён.
     */
    public static String show(Component parent) {
        JTextField nameField = new JTextField(20);
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Имя нового пользователя:"));
        panel.add(nameField);

        int result = JOptionPane.showConfirmDialog(parent, panel,
                "Добавление пользователя", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        return nameField.getText().trim();
    }
}