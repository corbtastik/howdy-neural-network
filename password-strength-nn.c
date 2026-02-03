/* ================================================
 * Tiny Neural Net: Password Strength Checker
 * Compile: cc -o password-strength-nn password-strength-nn.c -lm
 * Usage:   ./password-strength-nn YourP@ssw0rd
 * ================================================ */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <math.h>
#include <ctype.h>
#include <time.h>

#define NUM_FEATURES 4
#define NUM_TRAINING 12
#define EPOCHS 2000
#define LEARNING_RATE 3.0

double sigmoid(double x) { return 1.0 / (1.0 + exp(-x)); }

void extract_features(const char *password, double features[NUM_FEATURES]) {
    int has_upper = 0, has_digit = 0, has_special = 0;
    for (int i = 0; password[i]; i++) {
        if (isupper(password[i]))                  has_upper = 1;
        else if (isdigit(password[i]))             has_digit = 1;
        else if (!islower(password[i]))            has_special = 1;
    }
    double len = strlen(password) / 20.0;
    features[0] = len < 1.0 ? len : 1.0;
    features[1] = has_upper;
    features[2] = has_digit;
    features[3] = has_special;
}

int main(int argc, char *argv[]) {
    if (argc < 2) {
        printf("Usage: %s <password>\n", argv[0]);
        return 1;
    }

    const char *training_pw[NUM_TRAINING] = {
        "pass", "123456", "hello", "qwerty", "abc", "password1",
        "Dragon8!xQ", "Tr0ub4dor&3", "C0mpl3x!ty", "Monkey#99z", "Xk9$mWq2vR", "S3cur3P@ss!",
    };
    double training_label[NUM_TRAINING] = {
        0, 0, 0, 0, 0, 0,
        1, 1, 1, 1, 1, 1,
    };

    srand((unsigned)time(NULL));
    double weights[NUM_FEATURES];
    for (int i = 0; i < NUM_FEATURES; i++)
        weights[i] = (double)rand() / RAND_MAX - 0.5;
    double bias = 0.0;

    /* Train */
    for (int epoch = 0; epoch < EPOCHS; epoch++) {
        for (int t = 0; t < NUM_TRAINING; t++) {
            double features[NUM_FEATURES];
            extract_features(training_pw[t], features);

            double sum = bias;
            for (int i = 0; i < NUM_FEATURES; i++)
                sum += features[i] * weights[i];

            double guess = sigmoid(sum);
            double error = training_label[t] - guess;
            double grad = guess * (1.0 - guess);

            for (int i = 0; i < NUM_FEATURES; i++)
                weights[i] += LEARNING_RATE * error * grad * features[i];
            bias += LEARNING_RATE * error * grad;
        }
    }

    /* Predict */
    double features[NUM_FEATURES];
    extract_features(argv[1], features);

    double sum = bias;
    for (int i = 0; i < NUM_FEATURES; i++)
        sum += features[i] * weights[i];

    double score = sigmoid(sum);
    const char *label = score > 0.5 ? "Strong" : "Weak";

    printf("\nPassword: %s\n", argv[1]);
    printf("   Score:    %.2f\n", score);
    printf("   Verdict:  %s\n\n", label);

    return 0;
}
