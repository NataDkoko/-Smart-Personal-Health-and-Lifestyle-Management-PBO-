package com.kelompok.healthapp.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.kelompok.healthapp.model.activity.Activity;
import com.kelompok.healthapp.model.activity.CardioActivity;
import com.kelompok.healthapp.model.activity.FlexibilityActivity;
import com.kelompok.healthapp.model.activity.StrengthActivity;
import com.kelompok.healthapp.model.goal.GainWeightGoal;
import com.kelompok.healthapp.model.goal.Goal;
import com.kelompok.healthapp.model.goal.LoseWeightGoal;
import com.kelompok.healthapp.model.goal.MaintainWeightGoal;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class GsonFactory {

    private GsonFactory() {
    }

    public static Gson create() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .registerTypeAdapter(Goal.class, new PolymorphicAdapter<Goal>()
                        .register(LoseWeightGoal.class)
                        .register(GainWeightGoal.class)
                        .register(MaintainWeightGoal.class))
                .registerTypeAdapter(Activity.class, new PolymorphicAdapter<Activity>()
                        .register(CardioActivity.class)
                        .register(StrengthActivity.class)
                        .register(FlexibilityActivity.class))
                .create();
    }
}