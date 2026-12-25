package com.cbse12.guide.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cbse12.guide.data.BankQuestion
import com.cbse12.guide.data.Paper
import com.cbse12.guide.data.PastItem
import com.cbse12.guide.data.PastPapers
import com.cbse12.guide.data.PastQuestion
import com.cbse12.guide.data.RepeatView

@Composable
fun Tag(text: String, highlight: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (highlight) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (highlight) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

@Composable
fun Note(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun Answer(text: String, s: Strings) {
    var open by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { open = !open }, modifier = Modifier.padding(top = 2.dp)) {
        Text(if (open) s.hideAnswer else s.showAnswer)
    }
    if (open) {
        HorizontalDivider()
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
    }
}

/** A practice question from the skill's bank, answer hidden until tapped. */
@Composable
fun BankCard(q: BankQuestion, s: Strings, chapterName: String? = null) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag(s.marks(q.marks))
                Tag(q.type)
            }
            if (chapterName != null) Note(chapterName)
            Text(q.q, style = MaterialTheme.typography.bodyLarge)
            Answer(q.a, s)
        }
    }
}

/** A real past-paper question; a repeated one is highlighted with every paper it came in. */
@Composable
fun PastCard(item: PastItem, s: Strings, kind: PaperKind, chapterName: String? = null) {
    val q = item.question
    Card(
        Modifier.fillMaxWidth(),
        border = if (item.isRepeated) BorderStroke(2.dp, MaterialTheme.colorScheme.error) else null,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag(s.marks(q.marks))
                if (item.isRepeated) Tag(s.timesLabel(kind, item.timesAsked), highlight = true)
            }
            Text(PastPapers.reference(q, item.paper), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            if (chapterName != null) Note(chapterName)
            Text(q.topic, style = MaterialTheme.typography.titleSmall)
            if (q.question.isNotBlank()) Text(q.question, style = MaterialTheme.typography.bodyLarge)
            if (item.isRepeated) Occurrences(item.occurrences, s.occurrencesTitle(kind))
            if (q.solution.isNotBlank()) Answer(q.solution, s)
        }
    }
}

@Composable
private fun Occurrences(list: List<Pair<PastQuestion, Paper?>>, title: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        list.forEach { (q, p) -> Text("• " + PastPapers.reference(q, p), style = MaterialTheme.typography.bodySmall) }
    }
}

/** One repeated question in a chapter: the topic, how often, every paper and number, and a solution. */
@Composable
fun RepeatCard(view: RepeatView, s: Strings, kind: PaperKind) {
    val first = view.occurrences.firstOrNull()?.first
    Card(
        Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag(s.timesLabel(kind, view.group.count), highlight = true)
                if (first != null) Tag(s.marks(first.marks))
            }
            Text(view.group.topic, style = MaterialTheme.typography.titleMedium)
            first?.question?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            Occurrences(view.occurrences, s.occurrencesTitle(kind))
            val solution = view.occurrences.map { it.first.solution }.firstOrNull { it.isNotBlank() }
            if (solution != null) Answer(solution, s)
        }
    }
}

@Composable
fun FilterChipRow(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(labels.size) { i ->
            FilterChip(
                selected = i == selected,
                onClick = { onSelect(i) },
                label = { Text(labels[i], maxLines = 1) },
            )
        }
    }
}

@Composable
fun EmptyNote(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
    )
}
