# Computer Science bank
Original questions written on patterns that recur in board papers. Not reproductions of board questions.

@ 1a 1 MCQ
Q: What is printed by print(len("a,b,,c".split(",")))? (A) 3 (B) 4 (C) 5 (D) 6
A: (B). An empty string counts as an item.
@ 1a 2 VSA
Q: Predict the output:
```
def f(x, y=2):
    x = x + y
    return x
a = 5
print(f(a), a, f(a, 3))
```
A: 7 5 8 (2). The parameter x is local, so a is unchanged.
@ 1a 3 SA
Q: Write a function countEven(L) that returns the number of even integers in the list L.
A: Header 1, loop and test 1, return 1.
```
def countEven(L):
    c = 0
    for x in L:
        if x % 2 == 0:
            c += 1
    return c
```
@ 1b 2 VSA
Q: What do the try, except and finally blocks do? Which one always runs?
A: try holds code that may raise an error, except handles it (1). finally always runs (1).
@ 1c 3 SA
Q: Write a function that reads NOTES.TXT and displays the lines that start with 'T'.
A: Opening 1, loop and test 1½, output ½.
```
def showT():
    with open("NOTES.TXT") as f:
        for line in f:
            if line.startswith("T"):
                print(line, end="")
```
@ 1c 5 LA
Q: STUDENT.DAT is a binary file of records [roll, name, marks], each stored with pickle.dump(). Write functions add() to append a record and high() to display records with marks above 75.
A: add 2, high 2, exception handling 1.
```
import pickle
def add():
    r = [int(input("Roll: ")), input("Name: "), float(input("Marks: "))]
    with open("STUDENT.DAT", "ab") as f:
        pickle.dump(r, f)
def high():
    with open("STUDENT.DAT", "rb") as f:
        try:
            while True:
                r = pickle.load(f)
                if r[2] > 75:
                    print(r)
        except EOFError:
            pass
```
@ 1d 3 SA
Q: Write push(S, N) to push only multiples of 5 from the list N onto the stack S, and pop(S) that removes and returns the top item or reports underflow.
A: push 1½, pop 1½.
```
def push(S, N):
    for x in N:
        if x % 5 == 0:
            S.append(x)
def pop(S):
    if not S:
        return "Underflow"
    return S.pop()
```
@ 2 1 MCQ
Q: The protocol used to send email from a client to a server is (A) POP3 (B) SMTP (C) FTP (D) HTTP
A: (B).
@ 2 5 LA
Q: A school has blocks Admin (20 computers), Labs (100), Library (15) and Hostel (30), all within 200 m. Suggest (i) the block for the server, (ii) a layout, (iii) the device to join computers in a block, (iv) the network type, (v) a medium for fast links between blocks.
A: 1 each: (i) Labs, most computers. (ii) Star, from Labs. (iii) Switch. (iv) LAN. (v) Optical fibre.
@ 3a 2 VSA
Q: Distinguish between a primary key and an alternate key.
A: Primary key: the candidate key chosen to identify rows (1). Alternate key: any candidate key not chosen (1).
@ 3a 4 SA
Q: Table EMP(eno, name, dept, salary). Write SQL to (i) show names in descending order of salary, (ii) show each department with its average salary if above 40000, (iii) raise salaries in 'Sales' by 10%, (iv) list names with 'a' as the second letter.
A: (i) SELECT name FROM emp ORDER BY salary DESC; (ii) SELECT dept, AVG(salary) FROM emp GROUP BY dept HAVING AVG(salary) > 40000; (iii) UPDATE emp SET salary = salary * 1.10 WHERE dept = 'Sales'; (iv) SELECT name FROM emp WHERE name LIKE '_a%';
@ 3b 4 SA
Q: Write a Python program to insert a row (roll, name) taken from the user into table STU of MySQL database SCHOOL.
A: Connect 1, cursor and query 1, execute with values 1, commit and close 1.
```
import mysql.connector as m
con = m.connect(host="localhost", user="root", password="tiger", database="SCHOOL")
cur = con.cursor()
r = int(input("Roll: "))
n = input("Name: ")
cur.execute("INSERT INTO STU VALUES (%s, %s)", (r, n))
con.commit()
con.close()
```
