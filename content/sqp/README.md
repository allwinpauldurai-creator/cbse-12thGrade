# CBSE sample-paper topics

One file per subject (`physics.json`, ...), in the same format as `content/pyq/` (see its README),
plus an optional `file` on each paper naming the PDF in `cbse-12-papers/`.

These map each question of CBSE's official **sample** question papers to a chapter and a topic,
so the app can show which topics CBSE sets again and again. They are not board-exam questions;
the app labels them "CBSE Sample Paper 2025-26 · Q12" and never "asked in 2025".

Rules (see also CLAUDE.md):

- Write `topic` in your own words. Do not copy question text, answers or figures from the papers;
  leave `question` and `solution` out.
- Use the same `repeat` key for questions in **different** papers that test the same idea.
  The app highlights such topics as "In N sample papers".
- Map chapters to the current syllabus (`python .claude/skills/cbse-class-12/scripts/cbse.py syllabus <subject>`).
  Skip questions on topics that are no longer examined.

Find likely repeats you have not tagged:

```
python tools/build_content.py --suggest-repeats physics --folder sqp
```
