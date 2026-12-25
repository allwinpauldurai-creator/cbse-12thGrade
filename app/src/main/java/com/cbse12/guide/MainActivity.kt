package com.cbse12.guide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cbse12.guide.data.ContentIndex
import com.cbse12.guide.data.ContentRepository
import com.cbse12.guide.data.Progress
import com.cbse12.guide.data.Subject
import com.cbse12.guide.ui.BankScreen
import com.cbse12.guide.ui.ChapterScreen
import com.cbse12.guide.ui.HomeScreen
import com.cbse12.guide.ui.Loading
import com.cbse12.guide.ui.SubjectScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App() } }
    }
}

private val Navy = Color(0xFF1E4E8C)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFFA8C8FF))
    else lightColorScheme(primary = Navy, secondaryContainer = Color(0xFFDCE6F7))
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
private fun App() {
    val context = LocalContext.current.applicationContext
    val repo = remember { ContentRepository(context) }
    val progress = remember { Progress(context) }
    val studied by progress.studied.collectAsState()
    val nav = rememberNavController()
    val subjectArg = navArgument("sid") { type = NavType.StringType }

    @Composable
    fun WithSubject(sid: String, body: @Composable (Subject) -> Unit) {
        val subject by produceState<Subject?>(null, sid) { value = repo.subject(sid) }
        subject?.let { body(it) } ?: Loading()
    }

    NavHost(nav, startDestination = "home") {
        composable("home") {
            val index by produceState<ContentIndex?>(null) { value = repo.index() }
            index?.let { HomeScreen(it, studied) { sid -> nav.navigate("subject/$sid") } } ?: Loading()
        }
        composable("subject/{sid}", listOf(subjectArg)) { entry ->
            WithSubject(entry.arguments!!.getString("sid")!!) { subject ->
                SubjectScreen(
                    subject, studied,
                    onChapter = { nav.navigate("chapter/${subject.id}/$it") },
                    onBank = { nav.navigate("bank/${subject.id}") },
                    onBack = { nav.popBackStack() },
                )
            }
        }
        composable("chapter/{sid}/{cid}", listOf(subjectArg, navArgument("cid") { type = NavType.StringType })) { entry ->
            val cid = entry.arguments!!.getString("cid")!!
            WithSubject(entry.arguments!!.getString("sid")!!) { subject ->
                ChapterScreen(
                    subject, cid,
                    studied = "${subject.id}/$cid" in studied,
                    onStudied = { progress.setStudied(subject.id, cid, it) },
                    onOpenChapter = { next ->
                        nav.navigate("chapter/${subject.id}/$next") {
                            popUpTo("chapter/{sid}/{cid}") { inclusive = true }
                        }
                    },
                    onBack = { nav.popBackStack() },
                )
            }
        }
        composable("bank/{sid}", listOf(subjectArg)) { entry ->
            WithSubject(entry.arguments!!.getString("sid")!!) { subject ->
                BankScreen(subject, onBack = { nav.popBackStack() })
            }
        }
    }
}
