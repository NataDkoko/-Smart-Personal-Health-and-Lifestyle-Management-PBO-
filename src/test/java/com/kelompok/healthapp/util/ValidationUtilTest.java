package com.kelompok.healthapp.util;

import com.kelompok.healthapp.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void requirePositive_menolakNol() {
        assertThrows(InvalidInputException.class,
                () -> ValidationUtil.requirePositive(0, "Berat"));
    }

    @Test
    void requirePositive_menolakNegatif() {
        assertThrows(InvalidInputException.class,
                () -> ValidationUtil.requirePositive(-5, "Berat"));
    }

    @Test
    void requirePositive_menerimaNilaiPositif() {
        assertEquals(70.0, ValidationUtil.requirePositive(70, "Berat"));
    }

    @Test
    void requireNotBlank_menolakSpasi() {
        assertThrows(InvalidInputException.class,
                () -> ValidationUtil.requireNotBlank("   ", "Nama"));
    }

    @Test
    void requireNotBlank_memangkasSpasi() {
        assertEquals("Rey", ValidationUtil.requireNotBlank("  Rey  ", "Nama"));
    }
}