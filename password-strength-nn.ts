// ================================================
// Tiny Neural Net: Password Strength Checker
// Usage: npx ts-node password-strength-nn.ts YourP@ssw0rd
// ================================================

function sigmoid(x: number): number { return 1 / (1 + Math.exp(-x)); }

function extractFeatures(password: string): number[] {
  return [
    Math.min(password.length / 20, 1),
    /[A-Z]/.test(password) ? 1 : 0,
    /[0-9]/.test(password) ? 1 : 0,
    /[^A-Za-z0-9]/.test(password) ? 1 : 0,
  ];
}

const training: [string, number][] = [
  ["pass",            0],
  ["123456",          0],
  ["hello",           0],
  ["qwerty",          0],
  ["abc",             0],
  ["password1",       0],
  ["Dragon8!xQ",      1],
  ["Tr0ub4dor&3",     1],
  ["C0mpl3x!ty",      1],
  ["Monkey#99z",      1],
  ["Xk9$mWq2vR",      1],
  ["S3cur3P@ss!",     1],
];

let weights: number[] = [0, 0, 0, 0].map(() => Math.random() - 0.5);
let bias: number = 0;

for (let epoch = 0; epoch < 2000; epoch++) {
  for (const [pw, expected] of training) {
    const features = extractFeatures(pw);
    const sum = features.reduce((s, f, i) => s + f * weights[i], bias);
    const guess = sigmoid(sum);
    const error = expected - guess;
    const grad = guess * (1 - guess);
    weights = weights.map((w, i) => w + 3 * error * grad * features[i]);
    bias += 3 * error * grad;
  }
}

// --- Check command line argument ---
const password: string | undefined = process.argv[2];

if (!password) {
  console.log("Usage: npx ts-node password-strength-nn.ts <password>");
  process.exit(1);
}

const features = extractFeatures(password);
const score = sigmoid(features.reduce((s, f, i) => s + f * weights[i], bias));
const label = score > 0.5 ? "Strong 💪" : "Weak ⚠️";

console.log(`\n🔐 Password: ${password}`);
console.log(`   Score:    ${score.toFixed(2)}`);
console.log(`   Verdict:  ${label}\n`);
