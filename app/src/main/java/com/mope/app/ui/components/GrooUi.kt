package com.mope.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooBlueWash
import com.mope.app.ui.theme.GrooField
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooLine
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooPlaceholder
import com.mope.app.ui.theme.GrooSky
import com.mope.app.ui.theme.GrooWhite

@Composable
fun GrooIcon(icon: Int, description: String?, size: Dp = 22.dp, tint: Color = GrooInk, modifier: Modifier = Modifier) {
    Icon(painterResource(icon), description, modifier.size(size), tint = tint)
}

fun Modifier.quietClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = clickable(
    interactionSource = null,
    indication = null,
    enabled = enabled,
    onClick = onClick,
)

@Composable
fun GrooHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onBack != null) GrooIcon(com.mope.app.R.drawable.ic_chevron_left, "뒤로", 22.dp, modifier = Modifier.quietClick(onClick = onBack))
        Text(title, modifier = Modifier.weight(1f), color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        if (action != null && onAction != null) {
            Text(action, color = GrooMuted, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onAction))
        }
    }
}

@Composable
fun GrooLabel(text: String) {
    Text(text, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
}

@Composable
fun GrooTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minHeight: Dp = 52.dp,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailing: @Composable (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        textStyle = androidx.compose.ui.text.TextStyle(color = GrooInk, fontSize = 14.sp, lineHeight = 22.sp),
        cursorBrush = SolidColor(GrooBlue),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = minHeight)
                    .border(1.dp, GrooLine, shape).background(GrooWhite, shape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, color = GrooPlaceholder, fontSize = 14.sp)
                    inner()
                }
                trailing?.invoke()
            }
        },
    )
}

@Composable
fun GrooSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier.fillMaxWidth().height(50.dp).clip(shape).background(GrooField)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GrooIcon(com.mope.app.R.drawable.ic_search, null, 20.dp, GrooMuted)
        if (onClick != null) {
            Text(placeholder, color = GrooMuted, fontSize = 14.sp, modifier = Modifier.weight(1f))
        } else {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = GrooInk, fontSize = 14.sp),
                cursorBrush = SolidColor(GrooBlue),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(placeholder, color = GrooMuted, fontSize = 14.sp)
                        inner()
                    }
                },
            )
            if (value.isNotEmpty()) {
                GrooIcon(com.mope.app.R.drawable.ic_circle_x, "지우기", 17.dp, GrooMuted, Modifier.quietClick { onValueChange("") })
            }
        }
    }
}

@Composable
fun GrooButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, leading: @Composable (() -> Unit)? = null) {
    val color = if (enabled) GrooBlue else GrooBlue.copy(alpha = 0.45f)
    Row(
        modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(12.dp)).background(color).clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Text(text, color = GrooWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun GrooOutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.height(54.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, GrooLine, RoundedCornerShape(12.dp))
            .background(GrooWhite).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun RecommendCount(count: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        GrooIcon(com.mope.app.R.drawable.ic_heart, "추천", 13.dp, GrooMuted)
        Text("추천 $count", color = GrooMuted, fontSize = 11.sp, maxLines = 1, softWrap = false)
    }
}

data class EmptyHint(val icon: Int, val title: String, val body: String)

@Composable
fun GrooEmptyState(
    icon: Int,
    title: String,
    body: String,
    hints: List<EmptyHint>,
    action: String,
    onAction: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(GrooWhite).padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(72.dp).clip(CircleShape).background(GrooSky), contentAlignment = Alignment.Center) {
                GrooIcon(icon, null, 32.dp, GrooBlue)
            }
            Text(title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
            Text(body, color = GrooMuted, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        }
        hints.forEach { hint ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GrooWhite).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(GrooSky), contentAlignment = Alignment.Center) {
                    GrooIcon(hint.icon, null, 18.dp, GrooBlue)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(hint.title, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(hint.body, color = GrooMuted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        if (action.isNotEmpty()) GrooButton(action, onAction)
    }
}

@Composable
fun GrooBadge(text: String, background: Color = GrooBlueWash, content: Color = GrooBlue) {
    Text(
        text,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(background).padding(horizontal = 9.dp, vertical = 4.dp),
        color = content,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
    )
}

@Composable
fun UnderlineTabs(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items.forEachIndexed { index, label ->
                UnderlineTab(label, index == selected) { onSelect(index) }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(GrooLine))
    }
}

@Composable
fun SortMenu(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.quietClick { open = true }, verticalAlignment = Alignment.CenterVertically) {
            Text(selected, color = GrooMuted, fontSize = 11.sp)
            GrooIcon(com.mope.app.R.drawable.ic_chevron_down, "정렬", 13.dp, GrooMuted)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = GrooWhite) {
            options.forEach { option ->
                val active = option == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            option,
                            color = if (active) GrooBlue else GrooInk,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                        )
                    },
                    onClick = {
                        onSelect(option)
                        open = false
                    },
                )
            }
        }
    }
}

fun compareKorean(left: String, right: String): Int =
    java.text.Collator.getInstance(java.util.Locale.KOREAN).compare(left, right)

@Composable
private fun UnderlineTab(label: String, active: Boolean, onClick: () -> Unit) {
    var textWidth by remember(label) { mutableIntStateOf(0) }
    Column(
        Modifier.quietClick(onClick = onClick).padding(top = 13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            label,
            color = if (active) GrooBlue else GrooMuted,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { textWidth = it.size.width },
        )
        Box(
            Modifier
                .width(with(LocalDensity.current) { textWidth.toDp() })
                .height(3.dp)
                .background(if (active) GrooBlue else Color.Transparent, RoundedCornerShape(3.dp)),
        )
    }
}

@Composable
fun GrooScreen(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().background(GrooBackground), content = content)
}

fun clubKind(category: String): String = when (category) {
    "문화" -> "중앙동아리"
    "학술" -> "과/단과대 동아리"
    "운동" -> "소모임"
    else -> category
}

fun focusLabel(focus: String): String = if (focus == "학술") "학술동아리" else "취미동아리"

fun recruitStatusLabel(recruiting: Boolean): String = if (recruiting) "모집 중" else "모집 마감"

fun categoryForKind(kind: String?): String? = when (kind) {
    "중앙동아리" -> "문화"
    "과/단과대 동아리" -> "학술"
    "소모임" -> "운동"
    null, "전체" -> null
    else -> kind
}

@Composable
fun MetaText(text: String, size: TextUnit = 11.sp, color: Color = GrooMuted) {
    Text(text, color = color, fontSize = size, lineHeight = 16.sp)
}
