package com.danilefit.app

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private val OrangeStart = Color(0xFFFF7A1A)
private val OrangeEnd = Color(0xFFD94E00)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class Exercise(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val discipline: String,
    val muscle: String,
    val equipment: String,
    val setsLabel: String,
    val repsLabel: String,
    val restLabel: String,
    val youtubeId: String,
    val descriptionFa: String,
    val tipsFa: List<String>
)

data class SetLog(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val timestamp: Long
)

data class SessionRecord(
    val id: Long,
    val title: String,
    val roundsCompleted: Int,
    val durationSec: Int,
    val rpe: Int
)

private val exercisesCatalog = listOf(
    Exercise(
        id = "ex_1",
        titleFa = "پرس سینه هالتر",
        titleEn = "Barbell Bench Press",
        discipline = "بدنسازی",
        muscle = "سینه",
        equipment = "هالتر",
        setsLabel = "۴",
        repsLabel = "۶-۱۰",
        restLabel = "۹۰-۱۲۰s",
        youtubeId = "rT7DgCr-3pg",
        descriptionFa = "تقویت قدرت فشاری بالاتنه و انتقال نیرو به مشت‌های مستقیم.",
        tipsFa = listOf("کتف‌ها را جمع و ثابت نگه دار", "آرنج را حدود ۴۵ درجه متمایل کن", "مکث کنترل‌شده روی سینه")
    ),
    Exercise(
        id = "ex_2",
        titleFa = "اسکات از جلو",
        titleEn = "Front Squat",
        discipline = "بدنسازی",
        muscle = "پا",
        equipment = "هالتر",
        setsLabel = "۴",
        repsLabel = "۶-۸",
        restLabel = "۱۲۰s",
        youtubeId = "uYjn5_2w_0g",
        descriptionFa = "توسعه توان پایین‌تنه و پایداری تنه برای ضربات پا و حرکت در رینگ.",
        tipsFa = listOf("تنه را عمودی نگه دار", "زانوها در راستای نوک پا باشند", "انفجار کنترل‌شده در صعود")
    ),
    Exercise(
        id = "ex_3",
        titleFa = "بارفیکس دست‌باز",
        titleEn = "Pull-Up",
        discipline = "بدنسازی",
        muscle = "زیربغل",
        equipment = "وزن بدن",
        setsLabel = "۴",
        repsLabel = "۶-۱۲",
        restLabel = "۹۰s",
        youtubeId = "eGo4IYlbE5g",
        descriptionFa = "تقویت عضلات پشت و ساعد برای کنترل حریف در کلینچ و حفظ گارد.",
        tipsFa = listOf("شروع حرکت از پایین کشیدن کتف‌ها", "از تاب خوردن شدید پرهیز کن")
    ),
    Exercise(
        id = "ex_4",
        titleFa = "شنا انفجاری",
        titleEn = "Explosive Push-Up",
        discipline = "بدنسازی",
        muscle = "سینه",
        equipment = "وزن بدن",
        setsLabel = "۴",
        repsLabel = "۵-۸",
        restLabel = "۷۵s",
        youtubeId = "tWj0M0eH7fY",
        descriptionFa = "افزایش نرخ تولید نیرو برای شتاب اولیه مشت‌های بوکس.",
        tipsFa = listOf("بدن را در یک خط صاف نگه دار", "فرود نرم روی کف دست")
    ),
    Exercise(
        id = "ex_5",
        titleFa = "جاب - کراس - هوک چپ",
        titleEn = "1-2-3 Boxing Combo",
        discipline = "بوکس",
        muscle = "سرشانه",
        equipment = "دستکش",
        setsLabel = "۵",
        repsLabel = "راند ۳m",
        restLabel = "۶۰s",
        youtubeId = "2d6u7n8j4mI",
        descriptionFa = "ترکیب پایه‌ای بوکس با تاکید بر چرخش لگن و بازگشت سریع دست به گارد.",
        tipsFa = listOf("چانه پایین و گارد چسبیده به گونه", "بازدم کوتاه هم‌زمان با هر ضربه")
    ),
    Exercise(
        id = "ex_6",
        titleFa = "اسلیپ چپ + بادی‌شات",
        titleEn = "Slip Left & Body Rip",
        discipline = "بوکس",
        muscle = "شکم",
        equipment = "کیسه",
        setsLabel = "۴",
        repsLabel = "راند ۳m",
        restLabel = "۶۰s",
        youtubeId = "4s5t6u7v8wX",
        descriptionFa = "دفاع زیر ضربه مستقیم و پاسخ سریع به ناحیه دنده‌ها.",
        tipsFa = listOf("حرکت از زانو باشد نه کمر", "چشم‌ها روی حریف بماند")
    ),
    Exercise(
        id = "ex_7",
        titleFa = "سوئیچ بادی‌کیک + چک",
        titleEn = "Switch Kick & Check",
        discipline = "موی‌تای",
        muscle = "پا",
        equipment = "پد",
        setsLabel = "۵",
        repsLabel = "راند ۳m",
        restLabel = "۶۰s",
        youtubeId = "9z8y7x6w5vU",
        descriptionFa = "دفاع با ساق پا و پاسخ فوری با لگد میانی موی‌تای.",
        tipsFa = listOf("لگن را کامل بچرخان", "دست مخالف را برای تعادل باز نگه دار")
    ),
    Exercise(
        id = "ex_8",
        titleFa = "کلینچ و زانو مستقیم",
        titleEn = "Clinch & Straight Knee",
        discipline = "موی‌تای",
        muscle = "شکم",
        equipment = "وزن بدن",
        setsLabel = "۳",
        repsLabel = "راند ۲m",
        restLabel = "۴۵s",
        youtubeId = "1a2b3c4d5eF",
        descriptionFa = "استقامت بالاتنه و ضربه زانو در فاصله نزدیک.",
        tipsFa = listOf("آرنج‌ها را جمع نگه دار", "لگن را به جلو پرتاب کن")
    )
)

