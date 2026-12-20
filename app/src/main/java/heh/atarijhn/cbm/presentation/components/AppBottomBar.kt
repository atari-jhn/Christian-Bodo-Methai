package heh.atarijhn.cbm.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.ui.theme.SongbookColors

/** Ionicons: filled while selected, outlined otherwise. */
enum class BottomDestination(
    val label: String,
    @param:DrawableRes val filledIcon: Int,
    @param:DrawableRes val outlinedIcon: Int,
    val selectedColor: Color = SongbookColors.Charcoal,
) {
    Songs("Songs", R.drawable.ion_musical_note, R.drawable.ion_musical_note_outline),
    Search("Search", R.drawable.ion_search, R.drawable.ion_search_outline),
    Favorites("Favorites", R.drawable.ion_heart, R.drawable.ion_heart_outline, SongbookColors.Pink),
    Settings("Settings", R.drawable.ion_settings, R.drawable.ion_settings_outline),
}

// Dimensions from the Figma frame (1dp = 3px in the export).
private val ItemHeight = 60.dp
private val BarPadding = 8.dp
private val ItemSpacing = 6.dp
private val ContentPadding = 15.dp // start padding == icon-to-label gap

/** Floating pill: the selected item is a white pill, the others are bare white icons. */
@Composable
fun AppBottomBar(
    selected: BottomDestination,
    onSelect: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 9.dp, end = 9.dp , bottom = 7.dp),
        color = SongbookColors.PeriwinkleBlue,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier
                .padding(BarPadding)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            BottomDestination.entries.forEach { destination ->
                if (destination == selected) {
                    SelectedItem(destination, Modifier.weight(1f)) { onSelect(destination) }
                } else {
                    IdleItem(destination) { onSelect(destination) }
                }
            }
        }
    }
}

@Composable
private fun SelectedItem(
    destination: BottomDestination,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .height(ItemHeight)
            .clip(CircleShape)
            .background(SongbookColors.White)
            .selectable(selected = true, role = Role.Tab, onClick = onClick)
            .padding(start = ContentPadding),
        horizontalArrangement = Arrangement.spacedBy(ContentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(destination.filledIcon),
            contentDescription = null,
            tint = destination.selectedColor,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = destination.label,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = destination.selectedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun IdleItem(
    destination: BottomDestination,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(ItemHeight)
            .clip(CircleShape)
            .selectable(selected = false, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(destination.outlinedIcon),
            contentDescription = destination.label,
            tint = SongbookColors.White,
            modifier = Modifier.size(28.dp),
        )
    }
}

//-------------Preview-----------------

@Preview(
    showBackground = true,
    backgroundColor = 0xFF121212,
    widthDp = 400,
    heightDp = 100
)
@Composable
private fun AppBottomBarPreview() {
    var selected by remember {
        mutableStateOf(BottomDestination.Favorites)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        AppBottomBar(
            selected = selected,
            onSelect = { selected = it }
        )
    }
}