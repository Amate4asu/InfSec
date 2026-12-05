package com.task.laboratornaya1.ui;

import com.task.laboratornaya1.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Позволяет администратору выбрать пользователя из списка и изменить его
 * параметры: блокировку учётной записи, включение ограничений на пароль,
 * минимальную длину пароля и срок его действия.
 * (Пароль конкретного пользователя администратор напрямую не назначает -
 * пользователь всегда сам задаёт пароль при первом входе.)
 */
public final class UserManageDialog {

    private UserManageDialog() {
    }

    public record Result(User user, boolean locked, boolean restrictionsEnabled,
                         int minPasswordLength, int expiryMonths) {
    }

    public static Result show(Component parent, List<User> users, String adminUsername) {
        // администратор не блокирует и не редактирует сам себя через этот диалог
        List<User> editable = users.stream()
                .filter(u -> !u.getUsername().equals(adminUsername))
                .toList();

        if (editable.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "Нет пользователей, доступных для редактирования (кроме администратора).",
                    "Список пуст", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }

        JComboBox<User> combo = new JComboBox<>(editable.toArray(new User[0]));
        JCheckBox lockedBox = new JCheckBox("Учётная запись заблокирована");
        JCheckBox restrictionsBox = new JCheckBox("Включены ограничения на выбираемый пароль");
        JSpinner minLengthSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 64, 1));
        JSpinner expirySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));

        Runnable loadSelected = () -> {
            User u = (User) combo.getSelectedItem();
            if (u == null) return;
            lockedBox.setSelected(u.isLocked());
            restrictionsBox.setSelected(u.isRestrictionsEnabled());
            minLengthSpinner.setValue(u.getMinPasswordLength());
            expirySpinner.setValue(u.getPasswordExpiryMonths());
        };
        combo.addActionListener(e -> loadSelected.run());
        loadSelected.run();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Пользователь:"));
        panel.add(combo);
        panel.add(lockedBox);
        panel.add(restrictionsBox);
        panel.add(new JLabel("Минимальная длина пароля (0 = не задана):"));
        panel.add(minLengthSpinner);
        panel.add(new JLabel("Срок действия пароля, мес. (0 = бессрочный):"));
        panel.add(expirySpinner);

        int result = JOptionPane.showConfirmDialog(parent, panel,
                "Управление пользователем", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        User selected = (User) combo.getSelectedItem();
        return new Result(selected, lockedBox.isSelected(), restrictionsBox.isSelected(),
                (Integer) minLengthSpinner.getValue(), (Integer) expirySpinner.getValue());
    }
}