#!/usr/bin/env python3
"""CBSE exam helper (Python 3.8+, standard library only).

  cbse.py subjects                              list subjects
  cbse.py syllabus  SUBJECT                     chapters, marks, exclusions
  cbse.py bank      SUBJECT [--chapter ID ...] [--marks N] [--n N] [--seed S] [--no-answers]
  cbse.py blueprint SUBJECT [--chapters ID ...] [--marks N] [--focus ID ...] [--seed S] [--out plan.json]
  cbse.py check     paper.json                  verify a written paper before showing it
  cbse.py render    paper.json [--outdir DIR]   printable question paper + separate marking scheme
  cbse.py record    paper.json --scores 1=1,2=0,21=1.5 [--log FILE]
  cbse.py progress  [--log FILE]                chapter-wise strength table
"""
import argparse, collections, datetime, html, json, random, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = json.loads((ROOT / "data" / "syllabus.json").read_text(encoding="utf-8"))
SUBJECTS = DATA["subjects"]
OBJECTIVE = {"MCQ", "AR"}
TYPE_NAMES = {"MCQ": "multiple choice", "AR": "assertion-reason", "VSA": "very short answer",
              "SA": "short answer", "LA": "long answer", "CASE": "case/source based",
              "MAP": "map work", "TASK": "language task"}


def die(msg):
    sys.exit("error: " + msg)


def subject(key):
    k = key.lower().replace(" ", "-")
    for name, s in SUBJECTS.items():
        if k in (name, s["code"]) or k in s.get("aliases", []):
            return name, s
    die("unknown subject '%s'. Choose from: %s" % (key, ", ".join(SUBJECTS)))


def chapters_of(s):
    """id -> (chapter, unit)"""
    return {c["id"]: (c, u) for u in s["units"] for c in u["chapters"]}


def pick_chapters(s, ids):
    known = chapters_of(s)
    bad = [i for i in ids if i not in known]
    if bad:
        die("unknown chapter id %s. Known: %s" % (", ".join(bad), ", ".join(known)))
    return ids


# ---------------------------------------------------------------- blueprint
def slots_from_pattern(s):
    out, no = [], 1
    for sec in s["pattern"]:
        for typ, marks, count, choice in sec["slots"]:
            for i in range(count):
                out.append({"no": no, "section": sec["name"], "area": sec.get("area"),
                            "type": typ, "marks": marks,
                            "internal_choice": i >= count - choice})
                no += 1
    return out


