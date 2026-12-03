package com.teEcclesia.designsystem.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import org.jetbrains.compose.resources.Font
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.cs_ava_veni_regular

fun isCopticChar(ch: Char): Boolean {
    return ch in '\u2C80'..'\u2CFF' || ch in '\u03E2'..'\u03EF'
}

fun isCopticCombiningChar(ch: Char): Boolean {
    return ch in '\u0300'..'\u036F' || ch in '\uFE24'..'\uFE26'
}

fun containsCoptic(text: String): Boolean {
    return text.any(::isCopticChar)
}

@Composable
fun rememberCopticFontFamily(): FontFamily {
    val copticRegular = Font(resource = Res.font.cs_ava_veni_regular, weight = FontWeight.Normal)
    return remember(copticRegular) {
        FontFamily(copticRegular)
    }
}

fun buildMixedCopticAnnotatedString(
    text: String,
    copticFontFamily: FontFamily
): AnnotatedString {
    if (!containsCoptic(text)) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        applyCopticSpans(text, copticFontFamily)
    }
}

private fun AnnotatedString.Builder.applyCopticSpans(
    text: String,
    copticFontFamily: FontFamily
) {
    val spanStyle = SpanStyle(fontFamily = copticFontFamily)
    var index = 0
    while (index < text.length) {
        if (isCopticChar(text[index])) {
            val start = index
            index++
            while (index < text.length && (isCopticChar(text[index]) || isCopticCombiningChar(text[index]))) {
                index++
            }
            addStyle(style = spanStyle, start = start, end = index)
        } else {
            index++
        }
    }
}

data class CopticVisualTransformation(
    private val copticFontFamily: FontFamily
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val transformed = if (!containsCoptic(text.text)) {
            text
        } else {
            buildAnnotatedString {
                append(text)
                applyCopticSpans(text.text, copticFontFamily)
            }
        }
        return TransformedText(
            text = transformed,
            offsetMapping = OffsetMapping.Identity
        )
    }
}
