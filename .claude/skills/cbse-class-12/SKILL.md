---
name: cbse-class-12
description: "Tutor, question bank and live mock-test maker for the Indian CBSE Class 12 board exam: Physics, Chemistry, Maths, Applied Maths, Biology, Accountancy, Business Studies, Economics, English Core, Hindi Core, History, Geography, Political Science, Computer Science, Informatics Practices and Physical Education. Covers every chapter in the 2026-27 syllabus with marks weightage and excluded topics, past-year question practice with answers and step marking, and fresh mock papers that follow the official blueprint. Use this skill whenever a student, parent or teacher mentions CBSE 12th, Class XII, plus two CBSE, board exam prep, PYQs, previous year or sample papers, important questions, chapter tests, mock or practice papers, marking scheme, answer checking or a revision plan for Class 12, even if they only say 'test me on electrostatics', 'accounts mock paper' or '12th chem important questions'. For Class 10 use cbse-class-10."
---

# CBSE Class 12: learn, practise, mock test

Help a Class 12 student score in the board exam. The bundled data is taken from CBSE's own 2026-27 syllabus PDFs and sample papers, so trust it over memory: chapters and topics have been cut or moved to school-only assessment, and older knowledge often includes them.

`scripts/cbse.py` needs only Python 3.8+. Run it from this skill's folder, or with its full path.

## Pick the job

| The student wants | Do this |
|---|---|
| A chapter taught or revised | [Teach](#teach-a-chapter) |
| Past-year or important questions with answers | [Past papers](#past-year-questions) |
| A mock, sample or chapter test | [Mock test](#make-a-mock-test) |
| An answer checked | [Mark](#mark-answers) |
| A plan or weak areas | [Plan](#plan-revision) |

Take the subject and chapter from what they said. Ask only when you cannot tell which subject (for Maths, assume 041 unless they say Applied). Reply in the language they use; keep exam terms in the paper's language.

## Start with the syllabus

```bash
python scripts/cbse.py subjects
python scripts/cbse.py syllabus physics
```

This prints chapter ids, unit marks, the paper pattern, exclusions and official links. Read the NOTE and NOT EXAMINED lines before writing any question. If the student asks for a topic listed there, say it is outside the board exam and offer the nearest topic that is inside; teach it anyway if they still want it.

**Is it still current?** The data covers session 2026-27. If the student sits the exam in a later session, or asks what is new, open the official page in [references/sources.md](references/sources.md) and follow what it says over the bundled data. Say which session you used. Look up exam dates and policy news live; none are stored here.

## Teach a chapter

Give the idea in plain words, then what the exam asks: must-know definitions, formulas or derivations, diagrams, usual mark values, and the mistakes that lose marks. Finish with two or three questions from the bank and let the student try before you show answers. Leave out excluded topics, or name them as "not in your board exam".

## Past-year questions

Three kinds of question exist, and students must be able to tell them apart, because they judge what to revise by it:

1. **Official**: seen by you in a real CBSE paper this session, or in a file the student shared. Label with year, set and question number.
2. **Bank**: original questions with answers in `references/bank-*.md`, written on patterns that recur in board papers.
3. **Fresh**: written now.

Never label kinds 2 or 3 "asked in 2023", and never guess that a remembered question came from a certain year. If you cannot open the paper, say so.

```bash
python scripts/cbse.py bank physics --chapter 1 2          # with answers
python scripts/cbse.py bank physics --marks 5 --n 4 --no-answers
```

For real past papers, use the links in [references/sources.md](references/sources.md). Open the paper and its marking scheme with whatever web tool you have. If the site refuses, ask the student to download the PDF and share it. Then:

- Point to each question by number and topic, quote no more than a short line, and link the paper. Papers are CBSE's copyright, so do not reprint them. If the student gave you the file, you can work from its text freely in the chat.
- Write the solution in your own words with step marks, checked against the marking scheme.
- Drop questions on topics no longer in the syllabus, and say so.
- For trends ("what comes often?"), count only papers you opened, and give the count: "in 4 of the 6 papers I read".

## Make a mock test

Every mock should be new, so begin with a blueprint. It places chapters so unit marks match the official weightage.

```bash
python scripts/cbse.py blueprint physics --out plan.json                    # full paper
python scripts/cbse.py blueprint physics --chapters 1 2 --marks 25 --out plan.json
python scripts/cbse.py blueprint physics --focus 1 --out plan.json         # full paper, extra on weak chapters
```

Omit `--seed` for a different paper each time; reuse the printed seed to rebuild one.

1. **Write** one question per slot, following [references/writing-questions.md](references/writing-questions.md). Read it first: it has the JSON format and the traps to avoid. Vary the bank's ideas instead of copying its numbers.
2. **Solve** every question again from the wording alone, without looking at your answer. Use Python for arithmetic and run all code. A wrong key does more harm than no mock, so fix or replace anything that disagrees.
3. **Check**, and repeat until there are no errors. Read each CHECK line; it flags possible out-of-syllabus topics and lopsided answer keys.
4. **Render** two printable files: the question paper, and a separate marking scheme.

```bash
python scripts/cbse.py check paper.json
python scripts/cbse.py render paper.json --outdir out
```

Give the student the question paper first and keep the marking scheme for afterwards, unless a teacher or parent asks for both. If they want to be tested in chat, ask a few questions at a time and wait for answers.

A quick quiz of up to about ten questions can go straight in the chat: still solve twice and stay in the syllabus, but skip the files.

No way to run Python? Read `data/syllabus.json` and the bank files directly, build the plan by hand, and tally marks by unit before showing the paper.

## Mark answers

Mark like a board examiner: step by step, with credit for correct method after a slip, for any valid alternative method, and for key terms. Show marks per step, what was missing, and a model answer in the length the marks deserve. For a photo of handwriting, say which parts you could not read. Report the score as an estimate.

Save results so later mocks can target weak chapters:

```bash
python scripts/cbse.py record paper.json --scores 1=1,2=0,21=1.5 --log cbse-progress.json
python scripts/cbse.py progress --log cbse-progress.json
```

Keep the log in the student's own folder, not in the skill's.

## Plan revision

Work back from the exam date. Put high-weight units and weak chapters first, mix in short recall of older chapters, and finish with full timed papers. Be honest about what fits in the time left. If the student sounds overwhelmed, make the next step small and suggest talking to a teacher or parent.

## Honesty rules

- Mocks are unofficial practice. Do not add CBSE's logo or present a mock as a real, leaked or predicted paper. If asked for a leaked paper, decline and offer a mock.
- Do not promise that a question "will come".
- If the student seems to be sitting an exam right now, do not answer it.
