package io.github.prateekthakur272.paperlite.presentation.screen.editor.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.domain.markdown.Fmt
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.presentation.theme.HighlightYellowBadge

@Composable
fun BottomToolBar(
    activeFormatMask: Int,
    activeBlockType: RichBlockType,
    accent: Color,
    onToggleFormat: (Int) -> Unit,
    onSetBlockType: (RichBlockType) -> Unit,
    onIndent: (Int) -> Unit,
    onImageClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 560.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
        ToolbarChip(
            label = "B",
            active = (activeFormatMask and Fmt.BOLD) != 0,
            accent = accent,
            fontWeight = FontWeight.ExtraBold,
            onClick = { onToggleFormat(Fmt.BOLD) }
        )
        ToolbarChip(
            label = "I",
            active = (activeFormatMask and Fmt.ITALIC) != 0,
            accent = accent,
            fontStyle = FontStyle.Italic,
            onClick = { onToggleFormat(Fmt.ITALIC) }
        )
        ToolbarChip(
            label = "S",
            active = (activeFormatMask and Fmt.STRIKE) != 0,
            accent = accent,
            textDecoration = TextDecoration.LineThrough,
            onClick = { onToggleFormat(Fmt.STRIKE) }
        )
        ToolbarChip(
            label = "H",
            active = (activeFormatMask and Fmt.MARK) != 0,
            accent = accent,
            badgeBg = HighlightYellowBadge,
            onClick = { onToggleFormat(Fmt.MARK) }
        )
        ToolbarChip(
            label = "`c`",
            active = (activeFormatMask and Fmt.CODE) != 0,
            accent = accent,
            fontFamily = FontFamily.Monospace,
            onClick = { onToggleFormat(Fmt.CODE) }
        )

        ToolbarDivider()

        ToolbarChip(
            label = "H1",
            active = activeBlockType == RichBlockType.H1,
            accent = accent,
            fontWeight = FontWeight.Bold,
            onClick = { onSetBlockType(RichBlockType.H1) }
        )
        ToolbarChip(
            label = "H2",
            active = activeBlockType == RichBlockType.H2,
            accent = accent,
            fontWeight = FontWeight.Bold,
            onClick = { onSetBlockType(RichBlockType.H2) }
        )
        ToolbarChip(
            label = "☐",
            active = activeBlockType == RichBlockType.TODO,
            accent = accent,
            onClick = { onSetBlockType(RichBlockType.TODO) }
        )
        ToolbarChip(
            label = "•",
            active = activeBlockType == RichBlockType.BULLET,
            accent = accent,
            fontWeight = FontWeight.Bold,
            onClick = { onSetBlockType(RichBlockType.BULLET) }
        )
        ToolbarChip(
            label = "1.",
            active = activeBlockType == RichBlockType.NUMBER,
            accent = accent,
            onClick = { onSetBlockType(RichBlockType.NUMBER) }
        )
        ToolbarChip(
            label = "❝",
            active = activeBlockType == RichBlockType.QUOTE,
            accent = accent,
            onClick = { onSetBlockType(RichBlockType.QUOTE) }
        )
        ToolbarChip(
            label = "</>",
            active = activeBlockType == RichBlockType.CODE,
            accent = accent,
            fontFamily = FontFamily.Monospace,
            onClick = { onSetBlockType(RichBlockType.CODE) }
        )

        if (activeBlockType.isList) {
            ToolbarDivider()
            ToolbarIconButton(
                iconRes = R.drawable.ic_indent_decrease,
                contentDescription = "Outdent",
                onClick = { onIndent(-1) }
            )
            ToolbarIconButton(
                iconRes = R.drawable.ic_indent_increase,
                contentDescription = "Indent",
                onClick = { onIndent(+1) }
            )
        }

        ToolbarDivider()

        ToolbarIconButton(
            iconRes = R.drawable.image,
            contentDescription = "Insert image",
            onClick = onImageClicked
        )
        }
    }
}

@Composable
private fun ToolbarIconButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .width(1.dp)
            .height(22.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    )
}

@Composable
private fun ToolbarChip(
    label: String,
    active: Boolean,
    accent: Color,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontStyle: FontStyle = FontStyle.Normal,
    fontFamily: FontFamily? = null,
    textDecoration: TextDecoration = TextDecoration.None,
    badgeBg: Color? = null,
    onClick: () -> Unit
) {
    val bg = when {
        active -> accent.copy(alpha = 0.2f)
        badgeBg != null -> badgeBg
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            fontFamily = fontFamily,
            textDecoration = textDecoration,
            color = if (active) accent else MaterialTheme.colorScheme.onSurface
        )
    }
}
