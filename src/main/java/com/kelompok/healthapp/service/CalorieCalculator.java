public interface CalorieCalculator {
    double calculateBmr(double weightKg, double heightCm, int age, Gender gender);
    double calculateTdee(double bmr, ActivityLevel level);
    double calculateBmi(double weightKg, double heightCm);
    BmiCategory getBmiCategory(double bmi);
}