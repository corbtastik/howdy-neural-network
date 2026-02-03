// ================================================
// Tiny Neural Net: Password Strength Checker
// Usage: go run password-strength-nn.go YourP@ssw0rd
// ================================================

package main

import (
	"fmt"
	"math"
	"math/rand"
	"os"
	"unicode"
)

func sigmoid(x float64) float64 { return 1.0 / (1.0 + math.Exp(-x)) }

func extractFeatures(password string) [4]float64 {
	hasUpper, hasDigit, hasSpecial := 0.0, 0.0, 0.0
	for _, c := range password {
		switch {
		case unicode.IsUpper(c):
			hasUpper = 1.0
		case unicode.IsDigit(c):
			hasDigit = 1.0
		case !unicode.IsLower(c):
			hasSpecial = 1.0
		}
	}
	length := float64(len(password)) / 20.0
	if length > 1.0 {
		length = 1.0
	}
	return [4]float64{length, hasUpper, hasDigit, hasSpecial}
}

func main() {
	if len(os.Args) < 2 {
		fmt.Println("Usage: go run password-strength-nn.go <password>")
		os.Exit(1)
	}

	trainingPw := []string{
		"pass", "123456", "hello", "qwerty", "abc", "password1",
		"Dragon8!xQ", "Tr0ub4dor&3", "C0mpl3x!ty", "Monkey#99z", "Xk9$mWq2vR", "S3cur3P@ss!",
	}
	trainingLabel := []float64{0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1}

	var weights [4]float64
	for i := range weights {
		weights[i] = rand.Float64() - 0.5
	}
	bias := 0.0

	// Train
	for epoch := 0; epoch < 2000; epoch++ {
		for t := 0; t < len(trainingPw); t++ {
			features := extractFeatures(trainingPw[t])

			sum := bias
			for i := 0; i < 4; i++ {
				sum += features[i] * weights[i]
			}

			guess := sigmoid(sum)
			err := trainingLabel[t] - guess
			grad := guess * (1.0 - guess)

			for i := 0; i < 4; i++ {
				weights[i] += 3.0 * err * grad * features[i]
			}
			bias += 3.0 * err * grad
		}
	}

	// Predict
	features := extractFeatures(os.Args[1])

	sum := bias
	for i := 0; i < 4; i++ {
		sum += features[i] * weights[i]
	}

	score := sigmoid(sum)
	label := "Weak"
	if score > 0.5 {
		label = "Strong"
	}

	fmt.Printf("\nPassword: %s\n", os.Args[1])
	fmt.Printf("   Score:    %.2f\n", score)
	fmt.Printf("   Verdict:  %s\n\n", label)
}
