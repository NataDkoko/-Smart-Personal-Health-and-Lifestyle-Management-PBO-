package com.kelompok.healthapp.repository;

import com.kelompok.healthapp.exception.InvalidInputException;
import com.kelompok.healthapp.model.ActivityLevel;
import com.kelompok.healthapp.model.Gender;
import com.kelompok.healthapp.model.HealthProfile;
import com.kelompok.healthapp.model.User;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonRepositoryTest {

    @TempDir
    Path tempDir;

    private Repository<User> newRepo() {
        return new JsonRepository<>(tempDir.resolve("users.json").toString(), User.class, User::getId);
    }

    private User sampleUser(String name) {
        return new User(name, new HealthProfile(20, Gender.MALE, 170, 70, ActivityLevel.MODERATE));
    }

    @Test
    void loadSaatFileBelumAdaMengembalikanListKosong() {            // T05
        assertTrue(newRepo().findAll().isEmpty());
    }

    @Test
    void simpanLaluMuatUlangDataIdentik() {                         // T04
        User user = sampleUser("Budi");
        user.setGoal(new LoseWeightGoal(65));
        newRepo().save(user);

        List<User> loaded = newRepo().findAll();   // repo baru = baca dari file

        assertEquals(1, loaded.size());
        User result = loaded.get(0);
        assertEquals(user.getId(), result.getId());
        assertEquals("Budi", result.getName());
        assertEquals(70, result.getProfile().getWeightKg(), 0.01);
        assertEquals(Gender.MALE, result.getProfile().getGender());
        assertTrue(result.getGoal() instanceof LoseWeightGoal);
        assertEquals(65, result.getGoal().getTargetWeightKg(), 0.01);
    }

    @Test
    void saveDenganIdSamaMenimpaDataLama() {
        Repository<User> repo = newRepo();
        User user = sampleUser("Budi");
        repo.save(user);
        user.setName("Budi Santoso");
        repo.save(user);

        List<User> all = repo.findAll();
        assertEquals(1, all.size());
        assertEquals("Budi Santoso", all.get(0).getName());
    }

    @Test
    void deleteMenghapusData() {
        Repository<User> repo = newRepo();
        User user = sampleUser("Budi");
        repo.save(user);

        assertTrue(repo.delete(user.getId()));
        assertTrue(repo.findAll().isEmpty());
        assertFalse(repo.delete("tidak-ada"));
    }

    @Test
    void profilDenganTinggiNegatifDitolak() {                       // T03
        assertThrows(InvalidInputException.class,
                () -> new HealthProfile(20, Gender.MALE, -170, 70, ActivityLevel.MODERATE));
    }

    @Test
    void userDenganNamaKosongDitolak() {                            // T03
        HealthProfile profile = new HealthProfile(20, Gender.MALE, 170, 70, ActivityLevel.MODERATE);
        assertThrows(InvalidInputException.class, () -> new User("  ", profile));
    }
}