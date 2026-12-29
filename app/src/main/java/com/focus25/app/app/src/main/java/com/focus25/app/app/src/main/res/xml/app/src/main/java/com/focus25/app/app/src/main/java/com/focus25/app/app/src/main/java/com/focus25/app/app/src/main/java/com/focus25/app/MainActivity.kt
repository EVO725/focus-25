
package com.focus25.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Green = Color(0xFF168653)
private val DarkGreen = Color(0xFF155C3C)
private val Background = Color(0xFFF5F8F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var showPicker by remember { mutableStateOf(false) }

            if (showPicker) {
                AppPicker(
                    context = this,
                    onSave = { showPicker = false }
                )
            } else {
                FocusHome(
                    onOpenPicker = { showPicker = true },
                    onOpenAccessibility = {
                        FocusBlockController.openAccessibilitySettings(this)
                    },
                    onBlockingChanged = {
                        FocusBlockController.setBlocking(this, it)
                    }
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
    }
}

@Composable
fun FocusHome(
    onOpenPicker: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onBlockingChanged: (Boolean) -> Unit
) {
    var seconds by remember { mutableIntStateOf(1500) }
    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("الدراسة الأولى") }
    var completed by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }

        if (running && seconds == 0) {
            running = false
            completed++

            when (phase) {
                "الدراسة الأولى" -> {
                    phase = "الاستراحة"
                    seconds = 300
                    onBlockingChanged(false)
                }

                "الاستراحة" -> {
                    phase = "الدراسة الثانية"
                    seconds = 1500
                    onBlockingChanged(true)
                }

                else -> {
                    phase = "اكتملت الجلسة"
                    onBlockingChanged(false)
                }
            }
        }
    }

    val time = "%02d:%02d".format(seconds / 60, seconds % 60)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(35.dp))

            Text(
                "FOCUS 25",
                fontSize = 29.sp,
                color = DarkGreen
            )

            Text("مساحة هادئة للتركيز", color = Color.Gray)

            Spacer(Modifier.height(55.dp))

            Text(phase, color = Green, fontSize = 19.sp)

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .size(245.dp)
                    .background(Color.White, RoundedCornerShape(150.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(time, fontSize = 49.sp, color = DarkGreen)
            }

            Spacer(Modifier.height(35.dp))

            Button(
                onClick = {
                    if (phase != "اكتملت الجلسة") {
                        running = !running

                        val shouldBlock =
                            running && phase != "الاستراحة"

                        onBlockingChanged(shouldBlock)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green
                )
            ) {
                Text(if (running) "إيقاف مؤقت" else "ابدأ التركيز")
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    running = false
                    onBlockingChanged(false)
                    phase = "الدراسة الأولى"
                    seconds = 1500
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إعادة ضبط")
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenPicker,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إدارة التطبيقات")
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenAccessibility,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إعداد خدمة الحجب")
            }

            Spacer(Modifier.weight(1f))

            Text("الجلسات المكتملة: $completed", color = DarkGreen)
        }
    }
}
