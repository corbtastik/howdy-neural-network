# Howdy Neural Network

A tiny neural network that checks password strength -- implemented in multiple languages, each in ~60 lines with zero dependencies.

```
🔐 Password: YourP@ssw0rd
   Score:    0.97
   Verdict:  Strong 💪
```

## Implementations

The same neural network, same logic, same results -- just different languages. Pick whichever you're comfortable with.

| Language | File | Compile | Run |
|---|---|---|---|
| JavaScript | `password-strength-nn.js` | -- | `node password-strength-nn.js YourP@ssw0rd` |
| TypeScript | `password-strength-nn.ts` | -- | `npx ts-node password-strength-nn.ts YourP@ssw0rd` |
| Kotlin | `password-strength-nn.main.kts` | -- | `kotlinc -script password-strength-nn.main.kts -- YourP@ssw0rd` |
| Java | `PasswordStrengthNN.java` | `javac PasswordStrengthNN.java` | `java PasswordStrengthNN YourP@ssw0rd` |
| Go | `password-strength-nn.go` | `go build -o password-strength-nn-go password-strength-nn.go` | `go run password-strength-nn.go YourP@ssw0rd` |
| C | `password-strength-nn.c` | `cc -o password-strength-nn password-strength-nn.c -lm` | `./password-strength-nn YourP@ssw0rd` |

## What is a neural network?

Think of a neural network like a student learning from examples. You show it a bunch of passwords that are **weak** (like `pass` or `123456`) and a bunch that are **strong** (like `Tr0ub4dor&3`). Over time it figures out the pattern and can judge passwords it has never seen before.

This project uses the simplest possible neural network -- a single "neuron" -- to demonstrate the idea.

## How it works

The program does three things: **look**, **learn**, and **judge**.

### 1. Look -- Extract features

Before the network can evaluate a password, it breaks it down into 4 simple questions:

| Feature | Question | Example |
|---|---|---|
| Length | How long is it? (scaled 0 to 1) | `hello` = 0.25, `Tr0ub4dor&3` = 0.55 |
| Uppercase | Does it have a capital letter? (yes=1, no=0) | `hello` = 0, `Hello` = 1 |
| Digits | Does it have a number? (yes=1, no=0) | `hello` = 0, `h3llo` = 1 |
| Special | Does it have a special character? (yes=1, no=0) | `hello` = 0, `hello!` = 1 |

So `hello` becomes `[0.25, 0, 0, 0]` and `Tr0ub4dor&3` becomes `[0.55, 1, 1, 0]`.

### 2. Learn -- Train on examples

The network starts with random guesses and gets better through repetition, like practicing flashcards.

For each training password it:

1. **Guesses** -- multiplies each feature by a "weight" (importance), adds them up, and squishes the result to a number between 0 and 1
2. **Checks** -- compares its guess to the right answer
3. **Adjusts** -- if it was wrong, it nudges the weights so it will be closer next time

It repeats this 2,000 times across all 12 training passwords. By the end, the weights have settled on values that correctly separate weak from strong.

### 3. Judge -- Score your password

Once trained, the network scores any password you give it:

- **Score > 0.5** = Strong
- **Score <= 0.5** = Weak

## The code, explained

```javascript
// The "squish" function -- takes any number and maps it to a value between 0 and 1.
// This is what gives the network its ability to output a probability.
function sigmoid(x) { return 1 / (1 + Math.exp(-x)); }

// Turn a password into 4 numbers the network can understand.
function extractFeatures(password) {
  return [
    Math.min(password.length / 20, 1),           // length (0 to 1)
    /[A-Z]/.test(password) ? 1 : 0,              // has uppercase?
    /[0-9]/.test(password) ? 1 : 0,              // has digit?
    /[^A-Za-z0-9]/.test(password) ? 1 : 0,       // has special char?
  ];
}

// Training data -- passwords labeled as weak (0) or strong (1).
const training = [
  ["pass",            0],  ["123456",       0],
  ["hello",           0],  ["qwerty",       0],
  ["abc",             0],  ["password1",    0],
  ["Dragon8!xQ",      1],  ["Tr0ub4dor&3",  1],
  ["C0mpl3x!ty",      1],  ["Monkey#99z",   1],
  ["Xk9$mWq2vR",      1],  ["S3cur3P@ss!",  1],
];

// Start with random weights (one per feature) and a bias of 0.
let weights = [0, 0, 0, 0].map(() => Math.random() - 0.5);
let bias = 0;

// Train for 2000 rounds.
for (let epoch = 0; epoch < 2000; epoch++) {
  for (const [pw, expected] of training) {
    const features = extractFeatures(pw);
    // Forward pass -- compute weighted sum, then squish it.
    const sum = features.reduce((s, f, i) => s + f * weights[i], bias);
    const guess = sigmoid(sum);
    // How wrong were we?
    const error = expected - guess;
    // How sensitive is the output at this point? (sigmoid derivative)
    const grad = guess * (1 - guess);
    // Nudge each weight in the direction that reduces the error.
    weights = weights.map((w, i) => w + 3 * error * grad * features[i]);
    bias += 3 * error * grad;
  }
}
```

## A note on real-world use

This is an educational project meant to teach neural network fundamentals. A production password strength checker would use more features, more training data, and a deeper network. But the core ideas -- features, weights, learning from errors -- are exactly the same, just at a larger scale.

## Requirements

You only need the runtime for whichever implementation you want to try:

- **JavaScript / TypeScript** -- Node.js (and `ts-node` for TypeScript)
- **Kotlin** -- Kotlin compiler (`kotlinc`)
- **Java** -- JDK (`javac` / `java`)
- **Go** -- Go toolchain (`go`)
- **C** -- Any C compiler (`cc`, `gcc`, `clang`)
