package com.sendbird.calls.quickstart.groupcall.compose.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

// The colors of the groupcall-kotlin sample (res/values/colors.xml and its layouts).
val Purple = Color(0xFF742DDD)
val Background200 = Color(0xFFF0F0F0)
val Background300 = Color(0xFFA8A8A8)
val Background500 = Color(0xFF2C2C2C)
val RoomBackground = Color(0xFF161616)
val OnLight01 = Color(0xE1000000)
val OnLight02 = Color(0x80000000)
val OnLight03 = Color(0x61000000)
val OnLight04 = Color(0x1E000000)
val OnDark01 = Color(0xE1FFFFFF)
val Overlay01 = Color(0x8C000000)
val Error = Color(0xFFE53157)

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
)

/**
 * Text that is laid out like a `TextView`: 14sp with no extra letter spacing or line height,
 * with the font padding and the same line breaking, so that texts take the same space as in groupcall-kotlin.
 */
private val ViewTextStyle = TextStyle(
    fontSize = 14.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineBreak = LineBreak.Paragraph,
)

/** The sample has a light UI only, like the groupcall-kotlin sample. */
@Composable
fun SendbirdGroupCallTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors) {
        CompositionLocalProvider(LocalTextStyle provides ViewTextStyle, content = content)
    }
}
