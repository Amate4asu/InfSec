package com.task.laboratornaya1.model;

import java.time.LocalDate;

/*Класс, описывающий одну учётную запись: имя пользователя,
хэш пароля, признак блокировки, признак включённых ограничений
на пароль, минимальная длина пароля, срок его действия в месяцах,
дата последней установки пароля и признак обязательной смены
пароля при следующем входе. Содержит геттеры/сеттеры для всех полей.*/
public class User {

    private String username;
    private String passwordHash;
    private boolean locked;
    private boolean restrictionsEnabled;
    /** Минимальная длина пароля. 0 = пароль может быть не установлен. */
    private int minPasswordLength;
    /** Срок действия пароля в месяцах. 0 = бессрочный. */
    private int passwordExpiryMonths;
    /** Дата последней установки/смены пароля - нужна для проверки срока действия. */
    private LocalDate passwordSetDate;
    /** Пароль должен быть принудительно сменён при следующем входе (первый вход / истёк срок). */
    private boolean mustChangePassword;

    public User(String username, String passwordHash, boolean locked, boolean restrictionsEnabled,
                int minPasswordLength, int passwordExpiryMonths, LocalDate passwordSetDate,
                boolean mustChangePassword) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.locked = locked;
        this.restrictionsEnabled = restrictionsEnabled;
        this.minPasswordLength = minPasswordLength;
        this.passwordExpiryMonths = passwordExpiryMonths;
        this.passwordSetDate = passwordSetDate;
        this.mustChangePassword = mustChangePassword;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isRestrictionsEnabled() {
        return restrictionsEnabled;
    }

    public void setRestrictionsEnabled(boolean restrictionsEnabled) {
        this.restrictionsEnabled = restrictionsEnabled;
    }

    public int getMinPasswordLength() {
        return minPasswordLength;
    }

    public void setMinPasswordLength(int minPasswordLength) {
        this.minPasswordLength = minPasswordLength;
    }

    public int getPasswordExpiryMonths() {
        return passwordExpiryMonths;
    }

    public void setPasswordExpiryMonths(int passwordExpiryMonths) {
        this.passwordExpiryMonths = passwordExpiryMonths;
    }

    public LocalDate getPasswordSetDate() {
        return passwordSetDate;
    }

    public void setPasswordSetDate(LocalDate passwordSetDate) {
        this.passwordSetDate = passwordSetDate;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    /*isPasswordExpired() — вычисляет, истёк ли срок действия
    текущего пароля, сравнивая текущую дату с датой установки
    пароля, увеличенной на passwordExpiryMonths; при значении
    0 пароль считается бессрочным и метод всегда возвращает false.*/
    public boolean isPasswordExpired() {
        if (passwordExpiryMonths <= 0 || passwordSetDate == null) {
            return false; // бессрочный пароль
        }
        return LocalDate.now().isAfter(passwordSetDate.plusMonths(passwordExpiryMonths));
    }

    @Override
    public String toString() {
        return username;
    }
}