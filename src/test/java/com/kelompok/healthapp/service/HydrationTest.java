package com.kelompok.healthapp.service;

import com.kelompok.healthapp.model.log.WaterLog;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class HydrationTest {

    @Test // T09
    void progresAir1500DariTarget2310() {
        HydrationService service = new HydrationService();
        LocalDate today = LocalDate.now();
        service.addWater(new WaterLog(1500, today));
        assertEquals(2310.0, service.getTarget(70), 0.01);
        assertEquals(64.9, service.getProgressPercent(today, 70), 0.1);
    }
}