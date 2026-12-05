package com.task.laboratornaya1.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Окно ввода парольной фразы, из которой формируется ключ расшифрования
 * файла базы данных пользователей. Показывается один раз при старте программы,
 * до открытия обычного окна входа (логин/пароль пользователя).
 */
public final class PassphraseDialog {

    private PassphraseDialog() {
    }

    /**
     * @param firstRun true, если постоянного зашифрованного файла базы ещё не существует
     *                 (первый запуск программы) - тогда меняется поясняющий текст.
     * @return введённая парольная фраза, либо {@code null}, если пользователь отказался от ввода.
     */
    public static String show(Component parent, boolean firstRun) {
        JPasswordField field = new JPasswordField(20);
        field.setEchoChar('*');

        String message = firstRun
                ? "Файл базы данных пользователей ещё не создан.\n" +
                "Придумайте парольную фразу для его шифрования.\n" +
                "ВНИМАНИЕ: эту фразу нужно будет вводить при КАЖДОМ запуске\n" +
                "программы - она нигде не сохраняется."
                : "Введите парольную фразу для расшифрования базы данных пользователей:";

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.add(new JLabel("<html>" + message.replace("\n", "<br>") + "</html>"), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Парольная фраза", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            String value = new String(field.getPassword());
            if (firstRun && value.isEmpty()) {
                JOptionPane.showMessageDialog(parent,
                        "Парольная фраза не может быть пустой.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            return value;
        }
    }
}