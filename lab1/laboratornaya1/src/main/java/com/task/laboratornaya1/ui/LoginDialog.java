package com.task.laboratornaya1.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Окно входа: запрашивает имя пользователя и пароль.
 * Символы пароля на экране всегда заменяются символом '*'.
 */
public final class LoginDialog {

    private LoginDialog() {
    }

    public record Credentials(String username, String password) {
    }

    /**
     * @return введённые логин/пароль, либо {@code null}, если пользователь нажал "Отмена"
     *         (это трактуется как отказ от входа и завершение работы программы).
     */
    public static Credentials show(Component parent, String errorMessage) {
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setEchoChar('*');

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        if (errorMessage != null) {
            JLabel errLabel = new JLabel(errorMessage);
            errLabel.setForeground(Color.RED);
            panel.add(errLabel);
        }
        panel.add(new JLabel("Имя пользователя:"));
        panel.add(usernameField);
        panel.add(new JLabel("Пароль:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(parent, panel,
                "Вход в программу", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        return new Credentials(usernameField.getText().trim(), new String(passwordField.getPassword()));
    }
}