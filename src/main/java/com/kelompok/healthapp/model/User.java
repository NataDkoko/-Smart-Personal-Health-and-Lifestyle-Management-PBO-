package com.kelompok.healthapp.model;

import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.util.ValidationUtil;

import java.util.UUID;

public class User {
    private final String id;
    private String name;
    private HealthProfile profile;   // association
    private Goal goal;               // belum tentu diset

    /** Constructor untuk user baru (id dibuat otomatis). */
    public User(String name, HealthProfile profile) {
        this(UUID.randomUUID().toString(), name, profile);
    }

    /** Constructor untuk memuat user dari penyimpanan. */
    public User(String id, String name, HealthProfile profile) {
        this.id = ValidationUtil.requireNotBlank(id, "ID");
        setName(name);
        setProfile(profile);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = ValidationUtil.requireNotBlank(name, "Nama");
    }

    public HealthProfile getProfile() {
        return profile;
    }

    public void setProfile(HealthProfile profile) {
        this.profile = ValidationUtil.requireNotNull(profile, "Profil kesehatan");
    }

    public Goal getGoal() {
        return goal;
    }

    public void setGoal(Goal goal) {
        this.goal = goal;
    }

    public boolean hasGoal() {
        return goal != null;
    }
}