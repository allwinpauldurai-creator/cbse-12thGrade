package com.cbse12.guide

import com.cbse12.guide.data.Chapter
import com.cbse12.guide.data.Paper
import com.cbse12.guide.data.PastPapers
import com.cbse12.guide.data.PastQuestion
import com.cbse12.guide.data.RepeatGroup
import com.cbse12.guide.data.Subject
import com.cbse12.guide.data.SyllabusUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PastPapersTest {

    private fun q(id: String, paper: String, qno: String, chapter: String = "4", repeat: String? = null) =
        PastQuestion(id = id, paper = paper, qno = qno, chapter = chapter, marks = 3, topic = "t-$id", repeat = repeat)

    private val subject = Subject(
        id = "physics", code = "042", title = "Physics", language = "en",
        units = listOf(SyllabusUnit("U", 10, listOf(Chapter("1", "One"), Chapter("4", "Four")))),
        papers = listOf(Paper("p24", 2024, "2024 Set 1"), Paper("p23", 2023, "2023 Set 1"), Paper("p20", 2020, "2020 Set 1")),
        pyq = listOf(
            q("a", "p20", "5", repeat = "wires"),
            q("b", "p24", "17", repeat = "wires"),
            q("c", "p23", "10"),
            q("d", "p23", "2"),
            q("e", "p24", "3", chapter = "1"),
        ),
        repeats = listOf(RepeatGroup("wires", "4", "Force between wires", 2, listOf("b", "a"))),
    )

    @Test fun chapterPutsRepeatsFirstAndKeepsTheRestSeparate() {
        val past = PastPapers.forChapter(subject, "4")
        assertEquals(1, past.repeated.size)
        assertEquals(listOf("p24", "p20"), past.repeated[0].occurrences.map { it.second!!.id })
        assertEquals(listOf("d", "c"), past.others.map { it.question.id }) // same paper: by question number
    }

    @Test fun itemsKnowEveryPaperTheyCameIn() {
        val items = PastPapers.items(subject)
        val b = items.first { it.question.id == "b" }
        assertTrue(b.isRepeated)
        assertEquals(2, b.timesAsked)
        assertFalse(items.first { it.question.id == "c" }.isRepeated)
        assertEquals("p24", items.first().question.paper) // newest paper first
    }

    @Test fun filtersByChapterAndMarks() {
        assertEquals(listOf("e"), PastPapers.items(subject, chapter = "1").map { it.question.id })
        assertTrue(PastPapers.items(subject, marks = 5).isEmpty())
    }

    @Test fun referenceNamesPaperAndQuestion() {
        val q = subject.pyq.first { it.id == "b" }
        assertEquals("2024 Set 1 · Q17", PastPapers.reference(q, subject.paper(q.paper)))
        assertEquals(1, PastPapers.repeatCount(subject, "4"))
        assertEquals(0, PastPapers.repeatCount(subject, "1"))
    }
}
