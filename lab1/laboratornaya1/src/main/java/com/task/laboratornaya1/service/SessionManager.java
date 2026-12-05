package com.task.laboratornaya1.service;

import com.task.laboratornaya1.crypto.DesFileCipher;
import com.task.laboratornaya1.dao.DatabaseManager;
import com.task.laboratornaya1.util.Constants;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

/*Управляет жизненным циклом файла базы данных:
расшифрование во временный файл при старте программы
и обратное шифрование при завершении работы.*/
public final class SessionManager {

    private final Path encryptedFile;
    private Path tempPlainFile;
    private String passphrase;
    private final DatabaseManager databaseManager = new DatabaseManager();
    private boolean firstRun;

    public SessionManager(Path workingDir) {
        this.encryptedFile = workingDir.resolve(Constants.ENCRYPTED_DB_FILE);
    }

    public boolean isFirstRun() {
        return firstRun;
    }

    /*open(String passphrase) — создаёт временный файл,
    расшифровывает (либо создаёт с нуля при первом запуске)
    в него базу данных, открывает JDBC-соединение через
    DatabaseManager, проверяет наличие записи ADMIN как
    подтверждение правильности парольной фразы*/
    public void open(String passphrase) throws DesFileCipher.CipherOperationException, IOException, SQLException {
        this.passphrase = passphrase;
        tempPlainFile = Files.createTempFile("lab1-users-", ".db");
        // на время работы гарантируем отсутствие "мусора" в temp-файле
        Files.deleteIfExists(tempPlainFile);

        firstRun = !Files.exists(encryptedFile);

        if (firstRun) {
            // Файла ещё нет: создаём пустую базу "с нуля".
            // DatabaseManager.open() сам создаст таблицу и запись ADMIN с пустым паролем.
            databaseManager.open(tempPlainFile);
        } else {
            DesFileCipher.decryptFile(encryptedFile, tempPlainFile, passphrase);
            databaseManager.open(tempPlainFile);

            // Согласно заданию: правильность парольной фразы подтверждается
            // наличием в расшифрованном файле учётной записи администратора.
            boolean adminPresent;
            try {
                adminPresent = new com.task.laboratornaya1.dao.UserDao(databaseManager.getConnection())
                        .exists(Constants.ADMIN_USERNAME);
            } catch (SQLException e) {
                adminPresent = false;
            }
            if (!adminPresent) {
                databaseManager.close();
                Files.deleteIfExists(tempPlainFile);
                throw new DesFileCipher.WrongPassphraseException(
                        "Расшифрованный файл не содержит учётной записи администратора", null);
            }
        }
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    /*closeAndPersist() — закрывает соединение, шифрует временный
    файл обратно в users.db.enc, затирает и удаляет временный файл;*/
    public void closeAndPersist() {
        databaseManager.close();
        try {
            if (tempPlainFile != null && Files.exists(tempPlainFile)) {
                DesFileCipher.encryptFile(tempPlainFile, encryptedFile, passphrase);
            }
        } catch (DesFileCipher.CipherOperationException e) {
            throw new IllegalStateException("Не удалось сохранить зашифрованную базу данных", e);
        } finally {
            deleteTempFileSecurely();
        }
    }

    /*discard() — аварийное закрытие без сохранения изменений (например, при отказе от входа)*/
    public void discard() {
        databaseManager.close();
        deleteTempFileSecurely();
    }

    /*deleteTempFileSecurely() — приватный метод, затирающий
    содержимое временного файла нулевыми байтами перед его удалением*/
    private void deleteTempFileSecurely() {
        if (tempPlainFile == null) {
            return;
        }
        try {
            if (Files.exists(tempPlainFile)) {
                // затираем содержимое перед удалением, чтобы расшифрованные
                // данные не остались читаемыми на диске
                long size = Files.size(tempPlainFile);
                Files.write(tempPlainFile, new byte[(int) Math.min(size, Integer.MAX_VALUE)]);
                Files.delete(tempPlainFile);
            }
        } catch (IOException ignored) {
            // временный файл всё равно находится в системном temp-каталоге ОС
        }
    }
}