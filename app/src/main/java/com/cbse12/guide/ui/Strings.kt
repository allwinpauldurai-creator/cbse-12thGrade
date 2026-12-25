package com.cbse12.guide.ui

/** Which kind of paper a question came from. */
enum class PaperKind { BOARD, SAMPLE }

/**
 * Screen labels. Subjects are taught in English, except language subjects, which use their own
 * language (Hindi Core in Hindi). Pick the set with [forLanguage].
 */
data class Strings(
    val guide: String,
    val practice: String,
    val pastPapers: String,
    val questionBank: String,
    val showAnswer: String,
    val hideAnswer: String,
    val marks: (Int) -> String,
    val askedTimes: (Int) -> String,
    val repeatedHeading: String,
    val repeatedHint: String,
    val otherPast: String,
    val markStudied: String,
    val studied: String,
    val noGuide: String,
    val noPractice: String,
    val noPast: String,
    val practiceDisclaimer: String,
    val pastDisclaimer: String,
    val allChapters: String,
    val allMarks: String,
    val notInExam: String,
    val examNotes: String,
    val chapters: String,
    val repeatsBadge: (Int) -> String,
    val askedIn: String,
    val papers: String,
    val boardPapers: String,
    val samplePapers: String,
    val inSamplePapers: (Int) -> String,
    val sampleRepeatedHeading: String,
    val sampleRepeatedHint: String,
    val otherSample: String,
    val noSample: String,
    val sampleDisclaimer: String,
    val recurringBadge: (Int) -> String,
    val seenIn: String,
) {
    fun timesLabel(kind: PaperKind, n: Int) = if (kind == PaperKind.BOARD) askedTimes(n) else inSamplePapers(n)
    fun repeatedTitle(kind: PaperKind) = if (kind == PaperKind.BOARD) repeatedHeading else sampleRepeatedHeading
    fun repeatedHintFor(kind: PaperKind) = if (kind == PaperKind.BOARD) repeatedHint else sampleRepeatedHint
    fun othersTitle(kind: PaperKind) = if (kind == PaperKind.BOARD) otherPast else otherSample
    fun disclaimer(kind: PaperKind) = if (kind == PaperKind.BOARD) pastDisclaimer else sampleDisclaimer
    fun emptyFor(kind: PaperKind) = if (kind == PaperKind.BOARD) noPast else noSample
    fun kindTitle(kind: PaperKind) = if (kind == PaperKind.BOARD) boardPapers else samplePapers
    fun occurrencesTitle(kind: PaperKind) = if (kind == PaperKind.BOARD) askedIn else seenIn

    companion object {
        val English = Strings(
            guide = "Guide",
            practice = "Practice",
            pastPapers = "Past papers",
            questionBank = "Question bank",
            showAnswer = "Show answer",
            hideAnswer = "Hide answer",
            marks = { if (it == 1) "1 mark" else "$it marks" },
            askedTimes = { "Asked $it times" },
            repeatedHeading = "Repeated in board papers",
            repeatedHint = "These came in more than one paper. Revise them first.",
            otherPast = "Other past questions",
            markStudied = "Mark chapter as studied",
            studied = "Studied",
            noGuide = "The guide for this chapter is not written yet. Use the practice questions for now.",
            noPractice = "No practice questions for this chapter yet.",
            noPast = "No past-paper questions added for this chapter yet.",
            practiceDisclaimer = "Original practice questions written on board-exam patterns. They are not taken from board papers.",
            pastDisclaimer = "Questions from real CBSE papers, referred to by paper and question number. Solutions are in our own words.",
            allChapters = "All chapters",
            allMarks = "All marks",
            notInExam = "Not in your board exam",
            examNotes = "Exam notes",
            chapters = "Chapters",
            repeatsBadge = { if (it == 1) "1 repeated question" else "$it repeated questions" },
            askedIn = "Asked in",
            papers = "Papers",
            boardPapers = "Board papers",
            samplePapers = "CBSE sample papers",
            inSamplePapers = { "In $it sample papers" },
            sampleRepeatedHeading = "Topics CBSE sets again and again",
            sampleRepeatedHint = "Each of these topics came in more than one official CBSE sample paper. Revise them first.",
            otherSample = "Other sample-paper topics",
            noSample = "No sample-paper topics mapped to this chapter yet.",
            sampleDisclaimer = "Topics of questions in CBSE's official sample papers, in our own words. Open that sample paper to read the full question and its marking scheme. These are not board-exam questions.",
            recurringBadge = { if (it == 1) "1 recurring topic" else "$it recurring topics" },
            seenIn = "Came in",
        )

        val Hindi = Strings(
            guide = "अध्ययन",
            practice = "अभ्यास",
            pastPapers = "पिछले प्रश्न-पत्र",
            questionBank = "प्रश्न-बैंक",
            showAnswer = "उत्तर देखें",
            hideAnswer = "उत्तर छिपाएँ",
            marks = { "$it अंक" },
            askedTimes = { "$it बार पूछा गया" },
            repeatedHeading = "बोर्ड परीक्षा में दोहराए गए प्रश्न",
            repeatedHint = "ये एक से अधिक प्रश्न-पत्रों में आए हैं। इन्हें पहले दोहराएँ।",
            otherPast = "अन्य पिछले प्रश्न",
            markStudied = "यह पाठ पढ़ लिया",
            studied = "पढ़ लिया",
            noGuide = "इस भाग की अध्ययन-सामग्री अभी लिखी नहीं गई है। तब तक अभ्यास प्रश्न देखें।",
            noPractice = "इस भाग के अभ्यास प्रश्न अभी नहीं हैं।",
            noPast = "इस भाग के पिछले वर्षों के प्रश्न अभी जोड़े नहीं गए हैं।",
            practiceDisclaimer = "बोर्ड के प्रश्नों की शैली पर लिखे मौलिक अभ्यास प्रश्न। ये बोर्ड प्रश्न-पत्रों से नहीं लिए गए हैं।",
            pastDisclaimer = "सीबीएसई के वास्तविक प्रश्न-पत्रों के प्रश्न, प्रश्न-पत्र और प्रश्न-संख्या सहित। उत्तर हमारे अपने शब्दों में हैं।",
            allChapters = "सभी भाग",
            allMarks = "सभी अंक",
            notInExam = "बोर्ड परीक्षा में नहीं",
            examNotes = "परीक्षा संबंधी सूचना",
            chapters = "भाग",
            repeatsBadge = { "$it दोहराए गए प्रश्न" },
            askedIn = "किसमें पूछा गया",
            papers = "प्रश्न-पत्र",
            boardPapers = "बोर्ड प्रश्न-पत्र",
            samplePapers = "सीबीएसई प्रतिदर्श प्रश्न-पत्र",
            inSamplePapers = { "$it प्रतिदर्श प्रश्न-पत्रों में" },
            sampleRepeatedHeading = "बार-बार आने वाले विषय",
            sampleRepeatedHint = "ये विषय सीबीएसई के एक से अधिक प्रतिदर्श प्रश्न-पत्रों में आए हैं। इन्हें पहले दोहराएँ।",
            otherSample = "प्रतिदर्श प्रश्न-पत्रों के अन्य विषय",
            noSample = "इस भाग के लिए प्रतिदर्श प्रश्न-पत्रों के विषय अभी नहीं जोड़े गए हैं।",
            sampleDisclaimer = "सीबीएसई के आधिकारिक प्रतिदर्श प्रश्न-पत्रों के प्रश्नों के विषय, हमारे अपने शब्दों में। पूरा प्रश्न और अंक-योजना उसी प्रश्न-पत्र में देखें। ये बोर्ड परीक्षा के प्रश्न नहीं हैं।",
            recurringBadge = { "$it बार-बार आने वाले विषय" },
            seenIn = "किसमें आया",
        )

        fun forLanguage(language: String): Strings = if (language == "hi") Hindi else English
    }
}
