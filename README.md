# CBSE Class 12 Guide (offline Android app)

An offline study app for CBSE Class 12 board-exam students. It works with no internet connection:
all content is bundled in the APK.

- **Subjects and chapters** for all 16 subjects of the 2026-27 syllabus, with unit marks, exam notes
  and topics that are not examined.
- **Chapter guides**: key ideas, formulas, derivations asked often, exam tips and common mistakes.
  Taught in English; language subjects in their own language (Hindi Core screens are in Hindi).
  Guides are written for all 14 Physics chapters so far.
- **Practice questions** with step-marked answers for every subject (original questions written on
  board-exam patterns, from the `cbse-class-12` skill).
- **Papers** for each chapter:
  - *Board papers*: real board-exam questions, referred to by year, set and question number, with
    questions asked in more than one year highlighted ("Asked 3 times") and every paper listed.
    No board papers have been entered yet; see `content/pyq/README.md`.
  - *CBSE sample papers*: which topic each question of CBSE's official sample papers tested, in our
    own words, with topics that recur across years highlighted ("In 3 sample papers").
    Physics: 4 papers (2023-24 to 2026-27), 132 questions, 37 recurring topics.
- **Question bank** per subject: board, sample-paper and practice questions, filtered by chapter,
  marks and "repeated only".
- **Progress**: mark chapters as studied.

## Build

Needs JDK 17 or later, the Android SDK (platform 37), and Python 3.8+ (used by the build to generate content).

```
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # unit tests and Robolectric UI-flow tests
python -m unittest discover tools
```

Install on a phone with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy the APK to
the phone and open it (allow "install unknown apps").

`./gradlew assembleRelease` builds a shrunk, **unsigned** release APK; signing is listed in
[NEXT_STEPS.md](NEXT_STEPS.md).

## How content gets into the app

`tools/build_content.py` runs before every Gradle build and writes `app/src/main/assets/content/`
(generated, not committed) from:

| Source | What |
|---|---|
| `.claude/skills/cbse-class-12/data/syllabus.json` | subjects, units, chapters, marks, exclusions |
| `.claude/skills/cbse-class-12/references/bank-*.md` | practice questions with answers |
| `content/guides/<subject>/<chapter>.md` | chapter guides (`01.md` is chapter 1; language subjects use the section id, e.g. `sahitya.md`) |
| `content/pyq/<subject>.json` | real board-exam questions by reference |
| `content/sqp/<subject>.json` | sample-paper question topics by reference |

Guides use a small Markdown subset: `##` headings, `- ` bullets (indent two spaces to nest),
`> ` exam tips and `**bold**`.

## Code

| Path | What |
|---|---|
| `app/src/main/java/com/cbse12/guide/data/` | content model, asset loading, repeat grouping, progress |
| `app/src/main/java/com/cbse12/guide/ui/` | Compose screens, Markdown renderer, English and Hindi labels |
| `app/src/test/` | unit tests and `AppFlowTest` (drives the real app on Robolectric) |
| `tools/` | content build and its tests |

## Copyright

CBSE papers and NCERT books are copyright. The app does not reproduce them: board and sample-paper
questions are referred to by paper and question number with topics and solutions in our own words.
`cbse-12-papers/` (sample papers kept for reference) is not committed. See `CLAUDE.md`.
