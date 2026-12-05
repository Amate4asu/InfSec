package com.task.laboratornaya1.crypto;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/*Шифрует и расшифровывает файл базы данных целиком алгоритмом
DES в режиме CBC с дополнением PKCS5Padding. Определяет собственные
проверяемые исключения для различения обычной ошибки ввода-вывода и
ситуации "неверная парольная фраза".*/
public final class DesFileCipher {

    private static final String TRANSFORMATION = "DES/CBC/PKCS5Padding";

    private DesFileCipher() {
    }

    /*encryptFile(Path plainFile, Path encryptedFile, String passphrase) — шифрует содержимое файла*/
    public static void encryptFile(Path plainFile, Path encryptedFile, String passphrase) throws CipherOperationException {
        process(plainFile, encryptedFile, passphrase, Cipher.ENCRYPT_MODE);
    }

    /*decryptFile(Path encryptedFile, Path plainFile, String passphrase) — расшифровывает содержимое файла*/
    public static void decryptFile(Path encryptedFile, Path plainFile, String passphrase) throws CipherOperationException {
        process(encryptedFile, plainFile, passphrase, Cipher.DECRYPT_MODE);
    }

    /*process(...) - общая приватная реализация обеих операций:
    читает входной файл целиком в память, инициализирует
    javax.crypto.Cipher ключом и IV из KeyDerivation и записывает результат;*/
    private static void process(Path input, Path output, String passphrase, int mode) throws CipherOperationException {
        try {
            byte[] inputBytes = Files.readAllBytes(input);

            SecretKeySpec key = KeyDerivation.deriveKey(passphrase);
            IvParameterSpec iv = KeyDerivation.deriveIv(passphrase);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(mode, key, iv);

            byte[] resultBytes = cipher.doFinal(inputBytes);
            Files.write(output, resultBytes);
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            throw new WrongPassphraseException("Не удалось расшифровать файл: неверная парольная фраза", e);
        } catch (IOException | NoSuchAlgorithmException | NoSuchPaddingException
                 | InvalidKeyException | InvalidAlgorithmParameterException e) {
            throw new CipherOperationException("Ошибка операции шифрования/расшифрования", e);
        }
    }

    /*CipherOperationException - общая ошибка операции
    шифрования/расшифрования (ввод-вывод, недоступный алгоритм и т.п.);*/
    public static class CipherOperationException extends Exception {
        public CipherOperationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /*WrongPassphraseException — частный случай CipherOperationException,
    выбрасывается, когда расшифровывание завершается ошибкой заполнения
    (BadPaddingException/IllegalBlockSizeException) - типичный признак
    того, что ключ, а значит и парольная фраза, был подобран неверно.*/
    public static class WrongPassphraseException extends CipherOperationException {
        public WrongPassphraseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}