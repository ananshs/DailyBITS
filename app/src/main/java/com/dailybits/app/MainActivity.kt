package com.dailybits.app

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

private val Ink = Color(0xFF203B2B)
private val Deep = Color(0xFF31583D)
private val Paper = Color(0xFFE8F0C8)
private val Panel = Color(0xFFD5E5A8)
private val Muted = Color(0xFF71865A)
private val Red = Color(0xFFB94B42)

class MainActivity : ComponentActivity() {
    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Reminder.notifications(this)
        if (Build.VERSION.SDK_INT >= 33) requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE)
        Reminder.schedule(this, saved.getInt(PREF_HOUR, 21), saved.getInt(PREF_MINUTE, 30))
        val dao = BitsDatabase.get(this).bitDao()
        setContent {
            var all by remember { mutableStateOf(emptyList<Bit>()) }
            var screen by remember { mutableStateOf(if (intent.getBooleanExtra("open_review", false)) "review" else "home") }
            var draft by remember { mutableStateOf("") }
            var hour by remember { mutableIntStateOf(getSharedPreferences(PREFS, MODE_PRIVATE).getInt(PREF_HOUR, 21)) }
            var minute by remember { mutableIntStateOf(getSharedPreferences(PREFS, MODE_PRIVATE).getInt(PREF_MINUTE, 30)) }
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) { dao.observeAll().collectLatest { all = it } }

            MaterialTheme(colorScheme = lightColorScheme(
                primary = Deep, onPrimary = Paper, background = Paper, surface = Panel,
                onSurface = Ink, onBackground = Ink, secondary = Muted
            )) {
                Column(Modifier.fillMaxSize().background(Paper).padding(16.dp)) {
                    Text("DAILY BITS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black,
                        fontSize = 27.sp, color = Ink)
                    Text("A tiny log of things you learn.", fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp, color = Muted)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavChip("CAPTURE", screen == "home") { screen = "home" }
                        NavChip("REVIEW", screen == "review") { screen = "review" }
                        NavChip("HISTORY", screen == "history") { screen = "history" }
                        NavChip("SETTINGS", screen == "settings") { screen = "settings" }
                    }
                    Spacer(Modifier.height(16.dp))
                    when (screen) {
                        "home" -> {
                            PixelPanel {
                                Text("WHAT DID YOU PICK UP TODAY?", fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink)
                                OutlinedTextField(
                                    value = draft, onValueChange = { draft = it },
                                    modifier = Modifier.fillMaxWidth(), minLines = 2,
                                    placeholder = { Text("A fact, an idea, a useful detail…") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Deep, unfocusedBorderColor = Muted,
                                        focusedTextColor = Ink, unfocusedTextColor = Ink
                                    )
                                )
                                Button(onClick = {
                                    val value = draft.trim()
                                    if (value.isNotEmpty()) {
                                        scope.launch { dao.insert(Bit(content = value)) }
                                        draft = ""
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = Deep)) { Text("+ ADD BIT") }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("TODAY  ·  ${todayCount(all)} ITEMS", fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold, color = Ink)
                            Spacer(Modifier.height(8.dp))
                            val today = all.filter { isToday(it.createdAt) }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                items(today, key = { it.id }) { BitRow(it) }
                            }
                            Button(onClick = { screen = "review" }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Deep)) { Text("▶ REVIEW NOW") }
                        }
                        "review" -> {
                            val queue = all.filter {
                                !it.mastered && (it.reviewedAt == null || !isToday(it.reviewedAt))
                            }.sortedWith(compareBy<Bit> { if (isToday(it.createdAt)) 0 else 1 }.thenBy { it.createdAt })
                            Text("REVIEW QUEUE  ·  ${queue.size} LEFT", fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold, color = Ink)
                            Text("✓ Keep it. ✕ Bring it back tomorrow.", fontSize = 12.sp, color = Muted)
                            Spacer(Modifier.height(10.dp))
                            if (queue.isEmpty()) PixelPanel { Text("ALL CAUGHT UP!\nYour brain gets a tiny victory lap.", fontFamily = FontFamily.Monospace) }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                                items(queue, key = { it.id }) { bit ->
                                    PixelPanel {
                                        Text(if (isToday(bit.createdAt)) "NEW TODAY" else "CARRY-OVER",
                                            fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Muted)
                                        Text(bit.content, color = Ink, fontSize = 16.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(onClick = { scope.launch { dao.setMastered(bit.id, true, System.currentTimeMillis()) } },
                                                colors = ButtonDefaults.buttonColors(containerColor = Deep)) { Text("✓ GOT IT") }
                                            OutlinedButton(onClick = { scope.launch { dao.setMastered(bit.id, false, System.currentTimeMillis()) } }) {
                                                Text("✕ AGAIN", color = Red)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "history" -> {
                            Text("YOUR FIELD NOTES", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            val groups = all.groupBy { dayLabel(it.createdAt) }.toList()
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                groups.forEach { (day, bits) ->
                                    item { Text(day.uppercase(Locale.getDefault()), fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold, color = Deep) }
                                    items(bits, key = { it.id }) { BitRow(it) }
                                }
                            }
                        }
                        else -> {
                            PixelPanel {
                                Text("DAILY REMINDER", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Text("Every day at ${"%02d:%02d".format(hour, minute)}")
                                Button(onClick = {
                                    TimePickerDialog(this@MainActivity, { _, h, m ->
                                        hour = h; minute = m; Reminder.schedule(this@MainActivity, h, m)
                                    }, hour, minute, true).show()
                                }, colors = ButtonDefaults.buttonColors(containerColor = Deep)) { Text("CHANGE TIME") }
                                Text("The reminder opens your combined review queue. Pending bits stay until you mark them as remembered.",
                                    fontSize = 12.sp, color = Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun NavChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(color = if (selected) Deep else Panel, shape = RoundedCornerShape(4.dp),
        modifier = Modifier.clickable(onClick = onClick)) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            color = if (selected) Paper else Ink, fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable private fun PixelPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(3.dp), shadowElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}
@Composable private fun BitRow(bit: Bit) {
    Surface(color = Panel, shape = RoundedCornerShape(3.dp)) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (bit.mastered) "✓" else "▸", color = if (bit.mastered) Deep else Muted,
                fontFamily = FontFamily.Monospace, fontSize = 18.sp)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(bit.content, color = Ink)
                Text(if (bit.mastered) "REMEMBERED" else "PENDING",
                    color = Muted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
            }
        }
    }
}
private fun isToday(time: Long): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = time }
    val b = Calendar.getInstance()
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}
private fun todayCount(bits: List<Bit>) = bits.count { isToday(it.createdAt) }
private fun dayLabel(time: Long) = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(time))
