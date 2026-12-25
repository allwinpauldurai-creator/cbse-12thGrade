package com.cbse12.guide.data

/** One paper question with its paper, and every other question in its repeat group. */
data class PastItem(
    val question: PastQuestion,
    val paper: Paper?,
    /** The whole repeat group including this question, newest first; empty if never repeated. */
    val occurrences: List<Pair<PastQuestion, Paper?>>,
) {
    /** In how many different papers this question (or its repeat) came. */
    val timesAsked: Int get() = occurrences.map { it.first.paper }.distinct().size.coerceAtLeast(1)
    val isRepeated: Boolean get() = timesAsked > 1
}

/** A repeat group shown once, with every paper and question number it came in. */
data class RepeatView(val group: RepeatGroup, val occurrences: List<Pair<PastQuestion, Paper?>>)

/** What a chapter shows for one kind of paper: repeated questions first, then the rest. */
data class ChapterPast(val repeated: List<RepeatView>, val others: List<PastItem>) {
    val size: Int get() = repeated.sumOf { it.occurrences.size } + others.size
    val isEmpty: Boolean get() = repeated.isEmpty() && others.isEmpty()
}

object PastPapers {

    private fun occurrences(set: PaperSet, group: RepeatGroup?): List<Pair<PastQuestion, Paper?>> {
        if (group == null) return emptyList()
        val byId = set.questions.associateBy { it.id }
        return group.questions.mapNotNull { byId[it] }.map { it to set.paper(it.paper) }
    }

    /** All questions of a paper set (optionally one chapter / mark value), newest paper first. */
    fun items(set: PaperSet, chapter: String? = null, marks: Int? = null): List<PastItem> {
        val groups = set.repeats.associateBy { it.key }
        return set.questions
            .filter { chapter == null || it.chapter == chapter }
            .filter { marks == null || it.marks == marks }
            .map { q -> PastItem(q, set.paper(q.paper), occurrences(set, q.repeat?.let(groups::get))) }
            .sortedWith(compareByDescending<PastItem> { it.paper?.year ?: 0 }
                .thenBy { it.question.paper }
                .thenBy { it.question.qno.filter(Char::isDigit).toIntOrNull() ?: Int.MAX_VALUE })
    }

    fun forChapter(set: PaperSet, chapter: String): ChapterPast {
        val repeated = set.repeats.filter { it.chapter == chapter }
            .map { RepeatView(it, occurrences(set, it)) }
        val inGroups = repeated.flatMap { it.group.questions }.toSet()
        val others = items(set, chapter).filter { it.question.id !in inGroups }
        return ChapterPast(repeated, others)
    }

    fun repeatCount(set: PaperSet, chapter: String): Int = set.repeats.count { it.chapter == chapter }

    /** "2024 Board, Set 55/1/1 · Q17" */
    fun reference(q: PastQuestion, paper: Paper?): String = "${paper?.label ?: q.paper} · Q${q.qno}"
}
