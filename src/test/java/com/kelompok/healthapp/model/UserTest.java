package com.kelompok.healthapp.model;

import com.kelompok.healthapp.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private HealthProfile profile() {
        return new HealthProfile(20, Gender.MALE, 170, 70, ActivityLevel.MODERATE);
    }

    @Test
    void namaKosongDitolak() {
        assertThrows(InvalidInputException.class, () -> new User("  ", profile()));
    }

    @Test
    void profilNullDitolak() {
        assertThrows(InvalidInputException.class, () -> new User("Rey", null));
    }

    @Test
    void idDibuatOtomatisDanUnik() {
        User a = new User("A", profile());
        User b = new User("B", profile());
        assertNotNull(a.getId());
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void namaDipangkas() {
        assertEquals("Rey", new User("  Rey ", profile()).getName());
    }
}