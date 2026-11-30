public class MifflinStJeorCalculator implements CalorieCalculator {

    @Override
    public double calculateBmr(double w, double h, int age, Gender g) {
        if (w <= 0 || h <= 0 || age <= 0)
            throw new InvalidInputException("Berat, tinggi, dan umur harus > 0");
        double base = 10 * w + 6.25 * h - 5 * age;
        return g == Gender.MALE ? base + 5 : base - 161;
    }

    @Override
    public double calculateTdee(double bmr, ActivityLevel level) {
        return bmr * level.getMultiplier();
    }

    @Override
    public double calculateBmi(double w, double heightCm) {
        if (w <= 0 || heightCm <= 0)
            throw new InvalidInputException("Berat dan tinggi harus > 0");
        double m = heightCm / 100.0;
        return w / (m * m);
    }

    @Override
    public BmiCategory getBmiCategory(double bmi) {
        if (bmi < 18.5) return BmiCategory.UNDERWEIGHT;
        if (bmi < 25)   return BmiCategory.NORMAL;
        if (bmi < 30)   return BmiCategory.OVERWEIGHT;
        return BmiCategory.OBESE;
    }
}