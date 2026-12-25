package com.cbse12.guide.data

/** One past-paper question with its paper, and every other paper that asked the same thing. */
data class PastItem(
    val question: PastQuestion,
    val paper: Paper?,
    /** The whole repeat group including this question, newest first; empty if never repeated. */
    val occurrences: List<Pair<PastQuestion, Paper?>>,
) {
    val timesAsked: Int get() = occurrences.size.coerceAtLeast(1)
    val isRepeated: Boolean get() = occurrences.size > 1
}

/** A repeat group shown once, with every paper and question number it came in. */
data class RepeatView(val group: RepeatGroup, val occurrences: List<Pair<PastQuestion, Paper?>>)

/** What a chapter's "Past papers" tab shows: repeated questions first, then the rest. */
data class ChapterPast(val repeated: List<RepeatView>, val others: List<PastItem>)

object PastPapers {

    private fun occurrences(subject: Subject, group: RepeatGroup?): List<Pair<PastQuestion, Paper?>> {
        if (group == null) return emptyList()
        val byId = subject.pyq.associateBy { it.id }
        return group.questions.mapNotNull { byId[it] }.map { it to subject.paper(it.paper) }
    }

    /** All past questions of a subject (optionally one chapter / mark value), newest paper first. */
    fun items(subject: Subject, chapter: String? = null, marks: Int? = null): List<PastItem> {
        val groups = subject.repeats.associateBy { it.key }
        return subject.pyq
            .filter { chapter == null || it.chapter == chapter }
            .filter { marks == null || it.marks == marks }
            .map { q -> PastItem(q, subject.paper(q.paper), occurrences(subject, q.repeat?.let(groups::get))) }
            .sortedWith(compareByDescending<PastItem> { it.paper?.year ?: 0 }
                .thenBy { it.question.paper }
                .thenBy { it.question.qno.filter(Char::isDigit).toIntOrNull() ?: Int.MAX_VALUE })
    }

    fun forChapter(subject: Subject, chapter: String): ChapterPast {
        val repeated = subject.repeats.filter { it.chapter == chapter }
            .map { RepeatView(it, occurrences(subject, it)) }
        val inGroups = repeated.flatMap { it.group.questions }.toSet()
        val others = items(subject, chapter).filter { it.question.id !in inGroups }
        return ChapterPast(repeated, others)
    }

    fun repeatCount(subject: Subject, chapter: String): Int = subject.repeats.count { it.chapter == chapter }

    /** "2024 Board, Set 55/1/1 · Q17" */
    fun reference(q: PastQuestion, paper: Paper?): String = "${paper?.label ?: q.paper} · Q${q.qno}"
}
