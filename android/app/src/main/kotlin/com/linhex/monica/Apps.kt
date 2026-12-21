package com.linhex.monica

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.tv.material3.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppEntry(val label: String, val pkg: String, val icon: ImageBitmap)

/** Every launchable TV app (leanback + regular launcher), minus ourselves, sorted by name. */
fun loadApps(ctx: Context): List<AppEntry> {
    val pm = ctx.packageManager
    return listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
        .map { it.activityInfo.applicationInfo }
        .distinctBy { it.packageName }
        .filter { it.packageName != ctx.packageName }
        .map { AppEntry(pm.getApplicationLabel(it).toString(), it.packageName, pm.getApplicationIcon(it).toBitmap(96, 96).asImageBitmap()) }
        .sortedBy { it.label.lowercase() }
}

fun launchApp(ctx: Context, pkg: String) {
    val pm = ctx.packageManager
    (pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg))
        ?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Composable
fun AppsRow(focus: FocusRequester) {
    val ctx = LocalContext.current
    val apps by produceState(emptyList<AppEntry>()) { value = withContext(Dispatchers.IO) { loadApps(ctx) } }
    LaunchedEffect(apps) { if (apps.isNotEmpty()) runCatching { focus.requestFocus() } }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 48.dp)) {
        items(apps, key = { it.pkg }) { app ->
            Card(
                onClick = { launchApp(ctx, app.pkg) },
                modifier = Modifier.width(150.dp).height(60.dp)
                    .then(if (app == apps.first()) Modifier.focusRequester(focus) else Modifier),
                colors = CardDefaults.colors(containerColor = Color.White.copy(alpha = .06f), focusedContainerColor = Color.White.copy(alpha = .16f)),
                border = CardDefaults.border(focusedBorder = Border(BorderStroke(2.dp, Color(0xFF9AD0FF)))),
                scale = CardDefaults.scale(focusedScale = 1.06f),
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(app.icon, null, Modifier.size(32.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(app.label, fontSize = 13.sp, color = Color.White, maxLines = 2)
                }
            }
        }
    }
}
