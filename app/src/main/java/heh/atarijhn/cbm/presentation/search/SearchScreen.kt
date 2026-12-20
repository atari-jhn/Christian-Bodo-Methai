package heh.atarijhn.cbm.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.domain.SearchResult
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.presentation.components.AppBottomBar
import heh.atarijhn.cbm.presentation.components.BottomDestination
import heh.atarijhn.cbm.presentation.components.SongRow
import heh.atarijhn.cbm.ui.theme.SongbookColors
import heh.atarijhn.cbm.ui.theme.SongbookTypography

// ───────────────────────── Route (stateful) ─────────────────────────

@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onSongClick: (Long) -> Unit,
    onNavigate: (BottomDestination) -> Unit,
) {
    val results by viewModel.results.collectAsStateWithLifecycle()

    val history by viewModel.history.collectAsStateWithLifecycle()
    android.util.Log.d("SearchDebug", "4 screen has ${results.size} results")

    SearchScreen(
        query = viewModel.query,
        results = results,
        history = history,
        onQueryChange = viewModel::onQueryChange,
        onSongClick = { songId ->
            viewModel.onSongOpened(songId)
            onSongClick(songId)
        },
        onClearHistory = viewModel::onClearHistory,
        onNavigate = onNavigate,
    )
}

// ───────────────────────── Screen (stateless) ─────────────────────────

/** "Recent" label on the left, "Clear" on the right. */
@Composable
private fun HistoryHeader(onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 5.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Recent",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = SongbookColors.Charcoal.copy(alpha = 0.5f),
        )
        Text(
            text = "Clear",
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onClear)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = SongbookColors.PeriwinkleBlue,
        )
    }
}

@Composable
private fun ColumnScope.Hint(text: String) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(start = 32.dp, end = 32.dp, top = 48.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            color = SongbookColors.Charcoal.copy(alpha = 0.6f),
        )
    }
}

/** White pill with a periwinkle outline, a search icon, and a clear button once there is text. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    // Open the keyboard straight away when the box is empty.
    LaunchedEffect(Unit) {
        if (query.isEmpty()) runCatching { focusRequester.requestFocus() }
    }

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 17.sp, color = SongbookColors.Charcoal),
        cursorBrush = SolidColor(SongbookColors.PeriwinkleBlue),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .focusRequester(focusRequester),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(SongbookColors.White)
                    .border(2.dp, SongbookColors.PeriwinkleBlue, CircleShape)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ion_search_outline),
                    contentDescription = null,
                    tint = SongbookColors.PeriwinkleBlue,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Title, number or lyrics",
                            fontSize = 17.sp,
                            color = SongbookColors.Charcoal.copy(alpha = 0.45f),
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    Icon(
                        painter = painterResource(R.drawable.ion_close_outline),
                        contentDescription = "Clear search",
                        tint = SongbookColors.Charcoal,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onQueryChange("") },
                    )
                }
            }
        },
    )
}

@Composable
fun SearchScreen(
    query: String,
    results: List<SearchResult>,
    history: List<Song>,
    onQueryChange: (String) -> Unit,
    onSongClick: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onNavigate: (BottomDestination) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val historyState = rememberLazyListState()

    // Hide the keyboard once the user starts scrolling the results or the history.
    val scrolling = listState.isScrollInProgress || historyState.isScrollInProgress
    LaunchedEffect(scrolling) {
        if (scrolling) keyboard?.hide()
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar(selected = BottomDestination.Search, onSelect = onNavigate) },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .imePadding(),
        ) {
            Text(
                text = "Search",
                modifier = Modifier.padding(start = 16.dp, end = 30.dp, top = 12.dp, bottom = 18.dp),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = SongbookColors.Charcoal,
            )
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(12.dp))

            when {
                query.isBlank() -> if (history.isEmpty()) {
                    Hint("Search by title, number or lyrics.")
                } else {
                    LazyColumn(
                        state = historyState,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 11.dp),
                        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                    ) {
                        item { HistoryHeader(onClear = onClearHistory) }
                        items(history, key = { it.id }) { song ->
                            SongRow(
                                song = song,
                                contentColor = SongbookColors.Charcoal.copy(alpha = 0.5f),
                                onClick = { onSongClick(song.id) },
                            )
                        }
                    }
                }

                results.isEmpty() -> Hint("No songs found for \u201c${query.trim()}\u201d.")

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 11.dp),
                    // Room for the floating bottom bar so the last result can scroll above it.
                    contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                ) {
                    items(results, key = { it.song.id }) { result ->
                        SongRow(
                            song = result.song,
                            snippet = result.snippet,
                            onClick = { onSongClick(result.song.id) },
                        )
                    }
                }
            }
        }
    }
}

// ───────────────────────── Preview ─────────────────────────

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun SearchScreenPreview() {
    MaterialTheme(typography = SongbookTypography) {
        SearchScreen(
            query = "iswr",
            results = listOf(
                SearchResult(Song(1, 32, "Example Title", isFavorite = true)),
                SearchResult(Song(2, 54, "Another Title"), snippet = "A line of lyrics that matched"),
            ),
            onQueryChange = {},
            onSongClick = {},
            onNavigate = {},
            history = listOf(Song(3, 9, "Example Recent Title")),
            onClearHistory = {},
        )
    }
}