#!/usr/bin/env python3
"""Build the Android app's offline content.

Reads
  .claude/skills/cbse-class-12/data/syllabus.json      subjects, units, chapters, exclusions
  .claude/skills/cbse-class-12/references/bank-*.md    original practice questions with answers
  content/guides/<subject>/<chapter>.md                chapter guides (English, or the subject's own language)
  content/pyq/<subject>.json                           real board-exam questions, by reference (see content/pyq/README.md)
  content/sqp/<subject>.json                           topics of CBSE sample-paper questions, own words (see content/sqp/README.md)

Writes
  app/src/main/assets/content/index.json
  app/src/main/assets/content/subjects/<subject>.json

Run:  python tools/build_content.py            (Gradle runs it before every build)
      python tools/build_content.py --suggest-repeats physics
"""
import argparse
import difflib
import json
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SKILL = ROOT / ".claude" / "skills" / "cbse-class-12"
CONTENT = ROOT / "content"
OUT = ROOT / "app" / "src" / "main" / "assets" / "content"

LANG_CODES = {"english-core": "en", "hindi-core": "hi"}


class ContentError(Exception):
    pass


def load_bank(subject_id):
    """Same format as cbse.py: '@ <chapter> <marks> <type>' then 'Q: ...' and 'A: ...' lines."""
    f = SKILL / "references" / ("bank-%s.md" % subject_id)
    if not f.exists():
        return []
    items, cur, field = [], None, None
    for line in f.read_text(encoding="utf-8").splitlines():
        m = re.match(r"^@ (\S+) (\d+) (\w+)\s*$", line)
        if m:
            cur = {"chapter": m[1], "marks": int(m[2]), "type": m[3], "q": "", "a": ""}
            items.append(cur)
            field = None
        elif cur is not None:
            if line.startswith("Q: "):
                field, line = "q", line[3:]
            elif line.startswith("A: "):
                field, line = "a", line[3:]
            elif line.startswith("#"):
                field = None
            if field:
                cur[field] += ("\n" if cur[field] else "") + line
    for n, i in enumerate(items, 1):
        i["q"], i["a"] = i["q"].strip(), i["a"].strip()
        i["id"] = "%s-b%d" % (subject_id, n)
    return items


def load_guides(subject_id, chapter_ids):
    folder = CONTENT / "guides" / subject_id
    guides = {}
    if not folder.is_dir():
        return guides
    for f in sorted(folder.glob("*.md")):
        cid = str(int(f.stem)) if f.stem.isdigit() else f.stem  # 01.md -> chapter "1"
        if cid not in chapter_ids:
            raise ContentError("%s: no chapter '%s' in %s" % (f.relative_to(ROOT), cid, subject_id))
        guides[cid] = f.read_text(encoding="utf-8").strip()
    return guides


def load_pyq(subject_id, chapter_ids, folder="pyq"):
    """Paper questions (board in pyq/, sample papers in sqp/) plus the repeat groups they form."""
    f = CONTENT / folder / ("%s.json" % subject_id)
    prefix = "p" if folder == "pyq" else "s"
    if not f.exists():
        return [], [], []
    data = json.loads(f.read_text(encoding="utf-8"))
    where = f.relative_to(ROOT)
    papers = data.get("papers", [])
    paper_ids = set()
    for p in papers:
        for k in ("id", "year", "label"):
            if k not in p:
                raise ContentError("%s: paper without '%s': %r" % (where, k, p))
        if p["id"] in paper_ids:
            raise ContentError("%s: paper id '%s' twice" % (where, p["id"]))
        paper_ids.add(p["id"])
    by_paper = {p["id"]: p for p in papers}

    questions = []
    for n, q in enumerate(data.get("questions", []), 1):
        for k in ("paper", "qno", "chapter", "marks", "topic"):
            if k not in q:
                raise ContentError("%s: question %d has no '%s'" % (where, n, k))
        if q["paper"] not in paper_ids:
            raise ContentError("%s: question %d names unknown paper '%s'" % (where, n, q["paper"]))
        if str(q["chapter"]) not in chapter_ids:
            raise ContentError("%s: question %d names unknown chapter '%s'" % (where, n, q["chapter"]))
        questions.append({
            "id": "%s-%s%d" % (subject_id, prefix, n),
            "paper": q["paper"],
            "qno": str(q["qno"]),
            "chapter": str(q["chapter"]),
            "marks": int(q["marks"]),
            "type": q.get("type", ""),
            "topic": q["topic"],
            "question": q.get("question", ""),
            "solution": q.get("solution", ""),
            "repeat": q.get("repeat") or None,
        })

    groups = {}
    for q in questions:
        if q["repeat"]:
            groups.setdefault(q["repeat"], []).append(q)
    repeats = []
    for key, qs in groups.items():
        chapters = {q["chapter"] for q in qs}
        if len(chapters) > 1:
            raise ContentError("%s: repeat '%s' spans chapters %s" % (where, key, sorted(chapters)))
        n_papers = len({q["paper"] for q in qs})
        if n_papers < 2:
            continue  # same paper only: not a repeat across years
        qs.sort(key=lambda q: (-by_paper[q["paper"]]["year"], q["paper"], q["qno"]))
        repeats.append({
            "key": key,
            "chapter": qs[0]["chapter"],
            "topic": qs[0]["topic"],
            "count": n_papers,  # number of different papers it came in
            "questions": [q["id"] for q in qs],
        })
    repeats.sort(key=lambda r: (-r["count"], r["topic"]))
    in_repeat = {qid for r in repeats for qid in r["questions"]}
    for q in questions:
        if q["id"] not in in_repeat:
            q["repeat"] = None
    return papers, questions, repeats