private val comboCalls = listOf(
    "Jab, Cross",
    "Jab, Cross, Hook, Low Kick",
    "Slip Left, Body Rip, Cross",
    "Switch Body Kick",
    "Check, Cross, Rear Knee"
)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }
        setContent {
            DanileFitRoot(
                speakCombo = { text ->
                    if (ttsReady) {
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "combo")
                    }
                }
            )
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

private fun playRingBellTone() {
    Thread {
        try {
            val sampleRate = 22050
            val durationSec = 0.7
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = kotlin.math.exp(-4.5 * t)
                val wave = 0.65 * sin(2 * PI * 880.0 * t) + 0.35 * sin(2 * PI * 1320.0 * t)
                pcm[i] = (wave * env * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationSec * 1000).toLong() + 120)
            track.release()
        } catch (_: Exception) {
        }
    }.start()
}

private class AppStore(context: Context) {
    private val prefs = context.getSharedPreferences("danilefit_store", Context.MODE_PRIVATE)

    var userName by mutableStateOf(prefs.getString("name", "دانیل") ?: "دانیل")
    var heightCm by mutableStateOf(prefs.getFloat("height", 178f))
    var weightKg by mutableStateOf(prefs.getFloat("weight", 74f))
    var goal by mutableStateOf(prefs.getString("goal", "قدرت و استقامت رزمی") ?: "قدرت و استقامت رزمی")
    var themeMode by mutableStateOf(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", "LIGHT") ?: "LIGHT") }
            .getOrDefault(ThemeMode.LIGHT)
    )
    var roundSec by mutableIntStateOf(prefs.getInt("round_sec", 180))
    var restSec by mutableIntStateOf(prefs.getInt("rest_sec", 60))
    var totalRounds by mutableIntStateOf(prefs.getInt("total_rounds", 5))
    var ttsEnabled by mutableStateOf(prefs.getBoolean("tts_enabled", true))

    var setLogs by mutableStateOf(loadSetLogs())
    var sessions by mutableStateOf(loadSessions())

    fun saveProfile() {
        prefs.edit()
            .putString("name", userName)
            .putFloat("height", heightCm)
            .putFloat("weight", weightKg)
            .putString("goal", goal)
            .putString("theme", themeMode.name)
            .putInt("round_sec", roundSec)
            .putInt("rest_sec", restSec)
            .putInt("total_rounds", totalRounds)
            .putBoolean("tts_enabled", ttsEnabled)
            .apply()
    }

    fun addSetLog(exerciseId: String, weight: Double, reps: Int) {
        val current = setLogs[exerciseId].orEmpty()
        val updated = current + SetLog(current.size + 1, weight, reps, System.currentTimeMillis())
        setLogs = setLogs.toMutableMap().apply { put(exerciseId, updated) }
        prefs.edit().putString("logs_${exerciseId}", encodeLogs(updated)).apply()
    }

