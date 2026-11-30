package com.kelompok.healthapp.service;

import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.BmiCategory;
import com.kelompok.healthapp.model.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private CalorieCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new MifflinStJeorCalculator();
    }

    // ===== BMI =====

    @Test
    void bmiBerat70Tinggi170AdalahNormal() {                    // T01
        double bmi = calc.calculateBmi(70, 170);
        assertEquals(24.2, bmi, 0.1);
        assertEquals(BmiCategory.NORMAL, calc.getBmiCategory(bmi));
    }

    @Test
    void kategoriBmiSesuaiRentang() {
        assertEquals(BmiCategory.UNDERWEIGHT, calc.getBmiCategory(17.0));
        assertEquals(BmiCategory.NORMAL, calc.getBmiCategory(22.0));
        assertEquals(BmiCategory.OVERWEIGHT, calc.getBmiCategory(27.0));
        assertEquals(BmiCategory.OBESE, calc.getBmiCategory(32.0));
    }

    @Test
    void kategoriBmiPadaBatasRentang() {
        assertEquals(BmiCategory.NORMAL, calc.getBmiCategory(18.5));
        assertEquals(BmiCategory.OVERWEIGHT, calc.getBmiCategory(25.0));
        assertEquals(BmiCategory.OBESE, calc.getBmiCategory(30.0));
    }

    // ===== BMR =====

    @Test
    void bmrPria() {                                            // T02
        // 10*70 + 6.25*170 - 5*20 + 5 = 1667.5
        assertEquals(1667.5, calc.calculateBmr(70, 170, 20, Gender.MALE), 0.01);
    }

    @Test
    void bmrWanita() {                                          // T02
        // 10*70 + 6.25*170 - 5*20 - 161 = 1501.5
        assertEquals(1501.5, calc.calculateBmr(70, 170, 20, Gender.FEMALE), 0.01);
    }

    // ===== TDEE =====

    @Test
    void tdeeMengalikanBmrDenganLevelAktivitas() {
        double bmr = 1667.5;
        assertEquals(bmr * 1.2, calc.calculateTdee(bmr, ActivityLevel.SEDENTARY), 0.01);
        assertEquals(bmr * 1.55, calc.calculateTdee(bmr, ActivityLevel.MODERATE), 0.01);
    }

    @Test
    void tdeeLevelLebihTinggiMenghasilkanKaloriLebihBesar() {
        double bmr = 1500;
        assertTrue(calc.calculateTdee(bmr, ActivityLevel.ACTIVE)
                 > calc.calculateTdee(bmr, ActivityLevel.LIGHT));
    }

    // ===== Validasi input =====

    @Test
    void bmiDenganBeratNolDitolak() {
        assertThrows(InvalidInputException.class, () -> calc.calculateBmi(0, 170));
    }

    @Test
    void bmiDenganTinggiNegatifDitolak() {
        assertThrows(InvalidInputException.class, () -> calc.calculateBmi(70, -170));
    }

    @Test
    void bmrDenganUmurNolDitolak() {
        assertThrows(InvalidInputException.class,
                () -> calc.calculateBmr(70, 170, 0, Gender.MALE));
    }

    @Test
    void bmrDenganBeratNegatifDitolak() {
        assertThrows(InvalidInputException.class,
                () -> calc.calculateBmr(-70, 170, 20, Gender.FEMALE));
    }
}