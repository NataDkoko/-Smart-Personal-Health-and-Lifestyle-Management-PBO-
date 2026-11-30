package com.kelompok.healthapp.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.kelompok.healthapp.model.goal.GainWeightGoal;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import com.kelompok.healthapp.model.goal.MaintainWeightGoal;

import java.time.LocalDate;

public final class GsonFactory {

    private GsonFactory() {
    }

    public static Gson create() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(Goal.class, new PolymorphicAdapter<Goal>()
                        .register(LoseWeightGoal.class)
                        .register(GainWeightGoal.class)
                        .register(MaintainWeightGoal.class))
                .create();
    }
}