    fun addSession(title: String, rounds: Int, durationSec: Int, rpe: Int) {
        val updated = listOf(SessionRecord(System.currentTimeMillis(), title, rounds, durationSec, rpe)) + sessions
        sessions = updated.take(50)
        prefs.edit().putString("sessions", encodeSessions(sessions)).apply()
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("name", userName)
        root.put("heightCm", heightCm)
        root.put("weightKg", weightKg)
        root.put("goal", goal)
        root.put("roundSec", roundSec)
        root.put("restSec", restSec)
        root.put("totalRounds", totalRounds)
        root.put("sessions", JSONArray(encodeSessions(sessions)))
        return root.toString(2)
    }

    fun importBackupJson(raw: String): Boolean {
        return try {
            val root = JSONObject(raw)
            userName = root.optString("name", userName)
            heightCm = root.optDouble("heightCm", heightCm.toDouble()).toFloat()
            weightKg = root.optDouble("weightKg", weightKg.toDouble()).toFloat()
            goal = root.optString("goal", goal)
            roundSec = root.optInt("roundSec", roundSec)
            restSec = root.optInt("restSec", restSec)
            totalRounds = root.optInt("totalRounds", totalRounds)
            saveProfile()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun loadSetLogs(): Map<String, List<SetLog>> {
        val map = mutableMapOf<String, List<SetLog>>()
        exercisesCatalog.forEach { ex ->
            val raw = prefs.getString("logs_${ex.id}", "[]") ?: "[]"
            val arr = JSONArray(raw)
            val list = mutableListOf<SetLog>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(SetLog(o.optInt("s"), o.optDouble("w"), o.optInt("r"), o.optLong("t")))
            }
            if (list.isNotEmpty()) map[ex.id] = list
        }
        return map
    }

    private fun encodeLogs(list: List<SetLog>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("s", it.setNumber).put("w", it.weightKg).put("r", it.reps).put("t", it.timestamp))
        }
        return arr.toString()
    }

    private fun loadSessions(): List<SessionRecord> {
        val raw = prefs.getString("sessions", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<SessionRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                SessionRecord(
                    o.optLong("id"),
                    o.optString("title"),
                    o.optInt("rounds"),
                    o.optInt("sec"),
                    o.optInt("rpe")
                )
            )
        }
        return list
    }

    private fun encodeSessions(list: List<SessionRecord>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("rounds", it.roundsCompleted)
                    .put("sec", it.durationSec)
                    .put("rpe", it.rpe)
            )
        }
        return arr.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DanileFitRoot(speakCombo: (String) -> Unit) {
    val context = LocalContext.current
    val store = remember { AppStore(context) }
    val systemDark = isSystemInDarkTheme()
    val isDark = when (store.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = OrangeStart,
            onPrimary = Color.White,
            background = Color(0xFF0F1115),
            surface = Color(0xFF171A21),
            onBackground = Color(0xFFF3F4F6),
            onSurface = Color(0xFFF3F4F6)
        )
    } else {
        lightColorScheme(
            primary = OrangeEnd,
            onPrimary = Color.White,
            background = Color(0xFFF6F7F9),
            surface = Color.White,
            onBackground = Color(0xFF14171C),
            onSurface = Color(0xFF14171C)
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeExercise by remember { mutableStateOf<Exercise?>(null) }

    MaterialTheme(colorScheme = colorScheme) {
        Scaffold(
            topBar = {
                Surface(shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("DanileFit", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = OrangeEnd)
                            Text(
                                "موی‌تای • بوکس • بدنسازی",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        Surface(
                            color = OrangeStart.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                "${store.sessions.size} جلسه",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = OrangeEnd,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("برنامه") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Rounded.FitnessCenter, null) }, label = { Text("حرکات") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Rounded.Timer, null) }, label = { Text("تایمر") })
                    NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Rounded.Person, null) }, label = { Text("پروفایل") })
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    0 -> ProgramScreen(store, onStartTimer = { selectedTab = 2 }, onOpenExercise = { activeExercise = it })
                    1 -> ExercisesScreen(store, onOpenExercise = { activeExercise = it })
                    2 -> SmartTimerScreen(store, speakCombo)
                    3 -> ProfileScreen(store)
                }
            }
        }

        activeExercise?.let { ex ->
            ModalBottomSheet(onDismissRequest = { activeExercise = null }) {
                ExerciseDetailSheet(exercise = ex, store = store)
            }
        }
    }
}

