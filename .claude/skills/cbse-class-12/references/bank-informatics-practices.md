# Informatics Practices bank
Original questions written on patterns that recur in board papers. Not reproductions of board questions.

@ 1a 1 MCQ
Q: For S = pd.Series([10, 20, 30, 40], index=['a','b','c','d']), S['a':'c'] returns (A) 1 value (B) 2 values (C) 3 values (D) 4 values
A: (C). Label slices include the end.
@ 1a 2 VSA
Q: Write code to create a Series of the squares of 1 to 5 with the numbers as index.
A: import pandas as pd; s = pd.Series({n: n**2 for n in range(1, 6)}); print(s). Import and Series 1, values and index 1.
@ 1b 3 SA
Q: DataFrame df has columns name, city, sales. Write statements to (i) add a column bonus as 5% of sales, (ii) show rows with sales above 5000, (iii) delete the column city.
A: 1 each: (i) df['bonus'] = df['sales'] * 0.05 (ii) print(df[df['sales'] > 5000]) (iii) df = df.drop('city', axis=1)
@ 1b 2 VSA
Q: Write code to read data.csv into a DataFrame and save its first 10 rows to top.csv without the index.
A: df = pd.read_csv('data.csv') (1); df.head(10).to_csv('top.csv', index=False) (1).
@ 1c 5 LA
Q: Write a program to draw a bar graph of books issued: Mon 40, Tue 55, Wed 30, Thu 60, with title and axis labels, and save it.
A: Import 1, data 1, bar 1, labels and title 1, save and show 1.
```
import matplotlib.pyplot as plt
days = ["Mon", "Tue", "Wed", "Thu"]
books = [40, 55, 30, 60]
plt.bar(days, books)
plt.title("Books issued")
plt.xlabel("Day")
plt.ylabel("Books")
plt.savefig("books.png")
plt.show()
```
@ 2 1 MCQ
Q: SELECT ROUND(153.669, 1); gives (A) 153.6 (B) 153.7 (C) 154 (D) 153.67
A: (B).
@ 2 2 VSA
Q: Write the output of SELECT SUBSTR('INFORMATICS', 3, 4); and SELECT INSTR('INFORMATICS', 'MAT');
A: FORM (1). 6 (1).
@ 2 4 CASE
Q: Table SALES(id, item, city, amount). Write queries for (i) total amount for each city, (ii) cities with more than 3 sales, (iii) the highest amount, (iv) items in upper case.
A: 1 each: (i) SELECT city, SUM(amount) FROM sales GROUP BY city; (ii) SELECT city, COUNT(*) FROM sales GROUP BY city HAVING COUNT(*) > 3; (iii) SELECT MAX(amount) FROM sales; (iv) SELECT UPPER(item) FROM sales;
@ 3 2 VSA
Q: Distinguish between a static and a dynamic web page.
A: Static: same content for every visitor until edited (1). Dynamic: generated at request time, may differ by user (1).
@ 3 1 MCQ
Q: The device that connects two networks using different protocols is a (A) hub (B) switch (C) gateway (D) repeater
A: (C).
@ 4 3 SA
Q: What is phishing? Give two ways to guard against it.
A: Fake messages or sites that trick users into giving personal data (1). Any two, 1 each: check the address and sender; do not open unknown links; use two-step login; report it.
@ 4 2 VSA
Q: What is e-waste, and why should it not go into ordinary rubbish?
A: Discarded electronic devices (1). They hold lead, mercury and cadmium that harm soil, water and health (1).
