public abstract class Goal {
    private double targetWeightKg;

    protected Goal(double targetWeightKg) { setTargetWeightKg(targetWeightKg); }

    public double getTargetWeightKg() { return targetWeightKg; }
    public void setTargetWeightKg(double v) {
        if (v <= 0) throw new InvalidInputException("Target berat harus > 0");
        this.targetWeightKg = v;
    }

    public abstract double getTargetCalories(double tdee);  // polymorphism
    public abstract String getDescription();
}

public class LoseWeightGoal extends Goal {
    public LoseWeightGoal(double target) { super(target); }
    @Override public double getTargetCalories(double tdee) { return tdee - 500; }
    @Override public String getDescription() { return "Menurunkan berat badan"; }
}

class CalculatorTest {
    CalorieCalculator calc = new MifflinStJeorCalculator();

    @Test void bmiNormal() {            // T01
        assertEquals(24.2, calc.calculateBmi(70, 170), 0.1);
    }
    @Test void bmrPria() {              // T02
        assertEquals(1667.5, calc.calculateBmr(70, 170, 20, Gender.MALE), 0.01);
    }
    @Test void targetTurunBerat() {     // T11
        assertEquals(1500, new LoseWeightGoal(65).getTargetCalories(2000), 0.01);
    }
}