package com.task.laboratornaya1.ui;

import com.task.laboratornaya1.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Просмотр списка зарегистрированных пользователей и их параметров.
 * Реализованы оба варианта, предусмотренных заданием:
 *  - вкладка "Таблица" - весь список целиком в одном окне;
 *  - вкладка "Поэлементно" - просмотр по одному пользователю с возможностью
 *    перемещения к началу/концу списка (кнопки "В начало", "Назад", "Вперёд", "В конец").
 */
public final class UserListDialog {

    private UserListDialog() {
    }

    public static void show(Component parent, List<User> users) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Таблица (весь список)", buildTablePanel(users));
        tabs.addTab("Поэлементно", buildElementByElementPanel(users));

        tabs.setPreferredSize(new Dimension(700, 420));
        JOptionPane.showMessageDialog(parent, tabs, "Список пользователей", JOptionPane.PLAIN_MESSAGE);
    }

    private static JComponent buildTablePanel(List<User> users) {
        String[] columns = {"Имя", "Заблокирован", "Ограничения пароля", "Мин. длина", "Срок действия (мес.)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (User u : users) {
            model.addRow(new Object[]{
                    u.getUsername(),
                    u.isLocked() ? "Да" : "Нет",
                    u.isRestrictionsEnabled() ? "Да" : "Нет",
                    u.getMinPasswordLength(),
                    u.getPasswordExpiryMonths() == 0 ? "Бессрочный" : String.valueOf(u.getPasswordExpiryMonths())
            });
        }
        JTable table = new JTable(model);
        return new JScrollPane(table);
    }

    private static JComponent buildElementByElementPanel(List<User> users) {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        JTextArea details = new JTextArea(8, 40);
        details.setEditable(false);
        details.setLineWrap(true);

        int[] index = {0};

        Runnable refresh = () -> {
            if (users.isEmpty()) {
                details.setText("Список пользователей пуст.");
                return;
            }
            User u = users.get(index[0]);
            details.setText(
                    "Пользователь (" + (index[0] + 1) + " из " + users.size() + "):\n\n" +
                            "Имя: " + u.getUsername() + "\n" +
                            "Заблокирован: " + (u.isLocked() ? "Да" : "Нет") + "\n" +
                            "Ограничения на пароль: " + (u.isRestrictionsEnabled() ? "Да" : "Нет") + "\n" +
                            "Минимальная длина пароля: " + u.getMinPasswordLength() + "\n" +
                            "Срок действия пароля: " +
                            (u.getPasswordExpiryMonths() == 0 ? "бессрочный" : u.getPasswordExpiryMonths() + " мес.") + "\n" +
                            "Дата установки пароля: " + (u.getPasswordSetDate() == null ? "-" : u.getPasswordSetDate())
            );
        };

        JButton first = new JButton("<< В начало");
        JButton prev = new JButton("< Назад");
        JButton next = new JButton("Вперёд >");
        JButton last = new JButton("В конец >>");

        first.addActionListener(e -> { index[0] = 0; refresh.run(); });
        prev.addActionListener(e -> { if (index[0] > 0) index[0]--; refresh.run(); });
        next.addActionListener(e -> { if (index[0] < users.size() - 1) index[0]++; refresh.run(); });
        last.addActionListener(e -> { index[0] = Math.max(0, users.size() - 1); refresh.run(); });

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(first);
        buttons.add(prev);
        buttons.add(next);
        buttons.add(last);

        panel.add(new JScrollPane(details), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        refresh.run();
        return panel;
    }
}