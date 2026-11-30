package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.activity.CardioActivity;
import com.kelompok.healthapp.model.activity.StrengthActivity;
import com.kelompok.healthapp.model.log.SleepLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrackingPersistenceTest {

    @Test
    void aktivitasTetapBertipeSamaSetelahDimuatUlang(@TempDir Path dir) {
        String path = dir.resolve("activities.json").toString();
        Repository<Activity> repo = new JsonRepository<>(path, Activity.class, Activity::getId);
        repo.save(new CardioActivity("Lari", 30));
        repo.save(new StrengthActivity("Angkat beban", 30));

        List<Activity> loaded =
                new JsonRepository<>(path, Activity.class, Activity::getId).findAll();

        assertEquals(2, loaded.size());
        assertInstanceOf(CardioActivity.class, loaded.get(0));
        assertInstanceOf(StrengthActivity.class, loaded.get(1));
        assertEquals(245.0, loaded.get(0).calculateCaloriesBurned(70), 0.01);
    }

    @Test
    void tidurTersimpanDanTermuatUlang(@TempDir Path dir) {
        String path = dir.resolve("sleep.json").toString();
        Repository<SleepLog> repo = new JsonRepository<>(path, SleepLog.class, SleepLog::getId);
        repo.save(new SleepLog(LocalDateTime.of(2026, 11, 29, 23, 0),
                               LocalDateTime.of(2026, 11, 30, 6, 0)));

        List<SleepLog> loaded =
                new JsonRepository<>(path, SleepLog.class, SleepLog::getId).findAll();

        assertEquals(1, loaded.size());
        assertEquals(7.0, loaded.get(0).getDurationHours(), 0.01);
    }
}