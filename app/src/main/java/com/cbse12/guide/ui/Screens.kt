@file:OptIn(ExperimentalMaterial3Api::class)

package com.cbse12.guide.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cbse12.guide.data.ChapterPast
import com.cbse12.guide.data.ContentIndex
import com.cbse12.guide.data.PastPapers
import com.cbse12.guide.data.Subject

@Composable
private fun Screen(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    if (onBack != null) IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        content = content,
    )
}

@Composable
fun Loading() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
    }
}

// ------------------------------------------------------------------ home

@Composable
fun HomeScreen(index: ContentIndex, studied: Set<String>, onSubject: (String) -> Unit) {
    Screen("CBSE Class 12", "Board exam guide · session ${index.session}") { pad ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp, pad.calculateTopPadding() + 8.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(index.subjects, key = { it.id }) { s ->
                val done = studied.count { it.startsWith("${s.id}/") }
                Card(Modifier.fillMaxWidth().clickable { onSubject(s.id) }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Note(s.code)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag("${s.chapters} " + if (s.language == "hi") "भाग" else "chapters")
                            if (s.guides > 0) Tag("${s.guides} guides")
                            if (s.pyq > 0) Tag("${s.pyq} board Qs")
                            if (s.sample > 0) Tag("${s.sample} sample-paper Qs")
                            Tag("${s.bank} practice")
                        }
                        if (done > 0) {
                            LinearProgressIndicator(progress = { done.toFloat() / s.chapters }, modifier = Modifier.fillMaxWidth())
                            Note("$done of ${s.chapters} studied")
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ subject

@Composable
fun SubjectScreen(
    subject: Subject,
    studied: Set<String>,
    onChapter: (String) -> Unit,
    onBank: () -> Unit,
    onBack: () -> Unit,
) {
    val s = Strings.forLanguage(subject.language)
    val header = listOfNotNull(subject.maxMarks?.let { s.marks(it) }, subject.minutes?.let { "$it min" }).joinToString(" · ")
    Screen(subject.title, "${subject.code} · $header", onBack) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp, pad.calculateTopPadding() + 8.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedButton(onClick = onBank, modifier = Modifier.fillMaxWidth()) {
                    Text("${s.questionBank}: ${s.papers} · ${s.practice}")
                }
            }
            if (subject.notes.isNotEmpty() || subject.notExamined.isNotEmpty()) item { ExamNotes(subject, s) }
            subject.units.forEach { unit ->
                item(key = "u-${unit.name}") {
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(unit.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f))
                        unit.marks?.let { Tag(s.marks(it)) }
                    }
                }
                items(unit.chapters, key = { "c-${it.id}" }) { ch ->
                    val done = "${subject.id}/${ch.id}" in studied
                    val repeats = PastPapers.repeatCount(subject.board, ch.id)
                    val recurring = PastPapers.repeatCount(subject.sample, ch.id)
                    Card(Modifier.fillMaxWidth().clickable { onChapter(ch.id) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(chapterTitle(subject, ch.id, ch.name), style = MaterialTheme.typography.bodyLarge)
                                ch.note?.let { Note(it) }
                                if (repeats > 0 || recurring > 0) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (repeats > 0) Tag(s.repeatsBadge(repeats), highlight = true)
                                    if (recurring > 0) Tag(s.recurringBadge(recurring), highlight = true)
                                }
                            }
                            if (done) Icon(Icons.Filled.CheckCircle, contentDescription = s.studied,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

/** "1. Electric Charges and Fields" for numbered chapters; language-subject sections keep their name. */
fun chapterTitle(subject: Subject, id: String, name: String) = if (id.all(Char::isDigit)) "$id. $name" else name

@Composable
private fun ExamNotes(subject: Subject, s: Strings) {
    var open by rememberSaveable { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
        Column(Modifier.fillMaxWidth().clickable { open = !open }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text((if (open) "▾ " else "▸ ") + s.examNotes, style = MaterialTheme.typography.titleSmall)
            if (open) {
                subject.notes.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                if (subject.notExamined.isNotEmpty()) {
                    Text(s.notInExam, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    subject.notExamined.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ chapter

@Composable
fun ChapterScreen(
    subject: Subject,
    chapterId: String,
    studied: Boolean,
    onStudied: (Boolean) -> Unit,
    onOpenChapter: (String) -> Unit,
    onBack: () -> Unit,
) {
    val s = Strings.forLanguage(subject.language)
    val chapters = subject.chapters
    val pos = chapters.indexOfFirst { it.id == chapterId }
    val chapter = chapters.getOrNull(pos) ?: return
    val board = PastPapers.forChapter(subject.board, chapterId)
    val sample = PastPapers.forChapter(subject.sample, chapterId)
    val bank = subject.bank.filter { it.chapter == chapterId }
    val paperCount = board.size + sample.size
    val repeatedCount = board.repeated.size + sample.repeated.size
    var tab by rememberSaveable(chapterId) { mutableIntStateOf(0) }

    Screen(chapterTitle(subject, chapter.id, chapter.name), subject.title, onBack) { pad ->
        Column(Modifier.padding(top = pad.calculateTopPadding()).fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf(s.guide, "${s.practice} (${bank.size})", "${s.papers} ($paperCount)").forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label, maxLines = 1) })
                }
            }
            when (tab) {
                0 -> Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                    if (repeatedCount > 0) {
                        Card(Modifier.fillMaxWidth().clickable { tab = 2 },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            val label = listOfNotNull(
                                board.repeated.size.takeIf { it > 0 }?.let(s.repeatsBadge),
                                sample.repeated.size.takeIf { it > 0 }?.let(s.recurringBadge),
                            ).joinToString(" · ")
                            Text("$label → ${s.papers}",
                                modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    chapter.note?.let { Note(it); Spacer(Modifier.height(8.dp)) }
                    val guide = subject.guides[chapterId]
                    if (guide != null) MarkdownText(guide) else EmptyNote(s.noGuide)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onStudied(!studied) }) {
                        Checkbox(checked = studied, onCheckedChange = onStudied)
                        Text(s.markStudied)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        chapters.getOrNull(pos - 1)?.let { TextButton(onClick = { onOpenChapter(it.id) }) { Text("← ${it.name}", maxLines = 1) } }
                            ?: Spacer(Modifier)
                        chapters.getOrNull(pos + 1)?.let { TextButton(onClick = { onOpenChapter(it.id) }) { Text("${it.name} →", maxLines = 1) } }
                    }
                }
                1 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Note(s.practiceDisclaimer) }
                    if (bank.isEmpty()) item { EmptyNote(s.noPractice) }
                    items(bank, key = { it.id }) { BankCard(it, s) }
                }
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Sections with something in them first; board papers before sample papers.
                    val sections = listOf(PaperKind.BOARD to board, PaperKind.SAMPLE to sample)
                        .sortedBy { it.second.isEmpty }
                    sections.forEach { (kind, past) -> paperSection(kind, past, s) }
                }
            }
        }
    }
}

/** One kind of paper in a chapter: heading, note, repeated topics highlighted, then the rest. */
private fun LazyListScope.paperSection(kind: PaperKind, past: ChapterPast, s: Strings) {
    item(key = "h-$kind") {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(s.kindTitle(kind), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Note(s.disclaimer(kind))
        }
    }
    if (past.isEmpty) {
        item(key = "e-$kind") { EmptyNote(s.emptyFor(kind)) }
        return
    }
    if (past.repeated.isNotEmpty()) {
        item(key = "rh-$kind") {
            Column {
                Text(s.repeatedTitle(kind), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Note(s.repeatedHintFor(kind))
            }
        }
        items(past.repeated, key = { "r-$kind-" + it.group.key }) { RepeatCard(it, s, kind) }
    }
    if (past.others.isNotEmpty()) {
        if (past.repeated.isNotEmpty()) item(key = "oh-$kind") {
            Text(s.othersTitle(kind), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        items(past.others, key = { "o-$kind-" + it.question.id }) { PastCard(it, s, kind) }
    }
}

// ------------------------------------------------------------------ question bank

@Composable
fun BankScreen(subject: Subject, onBack: () -> Unit) {
    val s = Strings.forLanguage(subject.language)
    // Tabs: board papers, sample papers, practice. Open on the first one with something in it.
    val counts = listOf(subject.board.questions.size, subject.sample.questions.size, subject.bank.size)
    var tab by rememberSaveable { mutableIntStateOf(counts.indexOfFirst { it > 0 }.coerceAtLeast(0)) }
    var chapterIdx by rememberSaveable { mutableIntStateOf(0) }
    var marksIdx by rememberSaveable { mutableIntStateOf(0) }
    var repeatedOnly by rememberSaveable { mutableStateOf(false) }

    val chapters = subject.chapters
    val chapter = chapters.getOrNull(chapterIdx - 1)?.id
    val set = when (tab) { 0 -> subject.board; 1 -> subject.sample; else -> null }
    val kind = if (tab == 0) PaperKind.BOARD else PaperKind.SAMPLE
    val markValues = (set?.questions?.map { it.marks } ?: subject.bank.map { it.marks }).distinct().sorted()
    val marks = markValues.getOrNull(marksIdx - 1)
    val names = chapters.associate { it.id to chapterTitle(subject, it.id, it.name) }

    Screen(s.questionBank, subject.title, onBack) { pad ->
        Column(Modifier.padding(top = pad.calculateTopPadding()).fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf(s.boardPapers, s.samplePapers, s.practice).forEachIndexed { i, label ->
                    Tab(selected = tab == i, onClick = { tab = i; marksIdx = 0; repeatedOnly = false },
                        text = { Text("$label (${counts[i]})", maxLines = 2) })
                }
            }
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipRow(listOf(s.allChapters) + chapters.map { names.getValue(it.id) }, chapterIdx) { chapterIdx = it }
                FilterChipRow(listOf(s.allMarks) + markValues.map { s.marks(it) }, marksIdx.coerceAtMost(markValues.size)) { marksIdx = it }
                if (set != null && set.repeats.isNotEmpty()) {
                    FilterChipRow(listOf(s.repeatedTitle(kind)), if (repeatedOnly) 0 else -1) { repeatedOnly = !repeatedOnly }
                }
            }
            if (set != null) {
                val list = PastPapers.items(set, chapter, marks).filter { !repeatedOnly || it.isRepeated }
                LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Note(s.disclaimer(kind)) }
                    if (list.isEmpty()) item { EmptyNote(s.emptyFor(kind)) }
                    items(list, key = { it.question.id }) { PastCard(it, s, kind, names[it.question.chapter]) }
                }
            } else {
                val list = subject.bank.filter { (chapter == null || it.chapter == chapter) && (marks == null || it.marks == marks) }
                LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Note(s.practiceDisclaimer) }
                    if (list.isEmpty()) item { EmptyNote(s.noPractice) }
                    items(list, key = { it.id }) { BankCard(it, s, names[it.chapter]) }
                }
            }
        }
    }
}
