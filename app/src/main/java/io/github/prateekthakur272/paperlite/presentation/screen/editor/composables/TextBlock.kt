package io.github.prateekthakur272.paperlite.presentation.screen.editor.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.AttrTextOps
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.EditorBlock

@Composable
fun RichTextBlock(
    block: EditorBlock.Text,
    numberLabel: Int,
    accent: Color,
    fontSizeSp: Float,
    findQuery: String,
    activeLocalMatch: Int,
    shouldFocus: Boolean,
    focusRequestToken: Int,
    showHint: Boolean,
    onFocus: () -> Unit,
    onValueChange: (TextFieldValue) -> Unit,
    onToggleTodo: () -> Unit,
    onEnterPressed: () -> Unit,
    onBackspaceAtStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    LaunchedEffect(shouldFocus, focusRequestToken) {
        if (shouldFocus) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val isCode = block.type == RichBlockType.CODE
    val isQuote = block.type == RichBlockType.QUOTE
    val isHeading = block.type == RichBlockType.H1 || block.type == RichBlockType.H2

    val baseStyle = when (block.type) {
        RichBlockType.H1 -> MaterialTheme.typography.headlineSmall.copy(
            fontSize = (fontSizeSp + 7f).sp,
            fontWeight = FontWeight.Bold,
            color = onSurface
        )
        RichBlockType.H2 -> MaterialTheme.typography.titleLarge.copy(
            fontSize = (fontSizeSp + 3f).sp,
            fontWeight = FontWeight.SemiBold,
            color = onSurface
        )
        RichBlockType.CODE -> MaterialTheme.typography.bodyMedium.copy(
            fontSize = (fontSizeSp - 1f).coerceAtLeast(11f).sp,
            fontFamily = FontFamily.Monospace,
            color = onSurface
        )
        RichBlockType.QUOTE -> MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            fontStyle = FontStyle.Italic,
            color = muted
        )
        RichBlockType.TODO -> MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            color = if (block.checked) muted else onSurface,
            textDecoration = if (block.checked) TextDecoration.LineThrough else TextDecoration.None
        )
        else -> MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            color = onSurface
        )
    }

    val visualTransformation = remember(
        block.marks,
        accent,
        codeBg,
        isCode,
        findQuery,
        activeLocalMatch
    ) {
        VisualTransformation { text ->
            val annotated: AnnotatedString = AttrTextOps.buildAnnotated(
                text = text.text,
                marks = block.marks,
                accent = accent,
                codeBg = codeBg,
                plainCode = isCode,
                findQuery = findQuery,
                activeMatchIndex = activeLocalMatch
            )
            TransformedText(annotated, OffsetMapping.Identity)
        }
    }

    val indentPadding = if (block.type.isList) (block.indent * 22).dp else 0.dp
    val topPad = if (isHeading) 10.dp else 3.dp
    val bottomPad = if (isHeading) 4.dp else 3.dp

    val containerModifier = modifier
        .fillMaxWidth()
        .padding(start = indentPadding, top = topPad, bottom = bottomPad)
        .then(
            when {
                isCode -> Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                isQuote -> Modifier
                    .drawBehind {
                        drawLine(
                            color = accent,
                            start = Offset(0f, 4f),
                            end = Offset(0f, size.height - 4f),
                            strokeWidth = 6f
                        )
                    }
                    .padding(start = 12.dp, top = 2.dp, bottom = 2.dp)
                else -> Modifier
            }
        )

    Row(
        modifier = containerModifier,
        verticalAlignment = if (isCode) Alignment.Top else Alignment.CenterVertically
    ) {
        when (block.type) {
            RichBlockType.BULLET -> {
                Text(
                    text = if (block.indent % 2 == 0) "•" else "◦",
                    style = baseStyle.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.width(20.dp)
                )
            }
            RichBlockType.NUMBER -> {
                Text(
                    text = "$numberLabel.",
                    style = baseStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            RichBlockType.TODO -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (block.checked) accent else Color.Transparent)
                        .border(
                            width = 1.6.dp,
                            color = if (block.checked) accent else muted.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(5.dp)
                        )
                        .clickable(onClick = onToggleTodo),
                    contentAlignment = Alignment.Center
                ) {
                    if (block.checked) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = "Checked",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
            else -> Unit
        }

        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = block.value,
                onValueChange = { incoming ->
                    // Intercept single newline on non-code blocks to split cleanly into a new block
                    if (!isCode && incoming.text.length == block.value.text.length + 1) {
                        val caret = incoming.selection.min
                        if (caret > 0 && incoming.text[caret - 1] == '\n') {
                            val stripped = incoming.text.removeRange(caret - 1, caret)
                            onValueChange(
                                incoming.copy(
                                    text = stripped,
                                    selection = androidx.compose.ui.text.TextRange(caret - 1)
                                )
                            )
                            onEnterPressed()
                            return@BasicTextField
                        }
                    }
                    onValueChange(incoming)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { if (it.isFocused) onFocus() }
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace) {
                            if (block.value.selection.collapsed && block.value.selection.start == 0) {
                                onBackspaceAtStart()
                                return@onPreviewKeyEvent true
                            }
                        }
                        false
                    },
                textStyle = baseStyle,
                cursorBrush = SolidColor(accent),
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(
                    imeAction = if (isCode) ImeAction.Default else ImeAction.Default
                ),
                keyboardActions = KeyboardActions(
                    onNext = { onEnterPressed() }
                )
            )

            if (block.value.text.isEmpty() && showHint) {
                val hint = when (block.type) {
                    RichBlockType.H1 -> "Heading 1"
                    RichBlockType.H2 -> "Heading 2"
                    RichBlockType.TODO -> "To-do item…"
                    RichBlockType.BULLET -> "List item…"
                    RichBlockType.NUMBER -> "Step…"
                    RichBlockType.QUOTE -> "Quote…"
                    RichBlockType.CODE -> "Code block…"
                    RichBlockType.PARAGRAPH -> "Start typing… (try # , - , [] , > )"
                }
                Text(
                    text = hint,
                    style = baseStyle,
                    color = muted.copy(alpha = 0.45f)
                )
            }
        }
    }
}
