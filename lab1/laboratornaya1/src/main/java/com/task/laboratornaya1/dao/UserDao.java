package com.task.laboratornaya1.dao;

import com.task.laboratornaya1.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*Реализует CRUD-операции над таблицей users через
параметризованные SQL-запросы (PreparedStatement),
что исключает SQL-инъекции при работе с введёнными
пользователем именами и значениями*/
public class UserDao {

    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = connection;
    }

    /*findByUsername(String) — поиск одной учётной записи по имени, возвращает Optional<User>*/
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /*findAll() — возвращает список всех пользователей,
    отсортированный по имени (используется для просмотра списка администратором)*/
    public List<User> findAll() throws SQLException {
        List<User> result = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /*exists(String) — проверка существования пользователя с данным именем (через findByUsername)*/
    public boolean exists(String username) throws SQLException {
        return findByUsername(username).isPresent();
    }

    /*insert(User) — добавление новой строки в таблицу (используется при добавлении пользователя)*/
    public void insert(User user) throws SQLException {
        String sql = "INSERT INTO users(username, password_hash, locked, restrictions_enabled, " +
                "min_password_length, password_expiry_months, password_set_date, must_change_password) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, user);
            ps.executeUpdate();
        }
    }

    /*update(User) — обновление всех изменяемых полей
    существующей записи (пароль, блокировка, ограничения,
    минимальная длина, срок действия, дата смены пароля)*/
    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, locked = ?, restrictions_enabled = ?, " +
                "min_password_length = ?, password_expiry_months = ?, password_set_date = ?, " +
                "must_change_password = ? WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getPasswordHash());
            ps.setInt(2, user.isLocked() ? 1 : 0);
            ps.setInt(3, user.isRestrictionsEnabled() ? 1 : 0);
            ps.setInt(4, user.getMinPasswordLength());
            ps.setInt(5, user.getPasswordExpiryMonths());
            ps.setString(6, user.getPasswordSetDate() == null ? null : user.getPasswordSetDate().toString());
            ps.setInt(7, user.isMustChangePassword() ? 1 : 0);
            ps.setString(8, user.getUsername());
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.getUsername());
        ps.setString(2, user.getPasswordHash());
        ps.setInt(3, user.isLocked() ? 1 : 0);
        ps.setInt(4, user.isRestrictionsEnabled() ? 1 : 0);
        ps.setInt(5, user.getMinPasswordLength());
        ps.setInt(6, user.getPasswordExpiryMonths());
        ps.setString(7, user.getPasswordSetDate() == null ? null : user.getPasswordSetDate().toString());
        ps.setInt(8, user.isMustChangePassword() ? 1 : 0);
    }

    /*mapRow(ResultSet) — приватный метод, преобразующий строку результата SQL-запроса в объект User.*/
    private User mapRow(ResultSet rs) throws SQLException {
        String dateStr = rs.getString("password_set_date");
        LocalDate date = dateStr == null ? null : LocalDate.parse(dateStr);
        return new User(
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getInt("locked") == 1,
                rs.getInt("restrictions_enabled") == 1,
                rs.getInt("min_password_length"),
                rs.getInt("password_expiry_months"),
                date,
                rs.getInt("must_change_password") == 1
        );
    }
}