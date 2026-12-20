package heh.atarijhn.cbm.presentation.lyrics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import heh.atarijhn.cbm.domain.SongPart
import heh.atarijhn.cbm.ui.theme.ChristianBodoMethaiTheme
import heh.atarijhn.cbm.ui.theme.SongbookColors

private val CommonChords = listOf(
    "C", "D", "E", "F", "G", "A", "B",
    "Cm","Dm","Em","Fm","Gm","Am","Bm",
)

/**
 * Full-screen editor dialog. Tap a lyric box, then tap a chord to drop `[C]` at the cursor.
 * Put each chord right before the word it sits over: `[C]Afa nwng [F]angkhou`
 */
@Composable
fun ChordEditorDialog(
    parts: List<SongPart>,
    onSave: (Map<Int, String>) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        ChordEditorContent(
            parts = parts,
            onSave = onSave,
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun ChordEditorContent(
    parts: List<SongPart>,
    onSave: (Map<Int, String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val fields = remember { parts.associate { it.position to mutableStateOf(TextFieldValue(it.text)) } }
    var focusedPosition by remember { mutableIntStateOf(parts.firstOrNull()?.position ?: 0) }

    fun insertChord(chord: String) {
        val state = fields[focusedPosition] ?: return
        val value = state.value
        val mark = "[$chord]"
        val start = value.selection.min
        state.value = TextFieldValue(
            text = value.text.replaceRange(start, value.selection.max, mark),
            selection = TextRange(start + mark.length),
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = SongbookColors.PeriwinkleBlue,
                        contentColor = Color.White,
                    ),
                ) { Text("Cancel") }
                Text(
                    text = "Add chords",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SongbookColors.Charcoal,
                )
                TextButton(onClick = { onSave(fields.mapValues { it.value.value.text }) },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = SongbookColors.PeriwinkleBlue,
                        contentColor = Color.White,
                    ),
                ) { Text("Save")
                }
            }

            Text(
                text = "Tap a box, then tap a chord to insert it at the cursor. " +
                        "A chord sits above the word right after its brackets, e.g. [C]Afa nwng [F]angkhou",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 14.sp,
                color = SongbookColors.Charcoal,
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(CommonChords) { chord ->
                    SuggestionChip(
                        onClick = { insertChord(chord) },
                        label = {
                            Text(
                                text = chord,
                                color = SongbookColors.Charcoal,
                                fontWeight = FontWeight.Normal,
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = SongbookColors.Charcoal,
                        ),
                    )
                }
            }

            TextButton(
                onClick = {
                    parts.forEach { fields[it.position]?.value = TextFieldValue(it.originalText) }
                },
                modifier = Modifier.padding(horizontal = 8.dp),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = SongbookColors.PeriwinkleBlue,
                    contentColor = Color.White,
                ),
            ) { Text("Remove all chords") }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(parts, key = { it.position }) { part ->
                    val state = fields.getValue(part.position)
                    OutlinedTextField(
                        value = state.value,
                        onValueChange = { state.value = it },
                        label = { Text(part.label) },
                        textStyle = LocalTextStyle.current.copy(color = SongbookColors.Charcoal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SongbookColors.Charcoal,
                            unfocusedTextColor = SongbookColors.Charcoal,
                            focusedBorderColor = SongbookColors.Charcoal,
                            unfocusedBorderColor = SongbookColors.Charcoal,
                            focusedLabelColor = SongbookColors.Charcoal,
                            unfocusedLabelColor = SongbookColors.Charcoal,
                            cursorColor = SongbookColors.Charcoal,
                        ),
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focusedPosition = part.position },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChordEditorContentPreview() {
    ChristianBodoMethaiTheme {
        ChordEditorContent(
            parts = listOf(
                SongPart(
                    position = 0,
                    label = "Verse 1",
                    text = "[C]Afa nwng [F]angkhou Boro rawni",
                    originalText = "Afa nwng angkhou Boro rawni",
                ),
                SongPart(
                    position = 1,
                    label = "Chorus",
                    text = "Khristoni [G]ungkhu nwng",
                    originalText = "Khristoni ungkhu nwng",
                ),
            ),
            onSave = {},
            onDismiss = {},
        )
    }
}
