package com.rachitsharma.calculator.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rachitsharma.calculator.BuildConfig
import com.rachitsharma.calculator.R
import com.rachitsharma.calculator.data.AppSettings
import com.rachitsharma.calculator.data.AppUpdater
import com.rachitsharma.calculator.data.ReleaseInfo
import com.rachitsharma.calculator.data.UpdateCheckResult
import com.rachitsharma.calculator.ui.theme.LocalCalcColors
import kotlinx.coroutines.launch
import java.io.File

private sealed class UpdateUiState {
    data object Idle : UpdateUiState()
    data object Checking : UpdateUiState()
    data class UpToDate(val message: String) : UpdateUiState()
    data class Available(val release: ReleaseInfo) : UpdateUiState()
    data class Downloading(val release: ReleaseInfo, val progress: Float, val downloadedMb: String, val totalMb: String) : UpdateUiState()
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : UpdateUiState()
    data class Failed(val message: String) : UpdateUiState()
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalcColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var updateState by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun formatMb(bytes: Long): String =
        if (bytes <= 0L) "—" else String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))

    fun startUpdateCheck() {
        if (updateState is UpdateUiState.Checking || updateState is UpdateUiState.Downloading) return
        scope.launch {
            updateState = UpdateUiState.Checking
            updateState = when (val res = AppUpdater.checkForUpdates()) {
                is UpdateCheckResult.UpdateAvailable -> UpdateUiState.Available(res.release)
                is UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate("You're on the latest version (v${res.currentVersion})")
                is UpdateCheckResult.NoReleaseYet -> UpdateUiState.UpToDate(res.message)
                is UpdateCheckResult.Error -> UpdateUiState.Failed(res.message)
            }
        }
    }

    fun startDownload(release: ReleaseInfo) {
        scope.launch {
            updateState = UpdateUiState.Downloading(release, 0f, "0.00 MB", formatMb(release.sizeBytes))
            val result = AppUpdater.downloadApk(context, release) { done, total ->
                val frac = if (total > 0L) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                updateState = UpdateUiState.Downloading(release, frac, formatMb(done), formatMb(total))
            }
            result.onSuccess { file ->
                updateState = UpdateUiState.ReadyToInstall(release, file)
                val launched = AppUpdater.installApk(context, file)
                if (!launched) {
                    Toast.makeText(
                        context,
                        "Allow 'Install unknown apps', then tap Install Update",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }.onFailure { err ->
                updateState = UpdateUiState.Failed(err.message ?: "Download failed")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text("About", color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Showcase Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(26.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.app_icon_preview),
                    contentDescription = "Calculator",
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, colors.surfaceBorder, RoundedCornerShape(22.dp))
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Calculator",
                    color = colors.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    color = colors.accent,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Minimal Red & Black calculator with Scientific mode, 10 unit converters, custom fonts, and hex accent themes.",
                    color = colors.textSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
            }

            // Inline In-App Updater Card
            Text(
                text = "UPDATES",
                color = colors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                when (val s = updateState) {
                    UpdateUiState.Idle -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { startUpdateCheck() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.accentContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = colors.accent, modifier = Modifier.size(21.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Check for Updates", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                                Text("Current version: v${BuildConfig.VERSION_NAME}", color = colors.textSecondary, fontSize = 12.5.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.accent)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text("Check", color = colors.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    UpdateUiState.Checking -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = colors.accent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Text("Checking for updates...", color = colors.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    is UpdateUiState.UpToDate -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(s.message, color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text(
                                "Retry",
                                color = colors.accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { startUpdateCheck() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    is UpdateUiState.Available -> {
                        Text(
                            text = "Update Available: ${s.release.versionTag}",
                            color = colors.accent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${s.release.title} • ${formatMb(s.release.sizeBytes)}",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = s.release.notes.take(240),
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accent)
                                .clickable { startDownload(s.release) }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Download & Install", color = colors.onAccent, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    is UpdateUiState.Downloading -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Downloading ${s.release.versionTag}...", color = colors.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                            Text("${(s.progress * 100).toInt()}%", color = colors.accent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { s.progress },
                            color = colors.accent,
                            trackColor = colors.surfaceElevated,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("${s.downloadedMb} / ${s.totalMb}", color = colors.textSecondary, fontSize = 12.sp)
                    }

                    is UpdateUiState.ReadyToInstall -> {
                        Text("Download complete: ${s.release.versionTag}", color = Color(0xFF22C55E), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accent)
                                .clickable {
                                    val ok = AppUpdater.installApk(context, s.apkFile)
                                    if (!ok) {
                                        Toast.makeText(context, "Allow 'Install unknown apps' and tap again", Toast.LENGTH_LONG).show()
                                    }
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.InstallMobile, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Install Update", color = colors.onAccent, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    is UpdateUiState.Failed -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = colors.danger, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(s.message, color = colors.textSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text(
                                "Retry",
                                color = colors.accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { startUpdateCheck() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Developer Profile Card
            Text(
                text = "DEVELOPER",
                color = colors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(24.dp))
                    .clickable { openUrl(AppSettings.GITHUB_PROFILE_URL) }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.developer_avatar),
                        contentDescription = AppSettings.DEVELOPER_NAME,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.accent, CircleShape)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppSettings.DEVELOPER_NAME,
                            color = colors.textPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${AppSettings.GITHUB_USERNAME}",
                            color = colors.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Developer & Creator • Building fast, clean Android apps",
                            color = colors.textSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
                }
            }

            // Buy Me A Chai Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.chaiContainer)
                    .border(1.dp, colors.chaiAccent, RoundedCornerShape(24.dp))
                    .clickable { openUrl(AppSettings.BUY_ME_A_CHAI_URL) }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.chaiAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.LocalCafe,
                        contentDescription = "Buy me a Chai",
                        tint = Color(0xFF1A1205),
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buy Me A Chai",
                        color = colors.chaiAccent,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Support development & future updates",
                        color = if (colors.isLight) Color(0xFF78350F) else Color(0xFFD6B985),
                        fontSize = 12.5.sp
                    )
                }
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = colors.chaiAccent, modifier = Modifier.size(20.dp))
            }

            // Links Card
            Text(
                text = "LINKS",
                color = colors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.surfaceBorder, RoundedCornerShape(24.dp))
            ) {
                AboutLinkRow(
                    icon = Icons.Rounded.Code,
                    title = "GitHub Repository",
                    subtitle = "github.com/${AppSettings.GITHUB_USERNAME}/Calculator",
                    onClick = { openUrl(AppSettings.GITHUB_REPO_URL) }
                )
                HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 16.dp))
                AboutLinkRow(
                    icon = Icons.Rounded.Person,
                    title = "GitHub Profile",
                    subtitle = "github.com/${AppSettings.GITHUB_USERNAME}",
                    onClick = { openUrl(AppSettings.GITHUB_PROFILE_URL) }
                )
                HorizontalDivider(color = colors.divider, thickness = 0.75.dp, modifier = Modifier.padding(horizontal = 16.dp))
                AboutLinkRow(
                    icon = Icons.Rounded.Public,
                    title = "Instagram",
                    subtitle = "@${AppSettings.GITHUB_USERNAME}",
                    onClick = { openUrl(AppSettings.INSTAGRAM_URL) }
                )
            }

            Text(
                text = "100% offline math • No ads • No trackers\nMade with ❤️ by ${AppSettings.DEVELOPER_NAME}",
                color = colors.textTertiary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun AboutLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalCalcColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(20.dp))
    }
}
