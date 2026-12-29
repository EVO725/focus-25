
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
import androidx.compose.ui.text.font.FontWeight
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
            FocusApp()
        }
    }
}

@Composable
fun FocusApp() {
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("الدراسة الأولى") }
    var completed by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, seconds) {
        if (running && seconds > 0) {
            delay(1000)
            seconds--
        } else if (running && seconds == 0) {
            running = false
            completed++

            when (phase) {
                "الدراسة الأولى" -> {
                    phase = "الاستراحة"
                    seconds = 5 * 60
                }
                "الاستراحة" -> {
                    phase = "الدراسة الثانية"
                    seconds = 25 * 60
                }
                else -> {
                    phase = "اكتملت الجلسة"
                    seconds = 0
                }
            }
        }
    }

    val minutes = seconds / 60
    val remaining = seconds % 60

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(35.dp))

                Text(
                    "FOCUS 25",
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Text(
                    "مساحة هادئة للتركيز",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(65.dp))

                Text(
                    phase,
                    color = Green,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .size(245.dp)
                        .background(Color.White, RoundedCornerShape(125.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "%02d:%02d".format(minutes, remaining),
                            fontSize = 49.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )
                        Text("الوقت المتبقي", color = Color.Gray)
                    }
                }

                Spacer(Modifier.height(45.dp))

                Button(
                    onClick = {
                        if (phase != "اكتملت الجلسة") {
                            running = !running
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        if (running) "إيقاف مؤقت" else "ابدأ التركيز",
                        fontSize = 17.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        running = false
                        phase = "الدراسة الأولى"
                        seconds = 25 * 60
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("إعادة ضبط", color = DarkGreen)
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "الجلسات المكتملة: $completed",
                    color = DarkGreen,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
