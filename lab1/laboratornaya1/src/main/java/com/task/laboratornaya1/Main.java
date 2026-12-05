package com.task.laboratornaya1;

import com.task.laboratornaya1.crypto.DesFileCipher;
import com.task.laboratornaya1.dao.UserDao;
import com.task.laboratornaya1.model.User;
import com.task.laboratornaya1.service.AuthService;
import com.task.laboratornaya1.service.PasswordPolicy;
import com.task.laboratornaya1.service.SessionManager;
import com.task.laboratornaya1.ui.ChangePasswordDialog;
import com.task.laboratornaya1.ui.LoginDialog;
import com.task.laboratornaya1.ui.MainFrame;
import com.task.laboratornaya1.ui.PassphraseDialog;
import com.task.laboratornaya1.util.Constants;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

/* Главный класс программы, содержащий метод main
и всю последовательность запуска: от ввода парольной фразы до открытия главного окна.
Не содержит собственной бизнес-логики - только координирует вызовы
AuthService и SessionManager и показывает соответствующие диалоговые окна.*/
public final class Main {

    /*main(String[]) — устанавливает системный Look&Feel,
    масштабирует шрифт всех компонентов Swing, задаёт
    русские подписи стандартных кнопок JOptionPane,
    запускает run()*/
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        localizeOptionPaneButtons();
        increaseGlobalFontSize();

