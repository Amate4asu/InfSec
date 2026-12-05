package com.task.laboratornaya1.service;

import com.task.laboratornaya1.crypto.PasswordHasher;
import com.task.laboratornaya1.dao.UserDao;
import com.task.laboratornaya1.model.User;
import com.task.laboratornaya1.util.Constants;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*Центральный сервис, через который UI-слой выполняет
все операции с учётными записями. Инкапсулирует правила
входа, смены пароля и администрирования, не работая с
SQL напрямую (делегирует UserDao)*/
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public enum LoginError { USER_NOT_FOUND, WRONG_PASSWORD, ACCOUNT_LOCKED }

    public static class LoginResult {
        public final User user;
        public final LoginError error;

        private LoginResult(User user, LoginError error) {
            this.user = user;
            this.error = error;
        }

        public static LoginResult success(User user) {
            return new LoginResult(user, null);
        }

        public static LoginResult failure(LoginError error) {
            return new LoginResult(null, error);
        }

        public boolean isSuccess() {
            return error == null;
        }
    }

    /*login(String username, String password) — ищет пользователя,
    проверяет блокировку и хэш пароля, возвращает LoginResult
    с результатом (успех / пользователь не найден / неверный пароль / заблокирован)*/
    public LoginResult login(String username, String password) throws SQLException {
        Optional<User> found = userDao.findByUsername(username);
        if (found.isEmpty()) {
            return LoginResult.failure(LoginError.USER_NOT_FOUND);
        }
        User user = found.get();
        if (user.isLocked()) {
            return LoginResult.failure(LoginError.ACCOUNT_LOCKED);
        }
        if (!PasswordHasher.matches(password, user.getPasswordHash())) {
            return LoginResult.failure(LoginError.WRONG_PASSWORD);
        }
        return LoginResult.success(user);
    }

    /*isAdmin(User) — сравнивает имя пользователя с константой ADMIN_USERNAME*/
    public boolean isAdmin(User user) {
        return Constants.ADMIN_USERNAME.equals(user.getUsername());
    }

    /*tryChangePassword(User, oldPassword, newPassword, confirmPassword) —
    полная проверка смены пароля: совпадение старого пароля,
    совпадение нового пароля с подтверждением, соответствие
    политике ограничений (PasswordPolicy), и только при успехе -
    сохранение нового хэша через setPassword*/
    public PasswordPolicy.ValidationResult tryChangePassword(User user, String oldPassword,
                                                             String newPassword, String confirmPassword)
            throws SQLException {
        if (!PasswordHasher.matches(oldPassword, user.getPasswordHash())) {
            return PasswordPolicy.ValidationResult.fail("Старый пароль введён неверно.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return PasswordPolicy.ValidationResult.fail("Новый пароль и подтверждение не совпадают.");
        }
        PasswordPolicy.ValidationResult validation = PasswordPolicy.validate(newPassword, user);
        if (!validation.isValid()) {
            return validation;
        }
        setPassword(user, newPassword);
        return PasswordPolicy.ValidationResult.ok();
    }

    /*setPassword(User, newPassword) — вычисляет новый хэш,
    обновляет дату установки пароля, сбрасывает признак
    обязательной смены, сохраняет через UserDao.update*/
    public void setPassword(User user, String newPassword) throws SQLException {
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        user.setPasswordSetDate(LocalDate.now());
        user.setMustChangePassword(false);
        userDao.update(user);
    }

    /*listUsers() - обёртка над соответствующими методами UserDao*/
    public List<User> listUsers() throws SQLException {
        return userDao.findAll();
    }

    /*userExists(String) - обёртки над соответствующими методами UserDao*/
    public boolean userExists(String username) throws SQLException {
        return userDao.exists(username);
    }

    /*addUser(String username) — создаёт нового пользователя
    с пустым паролем и признаком обязательной смены пароля при первом входе*/
    public void addUser(String username) throws SQLException {
        User newUser = new User(username, PasswordHasher.hash(""), false, false,
                0, 0, null, true);
        userDao.insert(newUser);
    }

    public void setLocked(User user, boolean locked) throws SQLException {
        user.setLocked(locked);
        userDao.update(user);
    }

    public void setRestrictionsEnabled(User user, boolean enabled) throws SQLException {
        user.setRestrictionsEnabled(enabled);
        userDao.update(user);
    }

    public void setMinPasswordLength(User user, int minLength) throws SQLException {
        user.setMinPasswordLength(minLength);
        userDao.update(user);
    }

    public void setPasswordExpiryMonths(User user, int months) throws SQLException {
        user.setPasswordExpiryMonths(months);
        userDao.update(user);
    }
}