package heh.atarijhn.cbm.presentation.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.ui.theme.SongbookColors

private const val APP_NAME = "Christian Bodo Methai"
private const val DEVELOPER_NAME = "John S.B."
private const val DEVELOPER_LINK_LABEL = "github.com/atari-jhn"
internal const val DEVELOPER_URL = "https://github.com/atari-jhn"

private val Grey = SongbookColors.Charcoal.copy(alpha = 0.6f)

private class LicenceEntry(val name: String, val licence: String, val usedFor: String)

private val Licences = listOf(
    LicenceEntry("Outfit", "SIL Open Font License 1.1", "The app's typeface"),
    LicenceEntry("Ionicons", "MIT License", "The icons"),
    LicenceEntry("Jetpack Compose and Material 3", "Apache License 2.0", "The user interface"),
    LicenceEntry(
        "Navigation, Lifecycle and Room",
        "Apache License 2.0",
        "Moving between screens, view models and the on-device song database",
    ),
    LicenceEntry("Kotlin and Coroutines", "Apache License 2.0", "The programming language and background work"),
)

/** App header, song count, developer link and open-source licences. */
@Composable
fun AboutSection(
    versionName: String,
    songCount: Int,
    onOpenDeveloper: () -> Unit,
) {
    var showLicences by rememberSaveable { mutableStateOf(false) }

    SectionHeader("About")

    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(text = APP_NAME, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SongbookColors.Charcoal)
        Text(text = "A hymnal for the BELC community", fontSize = 14.sp, color = Grey)
        Text(text = "Version $versionName", fontSize = 14.sp, color = Grey)
    }

    ValueRow(title = "Songs in this book", value = songCount.toString())

    LinkRow(
        title = "Developer",
        subtitle = "$DEVELOPER_NAME \u00b7 $DEVELOPER_LINK_LABEL",
        onClick = onOpenDeveloper,
    )
    LinkRow(
        title = "Open-source licences",
        subtitle = "Fonts, icons and libraries used in this app",
        onClick = { showLicences = true },
    )

    Spacer(Modifier.height(16.dp))

    if (showLicences) {
        LicencesDialog(onDismiss = { showLicences = false })
    }
}

/** A label on the left and a highlighted value on the right. Not clickable. */
@Composable
private fun ValueRow(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 17.sp,
            color = SongbookColors.Charcoal,
        )
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = SongbookColors.PeriwinkleBlue,
        )
    }
}

/** A tappable row with a small arrow on the right. */
@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, fontSize = 17.sp, color = SongbookColors.Charcoal)
            Text(text = subtitle, fontSize = 14.sp, color = Grey)
        }
        Spacer(Modifier.width(16.dp))
        // The back chevron turned around, so no extra icon file is needed.
        Icon(
            painter = painterResource(R.drawable.ion_chevron_back_outline),
            contentDescription = null,
            tint = Grey,
            modifier = Modifier
                .size(20.dp)
                .rotate(180f),
        )
    }
}

@Composable
private fun LicencesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SongbookColors.White,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Open-source licences",
                fontWeight = FontWeight.Bold,
                color = SongbookColors.Charcoal,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Licences.forEach { entry ->
                    Column {
                        Text(
                            text = entry.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SongbookColors.Charcoal,
                        )
                        Text(
                            text = entry.licence,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SongbookColors.PeriwinkleBlue,
                        )
                        Text(text = entry.usedFor, fontSize = 14.sp, color = Grey)
                    }
                }
                Text(
                    text = "Licence texts: THIRD_PARTY_NOTICES.md in the source code " +
                            "(github.com/atari-jhn/Christian-Bodo-Methai) and apache.org/licenses/LICENSE-2.0",
                    fontSize = 13.sp,
                    color = Grey,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", fontWeight = FontWeight.SemiBold, color = SongbookColors.PeriwinkleBlue)
            }
        },
    )
}

/** The version shown in the app header, read from the installed app so it never goes stale. */
internal fun Context.appVersionName(): String = runCatching {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    info.versionName
}.getOrNull() ?: "1.0"

/** Opens a link in the browser; does nothing if the phone has no browser. */
internal fun Context.openUrl(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}