def slots_for_test(marks):
    """Balanced mix for a chapter/custom test of any size."""
    slots, left = [], marks
    mix = [("LA", 5, .20), ("CASE", 4, .15), ("SA", 3, .25), ("VSA", 2, .15)]
    for typ, m, share in mix:
        n = int(marks * share / m + .5)
        n = min(n, left // m)
        slots += [(typ, m)] * n
        left -= n * m
    ar = left // 6
    slots += [("MCQ", 1)] * (left - ar) + [("AR", 1)] * ar
    order = {"MCQ": 0, "AR": 1, "VSA": 2, "SA": 3, "CASE": 4, "LA": 5}
    names = {"MCQ": "A", "AR": "A", "VSA": "B", "SA": "C", "CASE": "D", "LA": "E"}
    slots.sort(key=lambda t: order[t[0]])
    return [{"no": i, "section": names[t], "area": None, "type": t, "marks": m,
             "internal_choice": t == "LA"} for i, (t, m) in enumerate(slots, 1)]


def allocate(s, slots, chosen, focus, rng):
    """Give every slot a chapter so that unit totals land on the official weightage."""
    slots = [x for x in slots if x["type"] != "MAP"]     # map marks sit outside the unit weightage
    units = []
    for u in s["units"]:
        ids = [c["id"] for c in u["chapters"] if c["id"] in chosen]
        if ids:
            full = len(u["chapters"])
            units.append({"name": u["name"], "area": u.get("area"), "ids": ids,
                          "target": u["marks"] * len(ids) / full})
    total = sum(x["marks"] for x in slots)
    # scale targets inside each area (or over the paper when there are no areas)
    for a in {u["area"] for u in units}:
        grp = [u for u in units if u["area"] == a]
        have = sum(x["marks"] for x in slots if x["area"] == a) if any(x["area"] for x in slots) else \
            total * sum(u["target"] for u in grp) / sum(u["target"] for u in units)
        k = have / sum(u["target"] for u in grp)
        for u in grp:
            u["target"] *= k
    best = None
    for _ in range(1500):
        got = [0] * len(units)
        used = collections.Counter()
        plan = {}
        for x in sorted(slots, key=lambda x: (-x["marks"], rng.random())):
            allowed = [i for i, u in enumerate(units) if x["area"] is None or u["area"] == x["area"]]
            if not allowed:
                die("no chapters selected for section %s (%s)" % (x["section"], x["area"]))
            gap = lambda i: units[i]["target"] - got[i]
            fits = [i for i in allowed if gap(i) >= x["marks"] - .5] or [max(allowed, key=gap)]
            i = rng.choices(fits, [max(gap(j), .1) for j in fits])[0]
            got[i] += x["marks"]
            ids = units[i]["ids"]
            low = min(used[c] / (2 if c in focus else 1) for c in ids)
            c = rng.choice([c for c in ids if used[c] / (2 if c in focus else 1) == low])
            used[c] += x["marks"]
            plan[x["no"]] = c
        err = sum(abs(g - u["target"]) for g, u in zip(got, units))
        missed = len(chosen) - len(used)
        if best is None or (err + 2 * missed) < best[0]:
            best = (err + 2 * missed, plan, got)
            if best[0] < .01:
                break
    return best[1], [(u["name"], round(u["target"], 1), g) for u, g in zip(units, best[2])]


def assign_levels(s, slots, rng):
    """R = remember/understand, A = apply, H = analyse/evaluate/create."""
    total = sum(x["marks"] for x in slots)
    want = {k: v * total / sum(s["levels"].values()) for k, v in s["levels"].items()}
    for x in sorted(slots, key=lambda x: (-x["marks"], rng.random())):
        k = max(want, key=lambda k: (want[k], rng.random()))
        x["level"] = k
        want[k] -= x["marks"]


def cmd_blueprint(a):
    name, s = subject(a.subject)
    seed = a.seed if a.seed is not None else random.SystemRandom().randrange(10**6)
    rng = random.Random(seed)
    if s.get("language"):
        if a.chapters or a.marks:
            die("language subjects have a fixed task list; run without --chapters/--marks "
                "and use only the tasks you need")
        slots = slots_from_pattern(s)
        tasks = [t for sec in s["pattern"] for t in sec["tasks"]]
        for x, t in zip(slots, tasks):
            x["task"] = t["task"]
            if t.get("pool"):
                pool = s["pools"][t["pool"]]
                x["texts"] = rng.sample(pool, min(t["pick"], len(pool)))
        tally = []
    else:
        chosen = pick_chapters(s, a.chapters) if a.chapters else list(chapters_of(s))
        focus = set(pick_chapters(s, a.focus)) if a.focus else set()
        full = not a.chapters and a.marks in (None, s["max_marks"])
        slots = slots_from_pattern(s) if full else slots_for_test(a.marks or 25)
        plan, tally = allocate(s, slots, set(chosen), focus, rng)
        names = chapters_of(s)
        assign_levels(s, slots, rng)
        for x in slots:
            if x["type"] == "MAP":
                x["chapter"], x["chapter_name"], x["level"] = "map", "Map list in the syllabus notes", "R"
                continue
            c = names[plan[x["no"]]][0]
            x["chapter"], x["chapter_name"] = c["id"], c["name"]
    total = sum(x["marks"] for x in slots)
    out = {"class": DATA["class"], "session": DATA["session"], "subject": name, "title": s["title"],
           "code": s["code"], "seed": seed, "marks": total,
           "minutes": s["minutes"] if total == s["max_marks"] else round(total * s["minutes"] / s["max_marks"] / 5) * 5,
           "slots": slots}
    if a.out:
        Path(a.out).write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")
    print("%s (%s)  Class %s  %s marks  %s min  seed %s" %
          (s["title"], s["code"], DATA["class"], total, out["minutes"], seed))
    for x in slots:
        what = x.get("task") or "%s  %s" % (x["chapter"], x["chapter_name"])
        if x.get("texts"):
            what += "  <- " + "; ".join(x["texts"])
        print("Q%-3s %-14s %-5s %sm %s %s%s" % (x["no"], x["section"], x["type"], x["marks"],
              x.get("level", "-"), what, "  [+OR]" if x["internal_choice"] else ""))
    if tally:
        print("\nUnit marks (target -> planned)")
        for n, t, g in tally:
            print("  %-48s %5s -> %s" % (n[:48], t, g))
        if any(x["type"] == "MAP" for x in slots):
            print("  (map marks are extra to these units)")


# ---------------------------------------------------------------- bank
def load_bank(name):
    f = ROOT / "references" / ("bank-%s.md" % SUBJECTS[name].get("bank", name))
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
    for i in items:
        i["q"], i["a"] = i["q"].strip(), i["a"].strip()
    return items


def cmd_bank(a):
    name, s = subject(a.subject)
    items = load_bank(name)
    if a.chapter:
        ids = list(s.get("bank_groups", {})) if s.get("language") else list(chapters_of(s))
        bad = [c for c in a.chapter if c not in ids]
        if bad:
            die("unknown chapter id %s. Known: %s" % (", ".join(bad), ", ".join(ids)))
        items = [i for i in items if i["chapter"] in a.chapter]
    if a.marks:
        items = [i for i in items if i["marks"] == a.marks]
    if a.n and a.n < len(items):
        items = random.Random(a.seed).sample(items, a.n)
    if not items:
        print("No bank questions match. Write fresh ones from the syllabus.")
    for n, i in enumerate(items, 1):
        print("%d. [ch %s | %sm | %s] %s" % (n, i["chapter"], i["marks"], i["type"], i["q"]))
        if not a.no_answers:
            print("   ANSWER: " + i["a"])
        print()


# ---------------------------------------------------------------- check
def variants(q):
    """The question itself plus its OR alternative."""
    yield "Q%s" % q["no"], q
    if q.get("or"):
        alt = dict(q["or"])
        alt.setdefault("marks", q["marks"])
        alt.setdefault("type", q["type"])
        yield "Q%s(OR)" % q["no"], alt


def check(p):
    errors, warns = [], []
    try:
        name, s = subject(p["subject"])
        qs = p["questions"]
    except KeyError as e:
        return ["paper is missing key %s" % e], []
    total = sum(q.get("marks", 0) for q in qs)
    if "marks" in p and total != p["marks"]:
        errors.append("question marks add to %s, paper says %s" % (total, p["marks"]))
    if [q.get("no") for q in qs] != list(range(1, len(qs) + 1)):
        errors.append("question numbers are not 1..%d in order" % len(qs))
    if total == s["max_marks"]:
        want = [(x["section"], x["type"], x["marks"]) for x in slots_from_pattern(s)]
        got = [(q.get("section"), q.get("type"), q.get("marks")) for q in qs]
        if len(want) != len(got):
            errors.append("full paper needs %d questions, found %d" % (len(want), len(got)))
        for i, (w, g) in enumerate(zip(want, got), 1):
            obj = lambda t: "OBJ" if t in OBJECTIVE else t
            if (w[0], obj(w[1]), w[2]) != (g[0], obj(g[1]), g[2]):
                errors.append("Q%d should be section %s %s %sm, found %s %s %sm" % ((i,) + w + g))
    known = {} if s.get("language") else chapters_of(s)
    letters, seen, unit = [], {}, collections.Counter()
    for q in qs:
        if known and q.get("chapter") != "map":
            if q.get("chapter") not in known:
                errors.append("Q%s has unknown chapter id %r" % (q.get("no"), q.get("chapter")))
            else:
                unit[known[q["chapter"]][1]["name"]] += q["marks"]
        for tag, v in variants(q):
            text = v.get("text", "") or ""
            parts = v.get("parts") or []
            if not text.strip():
                errors.append(tag + " has no question text")
            if parts:
                if sum(x.get("marks", 0) for x in parts) != v["marks"]:
                    errors.append("%s parts add to %s, not %s" % (tag, sum(x.get("marks", 0) for x in parts), v["marks"]))
                for n, x in enumerate(parts, 1):
                    if not str(x.get("answer", "")).strip():
                        errors.append("%s part %d has no answer" % (tag, n))
            elif not str(v.get("answer", "")).strip():
                errors.append(tag + " has no answer")
            sch = v.get("scheme")
            if sch and abs(sum(m for _, m in sch) - v["marks"]) > 1e-6:
                errors.append("%s marking steps add to %s, not %s" % (tag, sum(m for _, m in sch), v["marks"]))
            if not sch and not parts and v["marks"] >= 2:
                warns.append(tag + " has no step-wise marking scheme")
            if v["type"] in OBJECTIVE and not parts:
                opts = v.get("options") or []
                if len(opts) != 4:
                    errors.append("%s needs 4 options, has %d" % (tag, len(opts)))
                elif len({str(o).strip().lower() for o in opts}) < 4:
                    errors.append(tag + " has repeated options")
                m = re.match(r"\(?([A-Da-d])\b", str(v.get("answer", "")))
                if not m:
                    errors.append(tag + " answer must start with the option letter A-D")
                elif v["type"] == "MCQ":
                    letters.append(m[1].upper())
            blob = " ".join([text] + [str(o) for o in v.get("options") or []] + [str(x.get("text", "")) for x in parts])
            for pat, why in s.get("banned", []):
                if re.search(pat, blob, re.I):
                    warns.append("%s may be outside the exam syllabus: %s" % (tag, why))
            key = re.sub(r"\W+", " ", blob.lower()).strip()
            if key in seen:
                errors.append("%s repeats %s" % (tag, seen[key]))
            seen[key] = tag
            if not v.get("source", q.get("source")):
                errors.append(tag + " has no source ('original' or the exact paper it came from)")
    if len(letters) >= 8:
        c = collections.Counter(letters)
        for l in "ABCD":
            if c[l] > .4 * len(letters):
                warns.append("answer %s is correct in %d of %d MCQs; reshuffle options" % (l, c[l], len(letters)))
            if c[l] == 0:
                warns.append("answer %s is never correct; reshuffle options" % l)
    if total == s["max_marks"] and known:
        for u in s["units"]:
            if abs(unit[u["name"]] - u["marks"]) > 2 and not s.get("soft_units"):
                warns.append("unit '%s' has %s marks, official weightage %s" % (u["name"], unit[u["name"]], u["marks"]))
    return errors, warns


def cmd_check(a):
    p = json.loads(Path(a.paper).read_text(encoding="utf-8"))
    errors, warns = check(p)
    for e in errors:
        print("ERROR   " + e)
    for w in warns:
        print("CHECK   " + w)
    print("%d questions, %s marks: %d errors, %d things to look at" %
          (len(p.get("questions", [])), sum(q.get("marks", 0) for q in p.get("questions", [])), len(errors), len(warns)))
    if errors:
        sys.exit(1)


# ---------------------------------------------------------------- render
CSS = """body{font:12pt/1.5 Georgia,'Noto Serif','Nirmala UI','Noto Serif Devanagari',serif;max-width:190mm;margin:10mm auto;padding:0 6mm;color:#111;background:#fff}
h1{font-size:15pt;text-align:center;margin:0}.meta{display:flex;justify-content:space-between;border-bottom:1.5px solid #111;padding:4px 0;margin-bottom:8px;font-weight:bold}
.sub,.note{text-align:center;margin:2px 0;font-size:10.5pt}h2{font-size:12.5pt;text-align:center;margin:18px 0 6px}
.q{display:grid;grid-template-columns:2.4em 1fr 2.4em;gap:4px;margin:9px 0;break-inside:avoid}.q>.m{text-align:right;font-weight:bold}
.t{white-space:pre-wrap;overflow-wrap:anywhere}.opts{display:grid;grid-template-columns:1fr 1fr;gap:2px 16px;margin-top:4px}.or{text-align:center;font-weight:bold;margin:6px 0}
ol.p{margin:4px 0;padding-left:1.6em}table{border-collapse:collapse;margin:6px 0}td,th{border:1px solid #444;padding:3px 8px}pre{font:10.5pt/1.4 Consolas,monospace;margin:4px 0;white-space:pre-wrap}
svg,img{max-width:100%;height:auto}.src{font-size:9pt;color:#555}.st{display:flex;justify-content:space-between;gap:12px;border-top:1px dotted #aaa}
@media(max-width:600px){.opts{grid-template-columns:1fr}}@media print{body{margin:0;max-width:none}}"""


def fmt(t):
    """Escape, then allow light markup: ^{..} _{..} **bold** and ```code```."""
    out = []
    for i, seg in enumerate(re.split(r"```(?:\w+\n)?", str(t))):
        seg = html.escape(seg)
        if i % 2:
            out.append("<pre>%s</pre>" % seg.strip("\n"))
        else:
            seg = re.sub(r"\^\{([^{}]*)\}", r"<sup>\1</sup>", seg)
            seg = re.sub(r"_\{([^{}]*)\}", r"<sub>\1</sub>", seg)
            out.append(re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", seg))
    return "".join(out)


def figure(v):
    """Figures are SVG or table markup written with the paper; scripts and links are refused."""
    f = v.get("figure", "")
    if f and re.search(r"<\s*(script|iframe|object|embed|foreignobject)|\son\w+\s*=|javascript:|(?:href|src)\s*=", f, re.I):
        die("figure markup may hold only plain SVG or table tags")
    return "<div>%s</div>" % f if f else ""


def body(v, answers):
    o = ["<div class=t>%s</div>%s" % (fmt(v["text"]), figure(v))]
    if v.get("options"):
        o.append("<div class=opts>%s</div>" % "".join("<div>(%s) %s</div>" % (l, fmt(x)) for l, x in zip("ABCD", v["options"])))
    if v.get("parts"):
        o.append("<ol class=p type=i>%s</ol>" % "".join(
            "<li>%s <b>[%s]</b>%s</li>" % (fmt(x["text"]), x["marks"],
                                         "<br><b>Ans.</b> " + fmt(x["answer"]) if answers else "") for x in v["parts"]))
    if answers:
        if v.get("answer"):
            o.append("<div class=t><b>Ans.</b> %s</div>" % fmt(v["answer"]))
        for step, m in v.get("scheme") or []:
            o.append("<div class=st><span>%s</span><span>%s</span></div>" % (fmt(step), m))
    return "".join(o)


def page(p, s, answers):
    head = "MARKING SCHEME" if answers else "PRACTICE QUESTION PAPER"
    o = ["<!doctype html><html lang=%s><meta charset=utf-8><meta name=viewport content='width=device-width'><title>%s</title><style>%s</style>" %
         ("hi" if s["title"].startswith("Hindi") else "en", html.escape("%s - %s" % (p.get("title") or s["title"], head.title())), CSS),
         "<h1>%s (%s)</h1><p class=sub>%s &middot; Class %s &middot; %s</p>" %
         (html.escape(p.get("title") or s["title"]), s["code"], head, DATA["class"], DATA["session"]),
         "<div class=meta><span>Time: %s min</span><span>Maximum marks: %s</span></div>" % (p.get("minutes", s["minutes"]), s["attempt"] if p["marks"] == s["max_marks"] and s.get("attempt") else p["marks"]),
         "<p class=note>Unofficial practice material. Not issued by CBSE.</p>"]
    if not answers:
        ins = p.get("instructions") or ["All questions are compulsory.",
              "Where an OR is given, attempt only one alternative.", "Marks are shown at the right of each question."] + s.get("instructions", [])
        o.append("<ol>%s</ol>" % "".join("<li>%s</li>" % fmt(i) for i in ins))
    sec = None
    for q in p["questions"]:
        if q["section"] != sec:
            sec = q["section"]
            o.append("<h2>%s</h2>" % html.escape("Section " + sec if len(sec) == 1 else sec))
        inner = body(q, answers)
        if q.get("or"):
            inner += "<div class=or>OR</div>" + body(q["or"], answers)
        if q.get("source", "original") != "original":
            inner += "<div class=src>Source: %s</div>" % html.escape(q["source"])
        o.append("<div class=q><b>%s.</b><div>%s</div><div class=m>%s</div></div>" % (q["no"], inner, q["marks"]))
    return "\n".join(o)


def cmd_render(a):
    src = Path(a.paper)
    p = json.loads(src.read_text(encoding="utf-8"))
    errors, _ = check(p)
    if errors:
        die("paper has %d errors; run check and fix them first" % len(errors))
    _, s = subject(p["subject"])
    out = Path(a.outdir) if a.outdir else src.parent
    out.mkdir(parents=True, exist_ok=True)
    for suffix, ans in (("question-paper", False), ("marking-scheme", True)):
        f = out / ("%s-%s.html" % (src.stem, suffix))
        f.write_text(page(p, s, ans), encoding="utf-8")
        print(f)


# ---------------------------------------------------------------- progress
def cmd_record(a):
    p = json.loads(Path(a.paper).read_text(encoding="utf-8"))
    qs = {q["no"]: q for q in p["questions"]}
    rows = []
    for item in a.scores.split(","):
        m = re.match(r"^\s*(\d+)\s*=\s*(\d+(?:\.\d+)?)\s*$", item)
        if not m or int(m[1]) not in qs:
            die("cannot read score '%s' (use question=marks, e.g. 21=1.5)" % item)
        q, got = qs[int(m[1])], float(m[2])
        if got > q["marks"]:
            die("Q%s is out of %s, not %s" % (q["no"], q["marks"], got))
        rows.append({"date": datetime.date.today().isoformat(), "subject": p["subject"], "paper": Path(a.paper).stem,
                     "chapter": q.get("chapter") or q["section"], "got": got, "max": q["marks"]})
    log = Path(a.log)
    old = json.loads(log.read_text(encoding="utf-8")) if log.exists() else []
    log.write_text(json.dumps(old + rows, indent=0), encoding="utf-8")
    print("Recorded %d answers: %g/%g" % (len(rows), sum(r["got"] for r in rows), sum(r["max"] for r in rows)))


def cmd_progress(a):
    log = Path(a.log)
    if not log.exists():
        die("no progress file at %s yet; use 'record' after a test" % log)
    t = collections.defaultdict(lambda: [0, 0])
    for r in json.loads(log.read_text(encoding="utf-8")):
        t[(r["subject"], r["chapter"])][0] += r["got"]
        t[(r["subject"], r["chapter"])][1] += r["max"]
    for (sub, ch), (g, m) in sorted(t.items(), key=lambda kv: kv[1][0] / kv[1][1]):
        s = SUBJECTS.get(sub, {"language": 1})
        nm = ch if s.get("language") else chapters_of(s).get(ch, ({"name": ch},))[0]["name"]
        print("%3d%%  %5g/%-5g %-16s %s  %s" % (100 * g / m, g, m, sub, ch, nm))


def cmd_subjects(a):
    for n, s in SUBJECTS.items():
        print("%-20s %-4s %s (%s marks theory)  bank: %d questions" % (n, s["code"], s["title"], s.get("attempt", s["max_marks"]), len(load_bank(n))))


def plain(pattern):
    """Turn a banned-topic pattern into words a reader can follow."""
    t = re.sub(r"\(\?[^()]*\)|\([^()]*\)\?|\{\d\}|(?<=,)\?|,\?", "", pattern)
    t = re.sub(r"\((\w+)\|[^)]*\)", r"\1", t)
    t = re.sub(r"\[(\w)[^\]]*\]", r"\1", t).replace(r"\b", "").replace(".?", "-")
    return ", ".join(x.replace("?", "").replace("\\", "").replace(".", " ").strip(" ()*") for x in t.split("|"))


def cmd_syllabus(a):
    name, s = subject(a.subject)
    print("%s (%s) Class %s, session %s: %s marks, %s min" % (s["title"], s["code"], DATA["class"], DATA["session"], s.get("attempt", s["max_marks"]), s["minutes"]))
    for u in s["units"]:
        print("\n%s%s" % (u["name"], "  [%s marks]" % u["marks"] if u.get("marks") else ""))
        for c in u["chapters"]:
            print("  %-4s %s%s" % (c["id"], c["name"], "  (%s)" % c["note"] if c.get("note") else ""))
    print("\nPattern")
    for sec in s["pattern"]:
        print("  %s: %s" % (sec["name"], ", ".join("%d x %s %sm%s" % (n, t, m, " (%d with OR)" % c if c else "") for t, m, n, c in sec["slots"])))
    print("Levels (%% marks): recall/understand %s, apply %s, analyse/evaluate/create %s" % tuple(s["levels"][k] for k in "RAH"))
    for n in s.get("notes", []):
        print("NOTE  " + n)
    for pat, why in s.get("banned", []):
        print("NOT EXAMINED  %s (%s)" % (plain(pat), why))
    print("Official syllabus:     " + DATA["curriculum_base"] + s["pdf"])
    print("Official sample paper: " + DATA["sqp_base"] + s["sqp"] + "-SQP.pdf   (marking scheme: -MS.pdf)")


def main():
    for st in (sys.stdout, sys.stderr):
        if hasattr(st, "reconfigure"):
            st.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sp = ap.add_subparsers(dest="cmd", required=True)
    sp.add_parser("subjects").set_defaults(f=cmd_subjects)
    x = sp.add_parser("syllabus"); x.add_argument("subject"); x.set_defaults(f=cmd_syllabus)
    x = sp.add_parser("bank"); x.add_argument("subject"); x.add_argument("--chapter", nargs="+")
    x.add_argument("--marks", type=int); x.add_argument("--n", type=int); x.add_argument("--seed", type=int)
    x.add_argument("--no-answers", action="store_true"); x.set_defaults(f=cmd_bank)
    x = sp.add_parser("blueprint"); x.add_argument("subject"); x.add_argument("--chapters", nargs="+")
    x.add_argument("--marks", type=int); x.add_argument("--focus", nargs="+"); x.add_argument("--seed", type=int)
    x.add_argument("--out"); x.set_defaults(f=cmd_blueprint)
    x = sp.add_parser("check"); x.add_argument("paper"); x.set_defaults(f=cmd_check)
    x = sp.add_parser("render"); x.add_argument("paper"); x.add_argument("--outdir"); x.set_defaults(f=cmd_render)
    x = sp.add_parser("record"); x.add_argument("paper"); x.add_argument("--scores", required=True)
    x.add_argument("--log", default="cbse-progress.json"); x.set_defaults(f=cmd_record)
    x = sp.add_parser("progress"); x.add_argument("--log", default="cbse-progress.json"); x.set_defaults(f=cmd_progress)
    a = ap.parse_args()
    if getattr(a, "marks", None) is not None and a.cmd == "blueprint" and not 5 <= a.marks <= 100:
        die("--marks must be between 5 and 100")
    a.f(a)


if __name__ == "__main__":
    main()