        SwingUtilities.invokeLater(Main::run);
    }

    private static void localizeOptionPaneButtons() {
        UIManager.put("OptionPane.okButtonText", "ОК");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
    }

    private static void increaseGlobalFontSize() {
        for (Object key : UIManager.getDefaults().keySet()) {
            Object value = UIManager.get(key);
            if (value instanceof java.awt.Font font) {
                UIManager.put(key, new javax.swing.plaf.FontUIResource(
                        font.deriveFont(font.getSize2D() * (float) 1.5)));
            }
        }
    }

    /*run() — определяет рабочую директорию, создаёт SessionManager,
    последовательно вызывает открытие сессии (расшифрование БД),
    вход в систему, при необходимости обязательную смену пароля,
    и в конце открывает MainFrame;*/
    private static void run() {
        Path workingDir = Paths.get(System.getProperty("user.dir"));
        Path encryptedFile = workingDir.resolve(Constants.ENCRYPTED_DB_FILE);
        boolean firstRun = !Files.exists(encryptedFile);

        SessionManager sessionManager = new SessionManager(workingDir);

        if (!openSessionWithRetries(sessionManager, firstRun)) {
            System.exit(0);
            return;
        }

        AuthService authService;
        try {
            authService = new AuthService(new UserDao(sessionManager.getDatabaseManager().getConnection()));
        } catch (Exception e) {
            showFatalError("Не удалось инициализировать базу данных: " + e.getMessage());
            sessionManager.discard();
            System.exit(1);
            return;
        }

        User loggedInUser = performLogin(authService, sessionManager);
        if (loggedInUser == null) {
            return;
        }

        if (loggedInUser.isMustChangePassword() || loggedInUser.isPasswordExpired()) {
            String reason = loggedInUser.isMustChangePassword()
                    ? "Это первый вход в систему. Необходимо задать новый пароль."
                    : "Срок действия пароля истёк. Необходимо задать новый пароль.";
            boolean changed = performMandatoryPasswordChange(authService, loggedInUser, reason);
            if (!changed) {
                sessionManager.discard();
                System.exit(0);
                return;
            }
        }

        new MainFrame(authService, sessionManager, loggedInUser).setVisible(true);
    }

    /*openSessionWithRetries(...) — до трёх раз запрашивает у пользователя
    парольную фразу и пытается расшифровать базу данных; при неверной фразе
    (перехватывается WrongPassphraseException) выводит сообщение об ошибке
    и даёт повторную попытку, при исчерпании попыток завершает программу;*/
    private static boolean openSessionWithRetries(SessionManager sessionManager, boolean firstRun) {
        String error = null;
        for (int attempt = 1; attempt <= Constants.MAX_LOGIN_ATTEMPTS; attempt++) {
            String passphrase = PassphraseDialog.show(null, firstRun);
            if (passphrase == null) {
                return false;
            }
            try {
                sessionManager.open(passphrase);
                return true;
            } catch (DesFileCipher.WrongPassphraseException e) {
                error = "Неверная парольная фраза. Попытка " + attempt + " из " + Constants.MAX_LOGIN_ATTEMPTS + ".";
                JOptionPane.showMessageDialog(null, error, "Ошибка", JOptionPane.ERROR_MESSAGE);
            } catch (DesFileCipher.CipherOperationException | IOException | SQLException e) {
                showFatalError("Не удалось открыть базу данных: " + e.getMessage());
                return false;
            }
        }
        JOptionPane.showMessageDialog(null,
                "Превышено число попыток ввода парольной фразы. Работа программы завершена.",
                "Выход", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    /*performLogin(...) — цикл окна входа: обрабатывает случаи
    "пользователь не найден" и "учётная запись заблокирована"
    (без ограничения числа попыток) и случай "неверный пароль"
    (со счётчиком и завершением программы после трёх подряд неверных паролей);*/
    private static User performLogin(AuthService authService, SessionManager sessionManager) {
        String error = null;
        int wrongPasswordAttempts = 0;

        while (true) {
            LoginDialog.Credentials creds = LoginDialog.show(null, error);
            if (creds == null) {
                sessionManager.discard();
                System.exit(0);
                return null;
            }

            try {
                AuthService.LoginResult result = authService.login(creds.username(), creds.password());
                if (result.isSuccess()) {
                    return result.user;
                }
                switch (result.error) {
                    case USER_NOT_FOUND -> error = "Пользователь \"" + creds.username() + "\" не зарегистрирован. Повторите ввод.";
                    case ACCOUNT_LOCKED -> error = "Учётная запись заблокирована администратором.";
                    case WRONG_PASSWORD -> {
                        wrongPasswordAttempts++;
                        if (wrongPasswordAttempts >= Constants.MAX_LOGIN_ATTEMPTS) {
                            JOptionPane.showMessageDialog(null,
                                    "Превышено число попыток ввода пароля (" + Constants.MAX_LOGIN_ATTEMPTS + "). Работа программы завершена.",
                                    "Выход", JOptionPane.ERROR_MESSAGE);
                            sessionManager.discard();
                            System.exit(0);
                            return null;
                        }
                        error = "Неверный пароль. Попытка " + wrongPasswordAttempts + " из " + Constants.MAX_LOGIN_ATTEMPTS + ".";
                    }
                }
            } catch (SQLException e) {
                showFatalError("Ошибка базы данных при входе: " + e.getMessage());
                sessionManager.discard();
                System.exit(1);
                return null;
            }
        }
    }

    /*performMandatoryPasswordChange(...) — цикл обязательной смены
    пароля при первом входе пользователя или истечении срока действия
    текущего пароля; отказ от смены завершает работу программы.*/
    private static boolean performMandatoryPasswordChange(AuthService authService, User user, String reason) {
        String info = reason;
        while (true) {
            ChangePasswordDialog.Input input = ChangePasswordDialog.show(null, true, info);
            if (input == null) {
                return false;
            }
            try {
                PasswordPolicy.ValidationResult result = authService.tryChangePassword(
                        user, input.oldPassword(), input.newPassword(), input.confirmPassword());
                if (result.isValid()) {
                    return true;
                }
                info = result.getMessage();
            } catch (SQLException e) {
                showFatalError("Ошибка базы данных: " + e.getMessage());
                return false;
            }
        }
    }

    private static void showFatalError(String message) {
        JOptionPane.showMessageDialog(null, message, "Критическая ошибка", JOptionPane.ERROR_MESSAGE);
    }
}