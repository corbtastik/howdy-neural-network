// ================================================
// Tiny Neural Net: Password Strength Checker
// Compile: javac PasswordStrengthNN.java
// Usage:   java PasswordStrengthNN YourP@ssw0rd
// ================================================

import java.util.Random;

public class PasswordStrengthNN {

    static double sigmoid(double x) { return 1.0 / (1.0 + Math.exp(-x)); }

    static double[] extractFeatures(String password) {
        boolean hasUpper = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c))                        hasUpper = true;
            else if (Character.isDigit(c))                       hasDigit = true;
            else if (!Character.isLowerCase(c))                  hasSpecial = true;
        }
        return new double[] {
            Math.min(password.length() / 20.0, 1.0),
            hasUpper ? 1.0 : 0.0,
            hasDigit ? 1.0 : 0.0,
            hasSpecial ? 1.0 : 0.0,
        };
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java PasswordStrengthNN <password>");
            System.exit(1);
        }

        String[] trainingPw = {
            "pass", "123456", "hello", "qwerty", "abc", "password1",
            "Dragon8!xQ", "Tr0ub4dor&3", "C0mpl3x!ty", "Monkey#99z", "Xk9$mWq2vR", "S3cur3P@ss!",
        };
        double[] trainingLabel = { 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1 };

        Random rand = new Random();
        double[] weights = new double[4];
        for (int i = 0; i < 4; i++)
            weights[i] = rand.nextDouble() - 0.5;
        double bias = 0.0;

        // Train
        for (int epoch = 0; epoch < 2000; epoch++) {
            for (int t = 0; t < trainingPw.length; t++) {
                double[] features = extractFeatures(trainingPw[t]);

                double sum = bias;
                for (int i = 0; i < 4; i++)
                    sum += features[i] * weights[i];

                double guess = sigmoid(sum);
                double error = trainingLabel[t] - guess;
                double grad = guess * (1.0 - guess);

                for (int i = 0; i < 4; i++)
                    weights[i] += 3.0 * error * grad * features[i];
                bias += 3.0 * error * grad;
            }
        }

        // Predict
        double[] features = extractFeatures(args[0]);

        double sum = bias;
        for (int i = 0; i < 4; i++)
            sum += features[i] * weights[i];

        double score = sigmoid(sum);
        String label = score > 0.5 ? "Strong" : "Weak";

        System.out.printf("%nPassword: %s%n", args[0]);
        System.out.printf("   Score:    %.2f%n", score);
        System.out.printf("   Verdict:  %s%n%n", label);
    }
}
