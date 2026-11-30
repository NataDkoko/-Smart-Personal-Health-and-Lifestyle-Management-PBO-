package com.kelompok.healthapp.model;

import com.kelompok.healthapp.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealthProfileTest {

    private HealthProfile newProfile() {
        return new HealthProfile(20, Gender.MALE, 170, 70, ActivityLevel.MODERATE);
    }

    @Test
    void getterMengembalikanNilaiAwal() {
        HealthProfile p = newProfile();
        assertEquals(20, p.getAge());
        assertEquals(170, p.getHeightCm());
        assertEquals(70, p.getWeightKg());
        assertEquals(ActivityLevel.MODERATE, p.getActivityLevel());
    }

    @Test
    void setWeight_menolakNolDanNegatif() {
        HealthProfile p = newProfile();
        assertThrows(InvalidInputException.class, () -> p.setWeightKg(0));
        assertThrows(InvalidInputException.class, () -> p.setWeightKg(-1));
    }

    @Test
    void setHeight_menolakNegatif() {
        assertThrows(InvalidInputException.class, () -> newProfile().setHeightCm(-170));
    }

    @Test
    void setGender_menolakNull() {
        assertThrows(InvalidInputException.class, () -> newProfile().setGender(null));
    }

    @Test
    void setAge_menolakNolDanNegatif() {
        assertThrows(InvalidInputException.class, () -> newProfile().setAge(0));
        assertThrows(InvalidInputException.class, () -> newProfile().setAge(-5));
    }
}