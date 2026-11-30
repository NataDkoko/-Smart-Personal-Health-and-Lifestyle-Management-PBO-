package com.kelompok.healthapp.model.goal;

import com.kelompok.healthapp.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GoalTest {

    @Test
    void loseWeightMengurangi500Kalori() {                  // T11
        Goal goal = new LoseWeightGoal(65);
        assertEquals(1500, goal.getTargetCalories(2000), 0.01);
    }

    @Test
    void gainWeightMenambah500Kalori() {
        assertEquals(2500, new GainWeightGoal(75).getTargetCalories(2000), 0.01);
    }

    @Test
    void maintainWeightSamaDenganTdee() {
        assertEquals(2000, new MaintainWeightGoal(70).getTargetCalories(2000), 0.01);
    }

    @Test
    void targetBeratNegatifDitolak() {
        assertThrows(InvalidInputException.class, () -> new LoseWeightGoal(-5));
    }

    @Test
    void polymorphismMenghasilkanNilaiBerbeda() {
        List<Goal> goals = List.of(new LoseWeightGoal(65),
                                   new GainWeightGoal(75),
                                   new MaintainWeightGoal(70));
        double lose = goals.get(0).getTargetCalories(2000);
        double gain = goals.get(1).getTargetCalories(2000);
        double maintain = goals.get(2).getTargetCalories(2000);
        assertTrue(lose < maintain && maintain < gain);
    }
}