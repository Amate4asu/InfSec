package com.task.laboratornaya1.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог смены пароля. Всегда запрашивает: старый пароль (для проверки прав
 * на смену), новый пароль и его подтверждение (повторный ввод).
 *
 * Если {@code mandatory == true} (первый вход пользователя либо истёк срок
 * действия пароля), диалог нельзя отменить - только ввести новый пароль
 * или завершить работу программы (кнопка "Отмена" в этом случае означает выход).
 */
public final class ChangePasswordDialog {

    private ChangePasswordDialog() {
    }

    public record Input(String oldPassword, String newPassword, String confirmPassword) {
    }

    public static Input show(Component parent, boolean mandatory, String infoMessage) {
        JPasswordField oldField = new JPasswordField(20);
        JPasswordField newField = new JPasswordField(20);
        JPasswordField confirmField = new JPasswordField(20);
        oldField.setEchoChar('*');
        newField.setEchoChar('*');
        confirmField.setEchoChar('*');

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        if (infoMessage != null) {
            JLabel info = new JLabel("<html>" + infoMessage.replace("\n", "<br>") + "</html>");
            info.setForeground(new Color(150, 90, 0));
            panel.add(info);
        }
        panel.add(new JLabel("Старый пароль:"));
        panel.add(oldField);
        panel.add(new JLabel("Новый пароль:"));
        panel.add(newField);
        panel.add(new JLabel("Подтверждение нового пароля:"));
        panel.add(confirmField);

        String cancelLabel = mandatory ? "Завершить работу" : "Отмена";
        Object[] options = {"OK", cancelLabel};

        int result = JOptionPane.showOptionDialog(parent, panel,
                mandatory ? "Обязательная смена пароля" : "Смена пароля",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (result != JOptionPane.OK_OPTION && result != 0) {
            return null;
        }
        return new Input(new String(oldField.getPassword()), new String(newField.getPassword()),
                new String(confirmField.getPassword()));
    }
}