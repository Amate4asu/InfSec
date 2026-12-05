package com.task.laboratornaya1.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/*Отвечает за одностороннее хэширование паролей пользователей
алгоритмом SHA-256 (вариант SHA по индивидуальному заданию).
Класс без состояния (все методы статические), сам пароль нигде не сохраняет.*/
public final class PasswordHasher {

    private static final String ALGORITHM = "SHA-256";

    private PasswordHasher() {
    }

    /*hash(String password) - вычисляет SHA-256 от пароля в
    кодировке UTF-8 и возвращает результат в виде
    шестнадцатеричной строки длиной 64 символа;*/
    public static String hash(String password) {
        if (password == null) {
            password = "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] raw = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return toHex(raw);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Алгоритм " + ALGORITHM + " недоступен в данной JVM", e);
        }
    }

    /*matches(String rawPassword, String storedHash) — повторно
    хэширует введённый пароль и сравнивает результат с ранее
    сохранённым хэшем, используется при входе и при проверке старого пароля.*/
    public static boolean matches(String rawPassword, String storedHash) {
        if (storedHash == null) {
            return false;
        }
        return hash(rawPassword).equalsIgnoreCase(storedHash);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}