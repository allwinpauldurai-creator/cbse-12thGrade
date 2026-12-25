"""Tests for tools/build_content.py.  Run:  python -m unittest discover tools"""
import json
import tempfile
import unittest
from pathlib import Path

import build_content as bc

CHAPTERS = {"1", "2", "4"}


def pyq(papers, questions):
    return {"papers": papers, "questions": questions}


P = [
    {"id": "2024a", "year": 2024, "label": "2024 Set 1"},
    {"id": "2023a", "year": 2023, "label": "2023 Set 1"},
    {"id": "2020a", "year": 2020, "label": "2020 Set 1"},
]


def q(paper, qno, chapter="4", repeat=None, topic="Force between wires"):
    d = {"paper": paper, "qno": qno, "chapter": chapter, "marks": 3, "topic": topic}
    if repeat:
        d["repeat"] = repeat
    return d


class LoadPyqTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.old = bc.CONTENT, bc.ROOT
        bc.ROOT = Path(self.tmp.name)
        bc.CONTENT = bc.ROOT / "content"
        (bc.CONTENT / "pyq").mkdir(parents=True)

    def tearDown(self):
        bc.CONTENT, bc.ROOT = self.old
        self.tmp.cleanup()

    def load(self, data):
        (bc.CONTENT / "pyq" / "physics.json").write_text(json.dumps(data), encoding="utf-8")
        return bc.load_pyq("physics", CHAPTERS)

    def test_no_file_means_nothing(self):
        self.assertEqual(bc.load_pyq("physics", CHAPTERS), ([], [], []))

    def test_repeat_group_lists_every_occurrence_newest_first(self):
        _, qs, reps = self.load(pyq(P, [
            q("2020a", "5", repeat="wires"), q("2024a", "17", repeat="wires"),
            q("2023a", "9", repeat="wires"), q("2023a", "2", chapter="1"),
        ]))
        self.assertEqual(len(reps), 1)
        r = reps[0]
        self.assertEqual((r["key"], r["chapter"], r["count"]), ("wires", "4", 3))
        papers = [next(x for x in qs if x["id"] == i)["paper"] for i in r["questions"]]
        self.assertEqual(papers, ["2024a", "2023a", "2020a"])

    def test_count_is_papers_not_questions(self):
        _, _, reps = self.load(pyq(P, [
            q("2024a", "1", repeat="k"), q("2024a", "2", repeat="k"), q("2023a", "1", repeat="k")]))
        self.assertEqual(reps[0]["count"], 2)
        self.assertEqual(len(reps[0]["questions"]), 3)

    def test_sample_folder_gets_its_own_ids(self):
        (bc.CONTENT / "sqp").mkdir()
        (bc.CONTENT / "sqp" / "physics.json").write_text(json.dumps(pyq(P, [q("2024a", "1")])), encoding="utf-8")
        _, qs, _ = bc.load_pyq("physics", CHAPTERS, "sqp")
        self.assertEqual(qs[0]["id"], "physics-s1")

    def test_same_paper_twice_is_not_a_repeat(self):
        _, qs, reps = self.load(pyq(P, [q("2024a", "3", repeat="k"), q("2024a", "4", repeat="k")]))
        self.assertEqual(reps, [])
        self.assertTrue(all(x["repeat"] is None for x in qs))

    def test_groups_sorted_by_count(self):
        _, _, reps = self.load(pyq(P, [
            q("2024a", "1", repeat="two"), q("2023a", "1", repeat="two"),
            q("2024a", "2", repeat="three"), q("2023a", "2", repeat="three"), q("2020a", "2", repeat="three"),
        ]))
        self.assertEqual([r["key"] for r in reps], ["three", "two"])

    def test_unknown_chapter_rejected(self):
        with self.assertRaises(bc.ContentError):
            self.load(pyq(P, [q("2024a", "1", chapter="99")]))

    def test_unknown_paper_rejected(self):
        with self.assertRaises(bc.ContentError):
            self.load(pyq(P, [q("1999x", "1")]))

    def test_repeat_across_chapters_rejected(self):
        with self.assertRaises(bc.ContentError):
            self.load(pyq(P, [q("2024a", "1", chapter="1", repeat="k"), q("2023a", "1", chapter="2", repeat="k")]))


class RealDataTest(unittest.TestCase):
    def test_every_subject_builds(self):
        data = json.loads((bc.SKILL / "data" / "syllabus.json").read_text(encoding="utf-8"))
        for sid, s in data["subjects"].items():
            subj = bc.build_subject(sid, s, data)
            self.assertTrue(subj["units"], sid)
            self.assertEqual(set(subj["sample"]), {"papers", "questions", "repeats"})
        self.assertEqual(bc.LANG_CODES["hindi-core"], "hi")


if __name__ == "__main__":
    unittest.main()
