package com.mvd.wheel.utils;

import net.minecraft.nbt.CompoundTag;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DocValidator {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static String validatePassport(CompoundTag t) {
        String series = t.getString("Series").trim();
        if (!series.matches("\\d{6}")) return "Серия должна быть 6 цифр";
        if (t.getString("Surname").trim().isEmpty()) return "Укажите фамилию";
        if (t.getString("Name").trim().isEmpty()) return "Укажите имя";
        if (!isValidDate(t.getString("BirthDate"))) return "Дата рождения: ДД.ММ.ГГГГ";
        if (t.getString("BirthPlace").trim().isEmpty()) return "Укажите место рождения";
        if (t.getString("IssuedBy").trim().isEmpty()) return "Укажите кем выдан";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        return null;
    }

    public static String validateLicense(CompoundTag t) {
        if (t.getString("Series").trim().isEmpty()) return "Укажите серию/номер";
        if (t.getString("FullName").trim().isEmpty()) return "Укажите ФИО";
        if (!isValidDate(t.getString("BirthDate"))) return "Дата рождения: ДД.ММ.ГГГГ";
        if (t.getString("Categories").trim().isEmpty()) return "Укажите категории";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        if (!isValidDate(t.getString("ExpiryDate"))) return "Дата окончания: ДД.ММ.ГГГГ";
        if (t.getString("IssuedBy").trim().isEmpty()) return "Укажите кем выдано";
        return null;
    }

    public static String validateWeapon(CompoundTag t) {
        if (t.getString("Series").trim().isEmpty()) return "Укажите серию/номер";
        if (t.getString("FullName").trim().isEmpty()) return "Укажите ФИО";
        if (!isValidDate(t.getString("BirthDate"))) return "Дата рождения: ДД.ММ.ГГГГ";
        if (t.getString("WeaponType").trim().isEmpty()) return "Укажите тип оружия";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        if (!isValidDate(t.getString("ExpiryDate"))) return "Дата окончания: ДД.ММ.ГГГГ";
        if (t.getString("IssuedBy").trim().isEmpty()) return "Укажите кем выдано";
        return null;
    }

    public static String validateGovId(CompoundTag t) {
        if (t.getString("FullName").trim().isEmpty()) return "Укажите ФИО";
        if (t.getString("Service").trim().isEmpty()) return "Укажите службу";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        if (!isValidDate(t.getString("ExpiryDate"))) return "Дата окончания: ДД.ММ.ГГГГ";
        if (t.getString("Rank").trim().isEmpty()) return "Укажите звание";
        return null;
    }

    public static String validateFine(CompoundTag t) {
        if (t.getString("Article").trim().isEmpty()) return "Укажите статью / за что";
        String amount = t.getString("Amount").trim();
        if (!amount.matches("\\d+")) return "Сумма должна быть числом";
        if (t.getString("Date").trim().isEmpty()) return "Укажите дату";
        return null;
    }

    public static boolean isValidDate(String s) {
        if (s == null || !s.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) return false;
        try {
            LocalDate.parse(s.trim(), DATE_FMT);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isExpired(String s) {
        if (!isValidDate(s)) return false;
        try {
            LocalDate date = LocalDate.parse(s.trim(), DATE_FMT);
            return date.isBefore(LocalDate.now());
        } catch (Exception e) {
            return false;
        }
    }
}