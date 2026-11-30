package com.kelompok.healthapp.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SleepTest {

    @Test
    void tidur5JamKategoriKurang() {
        assertEquals("Kurang", new SleepService().assess(5));
    }
}