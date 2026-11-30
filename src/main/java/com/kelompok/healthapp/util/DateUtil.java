package com.kelompok.healthapp.util;

import com.kelompok.healthapp.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtil {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtil() { }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static boolean isSameDay(LocalDate a, LocalDate b) {
        return a != null && a.equals(b);
    }

    public static String format(LocalDate date) {
        return date.format(FORMAT);
    }

    public static LocalDate parse(String text) {
        try {
            return LocalDate.parse(text.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Format tanggal harus dd-MM-yyyy, contoh: 30-11-2026");
        }
    }
}