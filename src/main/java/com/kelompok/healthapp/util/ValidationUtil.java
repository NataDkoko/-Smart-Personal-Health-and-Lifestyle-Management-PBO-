package com.kelompok.healthapp.util;

import com.kelompok.healthapp.exception.InvalidInputException;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new InvalidInputException(fieldName + " harus lebih dari 0");
        }
        return value;
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new InvalidInputException(fieldName + " harus lebih dari 0");
        }
        return value;
    }

    public static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " tidak boleh kosong");
        }
        return value.trim();
    }

    public static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new InvalidInputException(fieldName + " wajib diisi");
        }
        return value;
    }
}