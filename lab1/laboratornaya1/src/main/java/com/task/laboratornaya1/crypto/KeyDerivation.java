package com.task.laboratornaya1.crypto;

import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/*Выводит ключ шифрования DES и вектор инициализации (IV)
из парольной фразы, введённой пользователем, без использования
какой-либо случайной составляющей.*/
public final class KeyDerivation {

    private static final String ALGORITHM = "DES";
    private static final int DES_KEY_LENGTH = 8;
    private static final int DES_BLOCK_LENGTH = 8;

    private KeyDerivation() {
    }

    /*deriveKey(String passphrase) - берёт первые
    8 байт SHA-256-хэша парольной фразы и оборачивает
    их в SecretKeySpec с алгоритмом "DES";*/
    public static SecretKeySpec deriveKey(String passphrase) {
        byte[] digest = sha256(passphrase == null ? "" : passphrase);
        byte[] keyBytes = Arrays.copyOfRange(digest, 0, DES_KEY_LENGTH);
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /*deriveIv(String passphrase) - берёт следующие 8 байт
    того же хэша (байты 8-15) и формирует из них
    IvParameterSpec для режима CBC*/
    public static IvParameterSpec deriveIv(String passphrase) {
        byte[] digest = sha256(passphrase == null ? "" : passphrase);
        byte[] ivBytes = Arrays.copyOfRange(digest, DES_KEY_LENGTH, DES_KEY_LENGTH + DES_BLOCK_LENGTH);
        return new IvParameterSpec(ivBytes);
    }

    private static byte[] sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен в данной JVM", e);
        }
    }
}