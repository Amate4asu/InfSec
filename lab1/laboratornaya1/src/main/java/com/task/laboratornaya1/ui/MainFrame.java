package com.task.laboratornaya1.ui;

import com.task.laboratornaya1.model.User;
import com.task.laboratornaya1.service.AuthService;
import com.task.laboratornaya1.service.PasswordPolicy;
import com.task.laboratornaya1.service.SessionManager;
import com.task.laboratornaya1.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Главное окно программы. Набор доступных функций зависит от роли вошедшего
 * пользователя: администратор (ADMIN) видит меню "Администрирование",
 * обычный пользователь - только смену своего пароля и выход.
 */
public final class MainFrame extends JFrame {

    private final AuthService authService;
    private final SessionManager sessionManager;
    private User currentUser;
    private final JLabel statusBar = new JLabel();

    public MainFrame(AuthService authService, SessionManager sessionManager, User currentUser) {
        super(Constants.APP_TITLE);
        this.authService = authService;
        this.sessionManager = sessionManager;
        this.currentUser = currentUser;

        boolean admin = authService.isAdmin(currentUser);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitProgram();
            }
        });

        setJMenuBar(buildMenuBar(admin));
        add(buildToolBar(admin), BorderLayout.NORTH);
        add(buildCenterPanel(admin), BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        updateStatusBar();

        setSize(760, 480);
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar(boolean admin) {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Завершение работы");
        exitItem.addActionListener(e -> exitProgram());
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu userMenu = new JMenu("Пользователь");
        JMenuItem changePasswordItem = new JMenuItem("Сменить пароль");
        changePasswordItem.addActionListener(e -> changeOwnPassword());
        userMenu.add(changePasswordItem);
        menuBar.add(userMenu);

        if (admin) {
            JMenu adminMenu = new JMenu("Администрирование");

            JMenuItem listItem = new JMenuItem("Список пользователей");
            listItem.addActionListener(e -> showUserList());
            adminMenu.add(listItem);

            JMenuItem addItem = new JMenuItem("Добавить пользователя");
            addItem.addActionListener(e -> addUser());
            adminMenu.add(addItem);

            JMenuItem manageItem = new JMenuItem("Управление пользователем (блокировка / ограничения)");
            manageItem.addActionListener(e -> manageUser());
            adminMenu.add(manageItem);

            menuBar.add(adminMenu);
        }

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> AboutDialog.show(this));
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private JToolBar buildToolBar(boolean admin) {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton changePwdBtn = new JButton("Сменить пароль");
        changePwdBtn.addActionListener(e -> changeOwnPassword());
        toolBar.add(changePwdBtn);

        if (admin) {
            JButton listBtn = new JButton("Список пользователей");
            listBtn.addActionListener(e -> showUserList());
            toolBar.add(listBtn);

            JButton addBtn = new JButton("Добавить пользователя");
            addBtn.addActionListener(e -> addUser());
            toolBar.add(addBtn);
        }

        toolBar.addSeparator();
        JButton exitBtn = new JButton("Выход");
        exitBtn.addActionListener(e -> exitProgram());
        toolBar.add(exitBtn);

        return toolBar;
    }

    private JComponent buildCenterPanel(boolean admin) {
        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setMargin(new Insets(10, 10, 10, 10));
        info.setText(admin
                ? "Вы вошли как администратор (" + Constants.ADMIN_USERNAME + ").\n\n" +
                "Доступные функции - в меню \"Администрирование\":\n" +
                " - просмотр списка пользователей и их параметров;\n" +
                " - добавление нового пользователя (с пустым паролем);\n" +
                " - блокировка учётной записи пользователя;\n" +
                " - включение/отключение ограничений на пароль;\n" +
                " - задание минимальной длины и срока действия пароля;\n" +
                " - смена собственного пароля администратора.\n"
                : "Вы вошли как пользователь \"" + currentUser.getUsername() + "\".\n\n" +
                "Доступна только функция смены собственного пароля\n" +
                "(меню \"Пользователь\" -> \"Сменить пароль\") и завершение работы.\n");
        return new JScrollPane(info);
    }

    private void updateStatusBar() {
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        statusBar.setText("Пользователь: " + currentUser.getUsername() +
                (authService.isAdmin(currentUser) ? " (администратор)" : " (пользователь)"));
    }

    // ---------------------------------------------------------------- actions

    private void changeOwnPassword() {
        ChangePasswordDialog.Input input = ChangePasswordDialog.show(this, false, null);
        if (input == null) {
            return; // пользователь отказался от смены пароля - это допустимо для не обязательной смены
        }
        try {
            PasswordPolicy.ValidationResult result = authService.tryChangePassword(
                    currentUser, input.oldPassword(), input.newPassword(), input.confirmPassword());
            if (!result.isValid()) {
                JOptionPane.showMessageDialog(this, result.getMessage(), "Пароль не подходит", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Пароль успешно изменён.", "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Ошибка базы данных: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUserList() {
        try {
            List<User> users = authService.listUsers();
            UserListDialog.show(this, users);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Ошибка базы данных: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addUser() {
        String name = AddUserDialog.show(this);
        if (name == null || name.isBlank()) {
            return;
        }
        try {
            if (authService.userExists(name)) {
                JOptionPane.showMessageDialog(this, "Пользователь с таким именем уже существует.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            authService.addUser(name);
            JOptionPane.showMessageDialog(this, "Пользователь \"" + name + "\" добавлен с пустым паролем.", "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Ошибка базы данных: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void manageUser() {
        try {
            List<User> users = authService.listUsers();
            UserManageDialog.Result result = UserManageDialog.show(this, users, Constants.ADMIN_USERNAME);
            if (result == null) {
                return;
            }
            authService.setLocked(result.user(), result.locked());
            authService.setRestrictionsEnabled(result.user(), result.restrictionsEnabled());
            authService.setMinPasswordLength(result.user(), result.minPasswordLength());
            authService.setPasswordExpiryMonths(result.user(), result.expiryMonths());
            JOptionPane.showMessageDialog(this, "Параметры пользователя \"" + result.user().getUsername() + "\" сохранены.",
                    "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Ошибка базы данных: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exitProgram() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Завершить работу программы? Изменения будут сохранены в зашифрованном виде.",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        sessionManager.closeAndPersist();
        dispose();
        System.exit(0);
    }
}