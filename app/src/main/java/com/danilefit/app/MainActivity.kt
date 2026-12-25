package com.danilefit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// تم سفید و نارنجی متالیک DanileFit
private val MetallicOrangeStart = Color(0xFFFF7A1A)
private val MetallicOrangeEnd = Color(0xFFD94E00)
private val BgLight = Color(0xFFF7F8FA)
private val CardWhite = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF15171A)
private val TextMuted = Color(0xFF6B7280)
private val BorderSoft = Color(0xFFE5E7EB)

data class ExerciseItem(
    val title: String,
    val discipline: String,
    val setsReps: String,
    val rest: String
)

private val sampleExercises = listOf(
    ExerciseItem("پرس سینه دمبل", "بدنسازی", "۴ ست × ۸-۱۰", "۹۰ ثانیه"),
    ExerciseItem("جاب - کراس - هوک چپ", "بوکس", "۳ راند × ۳ دقیقه", "۶۰ ثانیه"),
    ExerciseItem("سوئیچ بادی‌کیک + چک", "موی‌تای", "۵ راند × ۳ دقیقه", "۶۰ ثانیه"),
    ExerciseItem("اسکات گابلت انفجاری", "بدنسازی", "۴ ست × ۶-۸", "۹۰ ثانیه"),
    ExerciseItem("کلینچ و زانو مستقیم", "موی‌تای", "۳ راند × ۲ دقیقه", "۴۵ ثانیه")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DanileFitApp()
        }
    }
}

@Composable
fun DanileFitApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = BgLight,
        topBar = {
            Surface(color = CardWhite, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DanileFit",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MetallicOrangeEnd
                    )
                    Surface(
                        color = MetallicOrangeStart.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "موی‌تای • بوکس • بدنسازی",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            color = MetallicOrangeEnd,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    label = { Text("برنامه") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null) },
                    label = { Text("حرکات") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                    label = { Text("تایمر") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    label = { Text("پروفایل") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> ProgramTab(onGoTimer = { selectedTab = 2 })
                1 -> ExercisesTab()
                2 -> RoundTimerTab()
                3 -> ProfileTab()
            }
        }
    }
}

@Composable
private fun ProgramTab(onGoTimer: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(MetallicOrangeStart, MetallicOrangeEnd)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("برنامه ترکیبی امروز", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("۴ راند بوکس + ۴ راند موی‌تای + بدنسازی", color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { onGoTimer() }
                    ) {
                        Text(
                            text = "شروع تایمر راند",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = MetallicOrangeEnd,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        items(sampleExercises) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.title, fontWeight = FontWeight.Bold, color = TextDark)
                        Text("${item.discipline} • استراحت ${item.rest}", color = TextMuted, fontSize = 12.sp)
                    }
                    Text(item.setsReps, color = MetallicOrangeEnd, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ExercisesTab() {
    var filter by remember { mutableStateOf("همه") }
    val filters = listOf("همه", "بوکس", "موی‌تای", "بدنسازی")
    val list = if (filter == "همه") sampleExercises else sampleExercises.filter { it.discipline == filter }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { label ->
                FilterChip(
                    selected = filter == label,
                    onClick = { filter = label },
                    label = { Text(label) }
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(item.title, fontWeight = FontWeight.Bold, color = TextDark)
                        Text("${item.discipline} | ${item.setsReps} | استراحت ${item.rest}", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundTimerTab() {
    var secondsLeft by remember { mutableIntStateOf(180) }
    var running by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(1) }

    LaunchedEffect(running, secondsLeft) {
        if (running) {
            delay(1000L)
            if (secondsLeft > 0) {
                secondsLeft--
            } else {
                round++
                secondsLeft = 180
            }
        }
    }

    val mm = (secondsLeft / 60).toString().padStart(2, '0')
    val ss = (secondsLeft % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("راند $round از ۵", color = TextMuted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(MetallicOrangeStart, MetallicOrangeEnd))),
            contentAlignment = Alignment.Center
        ) {
            Text("$mm:$ss", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicOrangeEnd)
            ) {
                Text(if (running) "توقف" else "شروع")
            }
            OutlinedButton(
                onClick = {
                    running = false
                    secondsLeft = 180
                    round = 1
                }
            ) {
                Text("ریست")
            }
        }
    }
}

@Composable
private fun ProfileTab() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("پروفایل DanileFit", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
                Text("پکیج: Kotlin + Jetpack Compose + GitHub Actions", color = TextMuted, fontSize = 13.sp)
                Text("تم فعال: سفید و نارنجی متالیک", color = MetallicOrangeEnd, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}
