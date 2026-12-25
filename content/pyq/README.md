# Past-year questions (PYQ)

One file per subject, named after the subject id: `physics.json`, `hindi-core.json` and so on.
`tools/build_content.py` checks each file and bundles it into the app.

These must be **real** CBSE board questions, entered from papers you have opened. The practice
bank in the skill is original questions written on board patterns; never copy those here, and
never guess a year.

CBSE papers are copyright. Refer to each question by paper, set and question number, give its
topic, and write `question` as a short summary in your own words (not the full printed text).
Write `solution` in your own words with step marks, checked against CBSE's marking scheme.

```json
{
  "papers": [
    {"id": "2024-55-1-1", "year": 2024, "label": "2024 Board, Set 55/1/1",
     "url": "https://www.cbse.gov.in/cbsenew/question-paper.html"}
  ],
  "questions": [
    {"paper": "2024-55-1-1", "qno": "17", "chapter": "4", "marks": 3, "type": "SA",
     "topic": "Force between two parallel current-carrying wires",
     "question": "Short summary of what is asked, in your own words.",
     "solution": "Step-marked solution in your own words.",
     "repeat": "parallel-wires-force"}
  ]
}
```

| Field | Meaning |
|---|---|
| `papers[].id` | Any unique id, used by questions |
| `papers[].label` | What the student sees, e.g. "2023 Compartment, Set 55/C/1" |
| `chapter` | Chapter id from `python .claude/skills/cbse-class-12/scripts/cbse.py syllabus <subject>` |
| `repeat` | Same key on questions from **different papers** that ask the same thing. The app highlights them in the chapter as "Asked N times" and lists every paper and question number. |

To find likely repeats you have not tagged yet:

```
python tools/build_content.py --suggest-repeats physics
```

Drop questions whose topic is listed as NOT EXAMINED for the current session.
