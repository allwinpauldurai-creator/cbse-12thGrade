# Writing questions

## Slot rules

- **Levels** in the blueprint: R recall or understand, A apply to a new situation, H analyse, evaluate or create. Make the wording match: an H question needs data, a comparison, an error to find or a claim to judge.
- **MCQ**: one correct option, three wrong ones that each come from a real mistake. Same length and grammar. No "all of the above". Spread correct answers over A to D.
- **AR** (assertion-reason): use the usual options. A: both true and R explains A. B: both true but R does not explain A. C: A true, R false. D: A false, R true.
- **CASE**: a short, realistic, invented passage or data set. Every part must need it. Parts add up to the slot's marks.
- **OR**: where the plan shows `[+OR]`, give an alternative of equal marks and difficulty, from the same unit.
- Length follows marks. As a guide, one credited point or step per mark, or per half mark in numericals.

## By subject

**Maths and Applied Maths**: choose numbers that give clean answers without a calculator. In calculus, differentiate your answer to check an integral.
**Physics and Chemistry**: give constants and log values. Keep significant figures sensible. Match "no derivation" and "qualitative only" limits in the NOTE lines. Balance every equation and check IUPAC names.
**Biology**: ask for diagrams, crosses and reasoning from data as well as recall.
**Accountancy**: balance every account and balance sheet, use dates in the current year, and follow the treatment rules in the NOTE lines.
**Business Studies and Economics**: use short cases with invented firms. Make sure one line in the case clearly points to one concept. Work numericals through every aggregate.
**English**: write your own unseen passages. For textbook extracts, name the text and ask the student to open the page, or use at most a line or two; the works are copyrighted.
**Hindi**: write in Devanagari with your own अपठित passages.
**History, Geography, Political Science**: use sources and data. Describe pictures and cartoons in words. Take map items from the NOTE lines.
**Computer Science and Informatics Practices**: run every program and output question first.

## File format

```json
{
 "subject": "physics", "title": "Physics", "marks": 9, "minutes": 20,
 "questions": [
  {"no": 1, "section": "A", "type": "MCQ", "marks": 1, "chapter": "1", "level": "R",
   "text": "Question?", "options": ["w", "x", "y", "z"], "answer": "B. Short reason.", "source": "original"},
  {"no": 2, "section": "D", "type": "CASE", "marks": 4, "chapter": "2", "text": "Passage or data",
   "parts": [{"text": "Part one?", "marks": 1, "answer": "…"}, {"text": "Part two?", "marks": 1, "answer": "…"},
             {"text": "Part three?", "marks": 2, "answer": "…"}], "source": "original"},
  {"no": 3, "section": "E", "type": "LA", "marks": 4, "chapter": "1", "text": "Question?", "answer": "Final answer",
   "scheme": [["Formula", 1], ["Substitution", 1.5], ["Result with unit", 1.5]],
   "or": {"text": "Alternative?", "answer": "…", "scheme": [["…", 4]]}, "source": "original"}
 ]
}
```

- For a full paper, copy `no`, `section`, `type`, `marks` and `chapter` from the plan's slots unchanged. The checker compares them with the official pattern.
- `source` is `original`, or the exact paper for a real question, such as `CBSE 2024, set 1, Q12`.
- Light markup in text: `x^{2}`, `H_{2}O`, `**bold**`, and triple backticks for code. Use Unicode for √, π, θ, ×, ½.
- `figure` may hold plain SVG or an HTML table. Draw a figure only when needed, label it, and check that its measurements match the text.
- Map questions use chapter `map`. List the items to locate; the student uses an outline map.
- Language papers have type `TASK`. Put the items in `parts`. Printed items can exceed the marks when the student chooses "any 4 of 5": then use `answer` and `scheme` for the task instead of `parts`.
