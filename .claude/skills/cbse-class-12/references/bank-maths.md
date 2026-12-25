# Mathematics bank
Original questions written on patterns that recur in board papers. Not reproductions of board questions.

@ 1 1 MCQ
Q: On A = {1, 2, 3}, the relation R = {(1,1), (2,2), (3,3), (1,2)} is (A) symmetric only (B) reflexive and transitive but not symmetric (C) an equivalence relation (D) transitive but not reflexive
A: (B). (2,1) is missing, so not symmetric; no pair breaks transitivity.
@ 1 5 LA
Q: Show that R on Z given by aRb if 3 divides a − b is an equivalence relation. Write the class [2].
A: Reflexive: a − a = 0 (1). Symmetric: a − b = 3k gives b − a = −3k (1). Transitive: a − b = 3k, b − c = 3m give a − c = 3(k + m) (1½). Hence equivalence (½). [2] = {…, −4, −1, 2, 5, 8, …} (1).
@ 1 3 SA
Q: Show that f: R → R, f(x) = 4x + 3 is one-one and onto.
A: f(a) = f(b) gives 4a = 4b, a = b, so one-one (1). For y in R take x = (y − 3)/4 in R (1); f(x) = y, so onto (1).
@ 2 1 MCQ
Q: The principal value of cos⁻¹(−1/2) is (A) π/3 (B) 2π/3 (C) −π/3 (D) 5π/6
A: (B). Range of cos⁻¹ is [0, π].
@ 2 2 VSA
Q: Evaluate sin⁻¹(sin 3π/5).
A: 3π/5 is outside [−π/2, π/2]; sin 3π/5 = sin(π − 3π/5) = sin 2π/5 (1). Value 2π/5 (1).
@ 3 1 MCQ
Q: If A is a skew-symmetric matrix, then A² is (A) skew-symmetric (B) symmetric (C) identity (D) zero
A: (B). (A²)ᵀ = (Aᵀ)² = (−A)² = A².
@ 3 3 SA
Q: Express A = [[3, 5], [1, −1]] as the sum of a symmetric and a skew-symmetric matrix.
A: P = ½(A + Aᵀ) = [[3, 3], [3, −1]] (1). Q = ½(A − Aᵀ) = [[0, 2], [−2, 0]] (1). P is symmetric, Q skew-symmetric and P + Q = A (1).
@ 4 1 MCQ
Q: If A is a 3 × 3 matrix with |A| = 4, then |adj A| is (A) 4 (B) 12 (C) 16 (D) 64
A: (C). |A|^{n−1} = 4².
@ 4 5 LA
Q: Solve using the matrix method: x + y + z = 6, y + 3z = 11, x − 2y + z = 0.
A: AX = B with A = [[1,1,1],[0,1,3],[1,−2,1]], B = [6, 11, 0]ᵀ (½). |A| = 1(1 + 6) − 1(0 − 3) + 1(0 − 1) = 9 ≠ 0 (1). adj A = [[7,−3,2],[3,0,−3],[−1,3,1]] (2). X = (1/9)[42 − 33, 18, −6 + 33]ᵀ = [1, 2, 3]ᵀ (1). x = 1, y = 2, z = 3 (½).
@ 5 1 MCQ
Q: f(x) = (sin 3x)/x for x ≠ 0 and f(0) = k is continuous at 0 if k is (A) 0 (B) 1 (C) 1/3 (D) 3
A: (D).
@ 5 3 SA
Q: If x = a(θ − sin θ), y = a(1 − cos θ), find dy/dx at θ = π/2.
A: dx/dθ = a(1 − cos θ), dy/dθ = a sin θ (1½). dy/dx = sin θ/(1 − cos θ) = cot(θ/2) (1). At π/2 it is 1 (½).
@ 5 3 SA
Q: Differentiate x^{sin x} (x > 0) with respect to x.
A: log y = sin x log x (1). (1/y) dy/dx = cos x log x + (sin x)/x (1). dy/dx = x^{sin x}[cos x log x + (sin x)/x] (1).
@ 5 3 SA
Q: If y = (sin⁻¹x)², prove that (1 − x²)y₂ − x y₁ = 2.
A: y₁ = 2 sin⁻¹x/√(1 − x²) (1). √(1 − x²) y₁ = 2 sin⁻¹x; differentiate: √(1 − x²) y₂ − x y₁/√(1 − x²) = 2/√(1 − x²) (1½). Multiply by √(1 − x²) to get the result (½).
@ 6 1 MCQ
Q: The function f(x) = x² − 4x + 6 is increasing on (A) (−∞, 2) (B) (2, ∞) (C) (−2, 2) (D) R
A: (B). f′ = 2x − 4 > 0.
@ 6 3 SA
Q: Find the intervals in which f(x) = 2x³ − 3x² − 36x + 7 is strictly increasing or decreasing.
A: f′ = 6(x − 3)(x + 2) (1). Increasing on (−∞, −2) and (3, ∞) (1). Decreasing on (−2, 3) (1).
@ 6 5 LA
Q: Show that of all rectangles inscribed in a circle of radius r, the square has the largest area.
A: Sides 2r cos θ and 2r sin θ (1). Area = 2r² sin 2θ (1). A′ = 4r² cos 2θ = 0 gives θ = π/4 (1). A″ = −8r² sin 2θ < 0 (1). Both sides are √2 r, a square (1).
@ 6 2 VSA
Q: The radius of a circle increases at 0.7 cm/s. Find the rate of increase of its circumference.
A: C = 2πr, dC/dt = 2π dr/dt (1) = 1.4π cm/s (1).
@ 7 1 MCQ
Q: ∫ from −1 to 1 of x³ cos x dx equals (A) 0 (B) 1 (C) 2 (D) π
A: (A). The integrand is odd.
@ 7 3 SA
Q: Find ∫ x eˣ/(x + 1)² dx.
A: x/(x + 1)² = 1/(x + 1) − 1/(x + 1)² (1). Form eˣ[f(x) + f′(x)] with f = 1/(x + 1) (1). Answer eˣ/(x + 1) + C (1).
@ 7 3 SA
Q: Find ∫ (3x − 1)/[(x − 1)(x − 2)] dx.
A: Partial fractions: −2/(x − 1) + 5/(x − 2) (2). Answer −2 log|x − 1| + 5 log|x − 2| + C (1).
@ 7 3 SA
Q: Evaluate ∫ from 0 to π/2 of √(sin x)/[√(sin x) + √(cos x)] dx.
A: Replace x by π/2 − x to get I = ∫ √cos x/(√cos x + √sin x) dx (1). Add: 2I = ∫₀^{π/2} 1 dx = π/2 (1). I = π/4 (1).
@ 8 5 LA
Q: Using integration, find the area enclosed by the ellipse x²/16 + y²/9 = 1.
A: Figure and symmetry: A = 4∫₀⁴ (3/4)√(16 − x²) dx (2). = 3[(x/2)√(16 − x²) + 8 sin⁻¹(x/4)]₀⁴ (2). = 3 × 8 × π/2 = 12π square units (1).
@ 8 2 VSA
Q: Find the area bounded by y² = 4x, x = 1 and the x-axis in the first quadrant.
A: ∫₀¹ 2√x dx (1) = 4/3 square units (1).
@ 9 1 MCQ
Q: The sum of the order and degree of (d²y/dx²)³ + (dy/dx)⁴ = x is (A) 5 (B) 6 (C) 4 (D) 7
A: (A). Order 2, degree 3.
@ 9 3 SA
Q: Solve dy/dx + y/x = x², x > 0.
A: Integrating factor e^{∫dx/x} = x (1). xy = ∫x³ dx (1) = x⁴/4 + C (1).
@ 9 3 SA
Q: Solve (x² + y²) dx − 2xy dy = 0.
A: dy/dx = (x² + y²)/(2xy); put y = vx (1). x dv/dx = (1 − v²)/(2v), so −log|1 − v²| = log|x| + c (1). x² − y² = Cx (1).
@ 10 1 MCQ
Q: If |a| = 3, |b| = 4 and a · b = 6, the angle between a and b is (A) π/6 (B) π/4 (C) π/3 (D) π/2
A: (C). cos θ = 1/2.
@ 10 3 SA
Q: If a, b, c are unit vectors with a + b + c = 0, find a·b + b·c + c·a.
A: |a + b + c|² = 0 (1). 3 + 2(a·b + b·c + c·a) = 0 (1). Value −3/2 (1).
@ 10 2 VSA
Q: Find the area of the parallelogram with adjacent sides i + 2j + 3k and 3i − 2j + k.
A: Cross product = 8i + 8j − 8k (1). Area = 8√3 square units (1).
@ 11 5 LA
Q: Find the shortest distance between r = (i + 2j + k) + λ(i − j + k) and r = (2i − j − k) + μ(2i + j + 2k).
A: a₂ − a₁ = i − 3j − 2k (1). b₁ × b₂ = −3i + 0j + 3k (1½); magnitude 3√2 (½). Dot product = −3 − 6 = −9 (1). Distance 9/(3√2) = 3√2/2 units (1).
@ 11 1 MCQ
Q: The direction cosines of a line equally inclined to the positive axes are (A) 1, 1, 1 (B) 1/√3, 1/√3, 1/√3 (C) 1/3, 1/3, 1/3 (D) 1/√2, 1/√2, 0
A: (B).
@ 12 3 SA
Q: Maximise Z = 3x + 4y subject to x + y ≤ 4, x ≥ 0, y ≥ 0.
A: Graph and feasible region (1). Corners (0,0), (4,0), (0,4) give 0, 12, 16 (1). Maximum 16 at (0, 4) (1).
@ 12 3 SA
Q: Minimise Z = 5x + 3y subject to 2x + y ≥ 10, x + 3y ≥ 15, x, y ≥ 0.
A: Corners (0, 10), (3, 4), (15, 0) (1½). Z = 30, 27, 75 (½). Region is unbounded; 5x + 3y < 27 has no common point with it (½). Minimum 27 at (3, 4) (½).
@ 13 1 MCQ
Q: If P(A) = 0.4, P(B) = 0.5 and A, B are independent, then P(A ∪ B) is (A) 0.9 (B) 0.7 (C) 0.2 (D) 0.8
A: (B). 0.9 − 0.2.
@ 13 4 CASE
Q: Machines X, Y, Z make 50%, 30% and 20% of a factory's bolts; 2%, 3% and 5% of their output is defective. A bolt is picked at random. (i) State P(defective | Z). (1) (ii) Write P(X). (1) (iii) The bolt is defective; find the probability that Z made it. (2)
A: (i) 0.05. (ii) 0.5. (iii) P(defective) = 0.010 + 0.009 + 0.010 = 0.029 (1). P(Z | defective) = 0.010/0.029 = 10/29 (1).
