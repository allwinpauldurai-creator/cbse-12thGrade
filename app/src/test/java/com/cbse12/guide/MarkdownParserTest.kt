package com.cbse12.guide

import com.cbse12.guide.ui.Block
import com.cbse12.guide.ui.MarkdownParser
import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownParserTest {

    @Test fun parsesTheGuideSubset() {
        val blocks = MarkdownParser.parse(
            """
            ## Key ideas
            Charge is quantised
            and conserved.

            - Coulomb's law
              continues here
              - nested point
            > Exam tip: units
            > carry marks.
            """.trimIndent()
        )
        assertEquals(
            listOf(
                Block.Heading(2, "Key ideas"),
                Block.Paragraph("Charge is quantised and conserved."),
                Block.Bullet("Coulomb's law continues here", 0),
                Block.Bullet("nested point", 1),
                Block.Tip("Exam tip: units\ncarry marks."),
            ),
            blocks,
        )
    }

    @Test fun numberedStepsKeepTheirNumbers() {
        val blocks = MarkdownParser.parse(
            """
            - **Steps:**
              1. Set objectives.
              2. Develop premises
                 and assumptions.
            """.trimIndent()
        )
        assertEquals(
            listOf(
                Block.Bullet("**Steps:**", 0),
                Block.Bullet("Set objectives.", 1, "1."),
                Block.Bullet("Develop premises and assumptions.", 1, "2."),
            ),
            blocks,
        )
    }

    @Test fun boldBecomesPlainTextWithSpans() {
        val s = MarkdownParser.inline("Use **F = qE** here, not **this")
        assertEquals("Use F = qE here, not **this", s.text)
        assertEquals(1, s.spanStyles.size)
    }
}
