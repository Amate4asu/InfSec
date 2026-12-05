package com.task.laboratornaya1.service;

import com.task.laboratornaya1.model.User;

/*Класс без состояния, реализующий проверку пароля на соответствие индивидуальному варианту задания*/
public final class PasswordPolicy {

    private static final String ARITHMETIC_SIGNS = "+-*/";

    private PasswordPolicy() {
    }

    /*validate(String password, User user) — сначала всегда
    проверяет минимальную длину пароля (user.getMinPasswordLength());
    если для пользователя включены ограничения (restrictionsEnabled),
    дополнительно проверяет наличие хотя бы одной строчной буквы,
    одной прописной буквы и одного знака арифметической операции (+ - * /);
    возвращает объект ValidationResult с флагом успеха и текстом сообщения об ошибке*/
    public static ValidationResult validate(String password, User user) {
        if (password == null) {
            password = "";
        }

        if (password.length() < user.getMinPasswordLength()) {
            return ValidationResult.fail("Пароль слишком короткий. Минимальная длина: "
                    + user.getMinPasswordLength() + " символ(ов).");
        }

        if (user.isRestrictionsEnabled()) {
            boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
            boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
            boolean hasArithmetic = password.chars().anyMatch(c -> ARITHMETIC_SIGNS.indexOf(c) >= 0);

            if (!hasLower || !hasUpper || !hasArithmetic) {
                return ValidationResult.fail(
                        "Пароль не соответствует требованиям: должен содержать строчные буквы,\n" +
                                "прописные буквы и хотя бы один знак арифметической операции (+ - * /).");
            }
        }

        return ValidationResult.ok();
    }

    public static final class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public static ValidationResult ok() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}