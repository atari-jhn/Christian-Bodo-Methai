package heh.atarijhn.cbm.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.ui.theme.SongbookColors

/**
 * Plain song row used by the Songs, Favorites and Search screens: the number centred in a fixed
 * column, the title, then a pink heart if the song is a favorite. [snippet] adds a second line
 * (the lyric line that matched a search).
 */
@Composable
fun SongRow(
    song: Song,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    snippet: String? = null,
    contentColor: Color = SongbookColors.Charcoal,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = song.number.toString(),
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.Center,
                fontSize = 17.sp,
                color = contentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = song.title,
                // fill = false keeps the heart right after the title, and still visible when the title is long.
                modifier = Modifier.weight(1f, fill = false),
                fontSize = 17.sp,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (song.isFavorite) {
                Spacer(Modifier.width(15.dp))
                Icon(
                    painter = painterResource(R.drawable.ion_heart),
                    contentDescription = "Favorite",
                    tint = SongbookColors.Pink,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (snippet != null) {
            Text(
                text = snippet,
                modifier = Modifier.padding(start = 38.dp, bottom = 6.dp),
                fontSize = 14.sp,
                color = SongbookColors.Charcoal.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}