@Composable
private fun ProgramScreen(
    store: AppStore,
    onStartTimer: () -> Unit,
    onOpenExercise: (Exercise) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(OrangeStart, OrangeEnd)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("سلام ${store.userName} 👋", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Text("برنامه ترکیبی امروز", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${store.totalRounds} راند رزمی × ${store.roundSec / 60} دقیقه + بدنسازی",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = onStartTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = OrangeEnd),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(4.dp))
                        Text("شروع تایمر هوشمند", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(exercisesCatalog) { ex ->
            ExerciseCard(ex, store.setLogs[ex.id].orEmpty().size) { onOpenExercise(ex) }
        }
    }
}

@Composable
private fun ExercisesScreen(store: AppStore, onOpenExercise: (Exercise) -> Unit) {
    var filter by remember { mutableStateOf("همه") }
    var query by remember { mutableStateOf("") }
    val filters = listOf("همه", "بوکس", "موی‌تای", "بدنسازی")

    val filtered = exercisesCatalog.filter { ex ->
        (filter == "همه" || ex.discipline == filter) &&
            (query.isBlank() || ex.titleFa.contains(query, true) || ex.titleEn.contains(query, true) || ex.muscle.contains(query, true))
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("جستجوی حرکت، عضله یا وسیله...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            shape = RoundedCornerShape(14.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { f ->
                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { ex ->
                ExerciseCard(ex, store.setLogs[ex.id].orEmpty().size) { onOpenExercise(ex) }
            }
        }
    }
}

@Composable
private fun ExerciseCard(ex: Exercise, loggedCount: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ex.titleFa, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${ex.discipline} • ${ex.muscle} • ${ex.equipment}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                Text("ست: ${ex.setsLabel} | تکرار: ${ex.repsLabel} | استراحت: ${ex.restLabel}", fontSize = 11.sp, color = OrangeEnd)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (loggedCount > 0) {
                    Surface(color = OrangeStart.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                        Text("$loggedCount ست", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, color = OrangeEnd, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(Icons.Rounded.PlayCircleFilled, contentDescription = null, tint = OrangeEnd, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ExerciseDetailSheet(exercise: Exercise, store: AppStore) {
    var weightInput by remember { mutableStateOf("60") }
    var repsInput by remember { mutableStateOf("8") }
    var showVideo by remember { mutableStateOf(true) }
    val logs = store.setLogs[exercise.id].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(exercise.titleFa, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("${exercise.titleEn} • ${exercise.discipline}", fontSize = 13.sp, color = OrangeEnd)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { showVideo = !showVideo },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeEnd)
            ) {
                Text(if (showVideo) "مخفی کردن ویدیو" else "پخش ویدیوی یوتیوب")
            }
        }

        if (showVideo) {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(14.dp)),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webChromeClient = WebChromeClient()
                        webViewClient = WebViewClient()
                        loadUrl("https://www.youtube-nocookie.com/embed/${exercise.youtubeId}")
                    }
                }
            )
        }

        Text(exercise.descriptionFa, fontSize = 14.sp)
        exercise.tipsFa.forEach { tip ->
            Text("• $tip", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        }

        HorizontalDivider()
        Text("ثبت ست جدید", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = weightInput, onValueChange = { weightInput = it }, label = { Text("وزن (kg)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = repsInput, onValueChange = { repsInput = it }, label = { Text("تکرار") }, modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    val w = weightInput.toDoubleOrNull() ?: 0.0
                    val r = repsInput.toIntOrNull() ?: 0
                    if (r > 0) store.addSetLog(exercise.id, w, r)
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeEnd),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) { Text("ثبت") }
        }

        logs.takeLast(5).reversed().forEach { log ->
            Text("ست ${log.setNumber}: ${log.weightKg} kg × ${log.reps} تکرار", fontSize = 13.sp)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SmartTimerScreen(store: AppStore, speakCombo: (String) -> Unit) {
    var isWorkPhase by remember { mutableStateOf(true) }
    var currentRound by remember { mutableIntStateOf(1) }
    var remaining by remember { mutableIntStateOf(store.roundSec) }
    var running by remember { mutableStateOf(false) }
    var activeCombo by remember { mutableStateOf(comboCalls.first()) }
    var rpe by remember { mutableIntStateOf(7) }

    LaunchedEffect(running, remaining, isWorkPhase) {
        if (running) {
            if (isWorkPhase && store.ttsEnabled && remaining % 12 == 0 && remaining != store.roundSec) {
                val c = comboCalls.random()
                activeCombo = c
                speakCombo(c)
            }
            delay(1000L)
            if (remaining > 1) {
                remaining--
            } else {
                playRingBellTone()
                if (isWorkPhase) {
                    if (currentRound >= store.totalRounds) {
                        running = false
                        store.addSession("جلسه ${store.totalRounds} راندی", store.totalRounds, store.totalRounds * store.roundSec, rpe)
                        currentRound = 1
                        remaining = store.roundSec
                    } else {
                        isWorkPhase = false
                        remaining = store.restSec
                    }
                } else {
                    isWorkPhase = true
                    currentRound++
                    remaining = store.roundSec
                }
            }
        }
    }

    val mm = (remaining / 60).toString().padStart(2, '0')
    val ss = (remaining % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isWorkPhase) "راند $currentRound از ${store.totalRounds} • مبارزه" else "استراحت بین راندها",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (isWorkPhase) OrangeEnd else Color(0xFF0E7490)
        )

        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (isWorkPhase) listOf(OrangeStart, OrangeEnd) else listOf(Color(0xFF0284C7), Color(0xFF0369A1))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("$mm:$ss", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("اعلام صوتی کمبو (TTS)", fontSize = 11.sp, color = OrangeEnd)
                    Text(activeCombo, fontWeight = FontWeight.Bold)
                }
                Switch(checked = store.ttsEnabled, onCheckedChange = { store.ttsEnabled = it; store.saveProfile() })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    if (!running) playRingBellTone()
                    running = !running
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeEnd)
            ) { Text(if (running) "توقف" else "شروع") }

            OutlinedButton(onClick = {
                running = false
                isWorkPhase = true
                currentRound = 1
                remaining = store.roundSec
            }) { Text("ریست") }

            OutlinedButton(onClick = {
                store.addSession("ثبت دستی راند", currentRound, store.roundSec, rpe)
            }) { Text("ثبت جلسه") }
        }

        Text("تعداد راند: ${store.totalRounds}")
        Slider(value = store.totalRounds.toFloat(), onValueChange = { store.totalRounds = it.roundToInt(); store.saveProfile() }, valueRange = 1f..12f)

        Text("زمان راند: ${store.roundSec / 60} دقیقه")
        Slider(value = (store.roundSec / 60).toFloat(), onValueChange = {
            store.roundSec = it.roundToInt() * 60
            if (!running && isWorkPhase) remaining = store.roundSec
            store.saveProfile()
        }, valueRange = 1f..5f)

        Text("فشار جلسه (RPE): $rpe / 10")
        Slider(value = rpe.toFloat(), onValueChange = { rpe = it.roundToInt() }, valueRange = 1f..10f)
    }
}

