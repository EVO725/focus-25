
package com.focus25.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class InstalledApp(
    val name: String,
    val packageName: String
)

@Suppress("DEPRECATION")
fun getInstalledApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager

    return pm.getInstalledApplications(PackageManager.GET_META_DATA)
        .filter {
            pm.getLaunchIntentForPackage(it.packageName) != null &&
            it.packageName != context.packageName
        }
        .map {
            InstalledApp(
                name = pm.getApplicationLabel(it).toString(),
                packageName = it.packageName
            )
        }
        .sortedBy { it.name.lowercase() }
}

@Composable
fun AppPicker(
    context: Context,
    onSave: (Set<String>) -> Unit
) {
    val prefs = remember {
        context.getSharedPreferences("focus25", Context.MODE_PRIVATE)
    }

    val apps = remember {
        getInstalledApps(context)
    }

    var selected by remember {
        mutableStateOf(
            prefs.getStringSet("blocked_apps", emptySet())
                ?.toSet() ?: emptySet()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "التطبيقات المحظورة",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "اختر التطبيقات التي تريد إيقاف استخدامها أثناء الدراسة.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(16.dp))

        Text("المحدد: ${selected.size}")

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(apps, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(app.name)
                        Text(
                            app.packageName,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Checkbox(
                        checked = app.packageName in selected,
                        onCheckedChange = { checked ->
                            selected = if (checked) {
                                selected + app.packageName
                            } else {
                                selected - app.packageName
                            }
                        }
                    )
                }

                HorizontalDivider()
            }
        }

        Button(
            onClick = {
                prefs.edit()
                    .putStringSet("blocked_apps", selected)
                    .apply()

                onSave(selected)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("حفظ التطبيقات")
        }
    }
}
