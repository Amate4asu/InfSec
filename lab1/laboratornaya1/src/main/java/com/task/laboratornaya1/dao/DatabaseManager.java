package com.task.laboratornaya1.dao;

import com.task.laboratornaya1.crypto.PasswordHasher;
import com.task.laboratornaya1.util.Constants;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/*Отвечает за открытие JDBC-соединения с временным (расшифрованным)
файлом SQLite и за инициализацию схемы базы данных при первом обращении к ней.*/
public final class DatabaseManager {

    private Connection connection;

    /*open(Path dbFile) — загружает драйвер org.sqlite.JDBC,
    открывает соединение через DriverManager, вызывает создание схемы*/
    public void open(Path dbFile) throws SQLException {
        // явная загрузка драйвера не обязательна в современных JDBC, но не мешает
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Драйвер SQLite JDBC не найден в classpath", e);
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
        createSchemaIfNeeded();
    }

    public Connection getConnection() {
        return connection;
    }

    /*close() — закрывает JDBC-соединение*/
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // при закрытии временного файла ошибка не критична
            }
        }
    }

    /*createSchemaIfNeeded() — выполняет CREATE TABLE IF NOT EXISTS users(...)
    и, если таблица только что создана (запись ADMIN отсутствует),
    добавляет учётную запись администратора с пустым паролем и
    признаком обязательной смены пароля*/
    private void createSchemaIfNeeded() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "  username TEXT PRIMARY KEY," +
                            "  password_hash TEXT NOT NULL," +
                            "  locked INTEGER NOT NULL DEFAULT 0," +
                            "  restrictions_enabled INTEGER NOT NULL DEFAULT 0," +
                            "  min_password_length INTEGER NOT NULL DEFAULT 0," +
                            "  password_expiry_months INTEGER NOT NULL DEFAULT 0," +
                            "  password_set_date TEXT," +
                            "  must_change_password INTEGER NOT NULL DEFAULT 1" +
                            ")"
            );
        }

        // Если таблица только что создана - в ней ещё нет ADMIN. Добавляем его
        // с пустым паролем, как того требует задание.
        try (Statement st = connection.createStatement();
             var rs = st.executeQuery("SELECT COUNT(*) AS cnt FROM users WHERE username = '" +
                     Constants.ADMIN_USERNAME + "'")) {
            rs.next();
            if (rs.getInt("cnt") == 0) {
                String emptyHash = PasswordHasher.hash("");
                try (var ps = connection.prepareStatement(
                        "INSERT INTO users(username, password_hash, locked, restrictions_enabled, " +
                                "min_password_length, password_expiry_months, password_set_date, must_change_password) " +
                                "VALUES (?, ?, 0, 0, 0, 0, NULL, 1)")) {
                    ps.setString(1, Constants.ADMIN_USERNAME);
                    ps.setString(2, emptyHash);
                    ps.executeUpdate();
                }
            }
        }
    }
}