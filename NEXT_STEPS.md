# Next steps

State on 2026-12-25: the app builds (`app-debug.apk`, about 12 MB; release about 1.3 MB unsigned),
all tests pass, and Physics is complete as the pilot subject. Below is what is left, in the order
I recommend.

## 1. Check the Physics pilot on a real phone

- [ ] Install `app/build/outputs/apk/debug/app-debug.apk` on an Android phone (Android 8.0 or later).
      No emulator or device was available while building, so the app has only been run on
      Robolectric (JVM) tests, not on a screen.
- [ ] Walk through: Home → Physics → a chapter → Guide, Practice, Papers tabs → Question bank and
      its filters → mark a chapter studied and check the progress bar on Home.
- [ ] Also install the release build once it is signed (step 5): it is shrunk by R8, which can break
      JSON loading in ways the debug build and the tests do not show.
- [ ] Check dark mode, a small phone, and a large font size (Settings → Display → Font size).
- [ ] Have a Physics teacher read the 14 guides in `content/guides/physics/`. They were written from
      the syllabus notes and NCERT, and respect this session's exclusions, but have not been reviewed.
- [ ] Spot-check `content/sqp/physics.json`: each question's chapter and topic, and the `repeat`
      groups. Topics were read from text copies of the PDFs; a few long-answer questions with OR
      choices list only the first choice.

## 2. Board-exam questions (the "repeated questions" feature at full strength)

The app is ready for real board questions; none are entered yet, because `cbse-12-papers/` holds
CBSE **sample** papers, not board papers.

- [ ] Download real board papers and marking schemes from https://www.cbse.gov.in/cbsenew/question-paper.html
      (the site refuses automated download; use a browser), e.g. into `cbse-12-papers/board/<Subject>/`.
- [ ] Enter questions into `content/pyq/<subject>.json` as described in `content/pyq/README.md`:
      paper, set, question number, chapter, marks, topic, a short summary and a solution in our own words.
- [ ] Tag repeats with the same `repeat` key; use
      `python tools/build_content.py --suggest-repeats physics` to find candidates.
- [ ] Decide how many years to cover (suggest the last 5 sessions, Delhi and Outside Delhi, main set
      of each).

## 3. Sample-paper topics for the other 15 subjects

- [ ] Repeat what was done for Physics in `content/sqp/<subject>.json` for each subject, from
      `cbse-12-papers/text/<Subject>/` (2023-24 to 2026-27 at least). Map to current chapter ids
      (`python .claude/skills/cbse-class-12/scripts/cbse.py syllabus <subject>`), topics in our own
      words, no copied text.
- [ ] Add the OR alternatives in Sections B, C and E as separate entries (e.g. `"qno": "31 OR"`), so
      their topics count towards repeats too.
- [ ] Optionally add the older patterns (2020-21, 2021-22 Term 1 and Term 2) for subjects whose
      chapters did not change.

## 4. Chapter guides for the other 15 subjects

About 177 chapters. Write them in the same format as `content/guides/physics/`:
"In one line", key ideas, derivations or answers asked often, an exam tip, mistakes that lose marks,
and "not in this session's paper" lines from the NOT EXAMINED list.

- [ ] Maths, Chemistry, Biology (science stream, highest demand)
- [ ] Accountancy, Business Studies, Economics (commerce)
- [ ] History, Geography, Political Science, Physical Education
- [ ] Computer Science, Informatics Practices, Applied Maths
- [ ] **English Core** in English: sections `read`, `write`, `flamingo`, `vistas`. Do not reprint
      poems or passages (copyright); give themes, characters and answer frameworks.
- [ ] **Hindi Core in Hindi** (`content/guides/hindi-core/apathit.md`, `madhyam.md`, `sahitya.md`).
      The app already shows Hindi labels for this subject. Leave out the deleted lessons listed in
      the syllabus. Consider splitting `sahitya` into one section per lesson in the skill's
      syllabus, so each lesson gets its own guide.
- [ ] Have a subject teacher review each subject before release.

## 5. Release

- [ ] Create a release keystore (keep it out of Git; `.gitignore` already ignores `*.jks` and
      `keystore.properties`) and add a `signingConfigs.release` block to `app/build.gradle.kts`.
- [ ] Choose the final app name, package id (now `com.cbse12.guide`) and launcher icon.
- [ ] Add a short "About" screen: what the app is, that sample-paper and practice questions are not
      board questions, links to cbseacademic.nic.in, and the content session (2026-27).
- [ ] Privacy: the app has no internet permission and stores only chapter progress on the device.
      State this in the Play Store listing.
- [ ] Play Store: build an `.aab` with `./gradlew bundleRelease`, store listing, screenshots,
      content rating, target audience 13+.
- [ ] Optional: a GitHub Actions workflow that runs `python -m unittest discover tools`,
      `./gradlew testDebugUnitTest assembleDebug` and uploads the APK on each push.

## 6. Later improvements

- [ ] Chapter quiz mode: ask the practice questions one at a time and record a self-marked score.
- [ ] Search across guides and questions.
- [ ] Bookmarks for questions.
- [ ] Revision planner from the exam date, using unit marks and studied chapters.
- [ ] Formulas: the guides use Unicode text; if complex equations are needed, add a math renderer.
- [ ] Each session (2027-28 onward): update the skill's `syllabus.json` from the new CBSE syllabus,
      rebuild, and re-check guides against the new exclusions.
- [ ] Dependency updates flagged by lint: AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0, Compose BOM
      2026.12.00, core-ktx 1.20.0, activity-compose 1.13.1, lifecycle 2.11.1.
