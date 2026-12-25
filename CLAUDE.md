# CBSE Class 12 guide app

Offline Android app (Kotlin). `tools/build_content.py` builds its content from `content/` and the `cbse-class-12` skill.

## CBSE papers for reference

`cbse-12-papers/` holds official CBSE **sample** papers and marking schemes for 16 subjects, 2020-21 to 2026-27, plus CBSE question banks for 11 subjects. It is kept out of Git, so it exists only on machines where it was copied in.

- PDFs: `cbse-12-papers/<Subject>/`, for example `Physics/2025-26 Physics-SQP.pdf` (question paper) and `Physics/2025-26 Physics-MS.pdf` (marking scheme). `_hi` or `Hindi` in the name is the Hindi-medium version, `VI` is for visually impaired students, and 2021-22 has Term 1 (no suffix) and `_Term2`.
- Text copies: `cbse-12-papers/text/<Subject>/`, same names ending `.txt`, with `=== page N ===` markers. Search these first, then open the PDF page to confirm. The text loses superscripts (`3 x 10^8` becomes `3 x 108`), equations, figures and some Hindi letters, so never take a formula or number from it unchecked.
- `2023-24 PhysicalEducation` (both files) is scanned and has no text copy.
- `cbse-12-papers/index.html` links every PDF.

Rules:

- These are not board exam papers. Never add their questions to `content/pyq/`, which is only for real board questions (see `content/pyq/README.md`), and never label them "asked in" a year.
- The papers are CBSE copyright. Do not copy their questions, answers or PDFs into the app or into Git. Write original questions on the same pattern.
- When you use a paper in an answer, name the file and question number.
- Topics change between sessions. Check the current syllabus with `python .claude/skills/cbse-class-12/scripts/cbse.py syllabus <subject>`; use the `cbse-class-12` skill for mock tests and marking.
