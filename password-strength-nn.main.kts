// ================================================
// Tiny Neural Net: Password Strength Checker
// Usage: kotlinc -script password-strength-nn.main.kts -- YourP@ssw0rd
// ================================================

import kotlin.math.exp
import kotlin.math.min
import kotlin.random.Random

fun sigmoid(x: Double): Double = 1.0 / (1.0 + exp(-x))

fun extractFeatures(password: String): DoubleArray = doubleArrayOf(
    min(password.length / 20.0, 1.0),
    if (Regex("[A-Z]").containsMatchIn(password)) 1.0 else 0.0,
    if (Regex("[0-9]").containsMatchIn(password)) 1.0 else 0.0,
    if (Regex("[^A-Za-z0-9]").containsMatchIn(password)) 1.0 else 0.0,
)

val training = listOf(
    "pass"        to 0.0,
    "123456"      to 0.0,
    "hello"       to 0.0,
    "qwerty"      to 0.0,
    "abc"         to 0.0,
    "password1"   to 0.0,
    "Dragon8!xQ"  to 1.0,
    "Tr0ub4dor&3" to 1.0,
    "C0mpl3x!ty"  to 1.0,
    "Monkey#99z"  to 1.0,
    "Xk9\$mWq2vR" to 1.0,
    "S3cur3P@ss!" to 1.0,
)

var weights = DoubleArray(4) { Random.nextDouble() - 0.5 }
var bias = 0.0

for (epoch in 0 until 2000) {
    for ((pw, expected) in training) {
        val features = extractFeatures(pw)
        val sum = features.foldIndexed(bias) { i, s, f -> s + f * weights[i] }
        val guess = sigmoid(sum)
        val error = expected - guess
        val grad = guess * (1.0 - guess)
        weights = DoubleArray(4) { i -> weights[i] + 3.0 * error * grad * features[i] }
        bias += 3.0 * error * grad
    }
}

// --- Check command line argument ---
val password = args.firstOrNull() ?: run {
    println("Usage: kotlinc -script password-strength-nn.main.kts -- <password>")
    kotlin.system.exitProcess(1)
    "" // unreachable, satisfies type checker
}

val features = extractFeatures(password)
val score = sigmoid(features.foldIndexed(bias) { i, s, f -> s + f * weights[i] })
val label = if (score > 0.5) "Strong 💪" else "Weak ⚠️"

println()
println("🔐 Password: $password")
println("   Score:    ${"%.2f".format(score)}")
println("   Verdict:  $label")
println()