@Composable
private fun ProfileScreen(store: AppStore) {
    var backupText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }
    val heightM = (store.heightCm / 100f).coerceAtLeast(1f)
    val bmi = store.weightKg / heightM.pow(2)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پروفایل و مشخصات", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                OutlinedTextField(value = store.userName, onValueChange = { store.userName = it }, label = { Text("نام") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = store.heightCm.roundToInt().toString(), onValueChange = { it.toFloatOrNull()?.let { v -> store.heightCm = v } }, label = { Text("قد (cm)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = store.weightKg.toString(), onValueChange = { it.toFloatOrNull()?.let { v -> store.weightKg = v } }, label = { Text("وزن (kg)") }, modifier = Modifier.weight(1f))
                }
                Text("BMI تخمینی: ${"%.1f".format(bmi)}", color = OrangeEnd, fontWeight = FontWeight.Bold)
                Button(onClick = { store.saveProfile(); statusMsg = "ذخیره شد" }, colors = ButtonDefaults.buttonColors(containerColor = OrangeEnd)) {
                    Text("ذخیره تغییرات")
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پوسته برنامه", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = store.themeMode == mode,
                            onClick = { store.themeMode = mode; store.saveProfile() },
                            label = { Text(when (mode) { ThemeMode.LIGHT -> "روشن"; ThemeMode.DARK -> "تاریک"; ThemeMode.SYSTEM -> "سیستم" }) }
                        )
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پشتیبان‌گیری JSON", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { backupText = store.exportBackupJson(); statusMsg = "خروجی ساخته شد" }) { Text("ساخت JSON") }
                    OutlinedButton(onClick = { statusMsg = if (store.importBackupJson(backupText)) "بازیابی شد" else "JSON نامعتبر" }) { Text("بازیابی") }
                }
                if (backupText.isNotBlank()) {
                    OutlinedTextField(value = backupText, onValueChange = { backupText = it }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
                }
                if (statusMsg.isNotBlank()) Text(statusMsg, color = OrangeEnd, fontSize = 12.sp)
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("تاریخچه جلسات (${store.sessions.size})", fontWeight = FontWeight.Bold)
                store.sessions.take(5).forEach { s ->
                    Text("• ${s.title} — ${s.roundsCompleted} راند — RPE ${s.rpe}", fontSize = 13.sp)
                }
            }
        }
    }
}
