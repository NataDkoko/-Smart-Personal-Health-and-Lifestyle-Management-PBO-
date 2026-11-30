package com.kelompok.healthapp.model.activity;

import com.kelompok.healthapp.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActivityTest {

    @Test // T06
    void kaloriCardioDanStrengthBerbeda() {
        Activity cardio = new CardioActivity("Lari", 30);
        Activity strength = new StrengthActivity("Angkat beban", 30);
        assertEquals(245.0, cardio.calculateCaloriesBurned(70), 0.01);
        assertEquals(175.0, strength.calculateCaloriesBurned(70), 0.01);
        assertNotEquals(cardio.calculateCaloriesBurned(70),
                        strength.calculateCaloriesBurned(70));
    }

    @Test // T07
    void durasiNegatifMelemparException() {
        assertThrows(InvalidInputException.class,
                () -> new CardioActivity("Lari", -10));
    }
}