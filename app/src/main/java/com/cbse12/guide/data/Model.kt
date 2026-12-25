package com.cbse12.guide.data

import kotlinx.serialization.Serializable

/** assets/content/index.json, written by tools/build_content.py. */
@Serializable
data class ContentIndex(val session: String, val subjects: List<SubjectSummary>)

@Serializable
data class SubjectSummary(
    val id: String,
    val code: String,
    val title: String,
    val language: String,
    val chapters: Int,
    val guides: Int,
    val bank: Int,
    val pyq: Int,
    val sample: Int = 0,
)

/** assets/content/subjects/<id>.json. */
@Serializable
data class Subject(
    val id: String,
    val code: String,
    val title: String,
    val language: String,
    val maxMarks: Int? = null,
    val minutes: Int? = null,
    val notes: List<String> = emptyList(),
    val notExamined: List<String> = emptyList(),
    val syllabusUrl: String? = null,
    val samplePaperUrl: String? = null,
    val units: List<SyllabusUnit>,
    val guides: Map<String, String> = emptyMap(),
    val bank: List<BankQuestion> = emptyList(),
    /** Real board-exam questions (content/pyq). */
    val board: PaperSet = PaperSet(),
    /** Topics of CBSE sample-paper questions (content/sqp). */
    val sample: PaperSet = PaperSet(),
) {
    val chapters: List<Chapter> get() = units.flatMap { it.chapters }

    fun chapter(id: String): Chapter? = chapters.firstOrNull { it.id == id }
}

/** Papers of one kind, their questions, and the questions that came in more than one paper. */
@Serializable
data class PaperSet(
    val papers: List<Paper> = emptyList(),
    val questions: List<PastQuestion> = emptyList(),
    val repeats: List<RepeatGroup> = emptyList(),
) {
    fun paper(id: String): Paper? = papers.firstOrNull { it.id == id }
}

@Serializable
data class SyllabusUnit(val name: String, val marks: Int? = null, val chapters: List<Chapter>)

@Serializable
data class Chapter(val id: String, val name: String, val note: String? = null)

/** An original practice question from the skill's bank. Not from a board paper. */
@Serializable
data class BankQuestion(
    val id: String,
    val chapter: String,
    val marks: Int,
    val type: String,
    val q: String,
    val a: String,
)

@Serializable
data class Paper(val id: String, val year: Int, val label: String, val url: String? = null, val file: String? = null)

/** A paper question, referred to by paper and question number; text and solution are optional. */
@Serializable
data class PastQuestion(
    val id: String,
    val paper: String,
    val qno: String,
    val chapter: String,
    val marks: Int,
    val type: String = "",
    val topic: String,
    val question: String = "",
    val solution: String = "",
    val repeat: String? = null,
)

/** Questions from different papers that ask the same thing, newest first. [count] is the number of papers. */
@Serializable
data class RepeatGroup(
    val key: String,
    val chapter: String,
    val topic: String,
    val count: Int,
    val questions: List<String>,
)