def build_subject(sid, s, data):
    units, chapter_ids = [], []
    for u in s["units"]:
        chs = []
        for c in u["chapters"]:
            chapter_ids.append(c["id"])
            chs.append({"id": c["id"], "name": c["name"], "note": c.get("note")})
        units.append({"name": u["name"], "marks": u.get("marks"), "chapters": chs})

    guides = load_guides(sid, set(chapter_ids))
    bank = load_bank(sid)
    for b in bank:
        if b["chapter"] not in chapter_ids:
            raise ContentError("bank-%s.md: unknown chapter '%s'" % (sid, b["chapter"]))
    papers, pyq, repeats = load_pyq(sid, set(chapter_ids))
    s_papers, s_questions, s_repeats = load_pyq(sid, set(chapter_ids), "sqp")

    return {
        "id": sid,
        "code": s["code"],
        "title": s["title"],
        "language": LANG_CODES.get(sid, "en"),
        "maxMarks": s.get("max_marks"),
        "minutes": s.get("minutes"),
        "notes": s.get("notes", []),
        "notExamined": [b[1] for b in s.get("banned", [])],
        "syllabusUrl": data["curriculum_base"] + s["pdf"] if s.get("pdf") else None,
        "samplePaperUrl": data["sqp_base"] + s["sqp"] + "-SQP.pdf" if s.get("sqp") else None,
        "units": units,
        "guides": guides,
        "bank": [{k: b[k] for k in ("id", "chapter", "marks", "type", "q", "a")} for b in bank],
        "board": {"papers": papers, "questions": pyq, "repeats": repeats},
        "sample": {"papers": s_papers, "questions": s_questions, "repeats": s_repeats},
    }


def build():
    data = json.loads((SKILL / "data" / "syllabus.json").read_text(encoding="utf-8"))
    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "subjects").mkdir(parents=True)
    index = []
    for sid, s in data["subjects"].items():
        subj = build_subject(sid, s, data)
        (OUT / "subjects" / ("%s.json" % sid)).write_text(
            json.dumps(subj, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
        index.append({
            "id": sid,
            "code": subj["code"],
            "title": subj["title"],
            "language": subj["language"],
            "chapters": sum(len(u["chapters"]) for u in subj["units"]),
            "guides": len(subj["guides"]),
            "bank": len(subj["bank"]),
            "pyq": len(subj["board"]["questions"]),
            "sample": len(subj["sample"]["questions"]),
        })
    (OUT / "index.json").write_text(json.dumps(
        {"session": data["session"], "subjects": index}, ensure_ascii=False, indent=1), encoding="utf-8")
    for i in index:
        print("%-22s chapters %2d  guides %2d  bank %2d  board %3d  sample %3d" % (
            i["id"], i["chapters"], i["guides"], i["bank"], i["pyq"], i["sample"]))


def suggest_repeats(sid, folder="pyq"):
    """Print pairs of past-paper questions from different papers whose wording is alike."""
    data = json.loads((SKILL / "data" / "syllabus.json").read_text(encoding="utf-8"))
    s = data["subjects"][sid]
    ids = {c["id"] for u in s["units"] for c in u["chapters"]}
    _, qs, _ = load_pyq(sid, ids, folder)
    norm = lambda t: re.sub(r"\W+", " ", t.lower()).strip()
    for i, a in enumerate(qs):
        for b in qs[i + 1:]:
            if a["chapter"] != b["chapter"] or a["paper"] == b["paper"]:
                continue
            r = difflib.SequenceMatcher(None, norm(a["topic"] + " " + a["question"]),
                                        norm(b["topic"] + " " + b["question"])).ratio()
            if r >= 0.6:
                print("%.2f  %s Q%s  ~  %s Q%s   [%s | %s]" % (
                    r, a["paper"], a["qno"], b["paper"], b["qno"], a["topic"], b["topic"]))


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--suggest-repeats", metavar="SUBJECT")
    ap.add_argument("--folder", default="pyq", choices=["pyq", "sqp"], help="with --suggest-repeats")
    a = ap.parse_args()
    try:
        if a.suggest_repeats:
            suggest_repeats(a.suggest_repeats, a.folder)
        else:
            build()
    except ContentError as e:
        sys.exit("content error: %s" % e)
