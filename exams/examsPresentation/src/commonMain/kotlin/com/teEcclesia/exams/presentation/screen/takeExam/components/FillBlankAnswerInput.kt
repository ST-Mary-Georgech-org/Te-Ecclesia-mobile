package com.teEcclesia.exams.presentation.screen.takeExam.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teEcclesia.designsystem.components.text.Text
import com.teEcclesia.designsystem.components.textField.CustomTextField
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.designsystem.utils.buildMixedCopticAnnotatedString
import com.teEcclesia.designsystem.utils.rememberCopticFontFamily
import com.teEcclesia.exams.presentation.screen.takeExam.TakeExamCopticTarget
import com.teEcclesia.exams.presentation.shared.components.copticFocusTarget
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.blank_number_label

private val DISPLAY_BLANK_REGEX = Regex("""\{\{(\d+)\}\}""")

@Composable
fun FillBlankAnswerInput(
    questionId: Long,
    questionText: String,
    blankIndices: List<Int>,
    blankAnswers: Map<Int, String>,
    isCopticKeyboardEnabled: Boolean,
    activeCopticTarget: TakeExamCopticTarget?,
    onBlankAnswerChange: (Int, String) -> Unit,
    onFocusBlank: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val copticFontFamily = rememberCopticFontFamily()
    val primaryColor = Theme.colorScheme.primary
    val numberColor = Theme.colorScheme.secondary
    val baseStyle = Theme.typography.bodyLarge.copy(lineHeight = 34.sp)
    val numberStyle = Theme.typography.labelSmall.copy(
        fontSize = 10.sp,
        lineHeight = 10.sp,
        fontWeight = FontWeight.Bold
    )
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val maxWidthPx = with(density) { maxWidth.roundToPx().coerceAtLeast(1) }
            val (annotatedText, inlineContent) = remember(
                questionText,
                blankAnswers,
                copticFontFamily,
                primaryColor,
                numberColor,
                baseStyle,
                numberStyle,
                maxWidthPx,
                density
            ) {
                buildFillBlankContent(
                    questionText = questionText,
                    blankAnswers = blankAnswers,
                    copticFontFamily = copticFontFamily,
                    primaryColor = primaryColor,
                    numberColor = numberColor,
                    baseStyle = baseStyle,
                    numberStyle = numberStyle,
                    maxWidthPx = maxWidthPx,
                    textMeasurer = textMeasurer,
                    density = density
                )
            }

            Text(
                text = annotatedText,
                style = baseStyle,
                color = Theme.colorScheme.onBackground,
                inlineContent = inlineContent
            )
        }

        blankIndices.forEach { blankIndex ->
            key(blankIndex) {
                CustomTextField(
                    value = blankAnswers[blankIndex].orEmpty(),
                    onValueChange = { onBlankAnswerChange(blankIndex, it) },
                    labelText = stringResource(Res.string.blank_number_label, blankIndex),
                    modifier = Modifier
                        .fillMaxWidth()
                        .copticFocusTarget(
                            isCopticKeyboardEnabled = isCopticKeyboardEnabled,
                            isActiveTarget = activeCopticTarget == TakeExamCopticTarget.BlankAnswer(
                                questionId = questionId,
                                blankIndex = blankIndex
                            ),
                            onFocused = { onFocusBlank(blankIndex) }
                        )
                )
            }
        }
    }
}

private fun buildFillBlankContent(
    questionText: String,
    blankAnswers: Map<Int, String>,
    copticFontFamily: FontFamily,
    primaryColor: Color,
    numberColor: Color,
    baseStyle: TextStyle,
    numberStyle: TextStyle,
    maxWidthPx: Int,
    textMeasurer: TextMeasurer,
    density: Density
): Pair<AnnotatedString, Map<String, InlineTextContent>> {
    val inlineMap = mutableMapOf<String, InlineTextContent>()
    val annotated = buildAnnotatedString {
        var lastIndex = 0
        for (match in DISPLAY_BLANK_REGEX.findAll(questionText)) {
            if (match.range.first > lastIndex) {
                val plainSegment = questionText.substring(lastIndex, match.range.first)
                append(buildMixedCopticAnnotatedString(plainSegment, copticFontFamily))
            }
            val blankIndex = match.groupValues[1].toIntOrNull()
            val answer = blankIndex?.let { blankAnswers[it]?.trim() }.orEmpty()
            if (blankIndex == null || answer.isEmpty()) {
                val placeholder = "--(${match.groupValues[1]})--"
                val start = length
                append(placeholder)
                addStyle(
                    style = SpanStyle(
                        color = primaryColor,
                        fontWeight = FontWeight.Medium
                    ),
                    start = start,
                    end = length
                )
            } else {
                val inlineId = "blank_$blankIndex"
                val answerStyle = baseStyle.copy(
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                val mixedAnswer = buildMixedCopticAnnotatedString(answer, copticFontFamily)
                val horizontalPaddingPx = with(density) { 4.dp.roundToPx() }
                val availableWidthPx = (maxWidthPx - horizontalPaddingPx).coerceAtLeast(1)
                val answerLayout = textMeasurer.measure(
                    text = mixedAnswer,
                    style = answerStyle,
                    constraints = Constraints(maxWidth = availableWidthPx)
                )
                val numberText = blankIndex.toString()
                val numberLayout = textMeasurer.measure(text = numberText, style = numberStyle)
                val widthSp = with(density) {
                    (maxOf(answerLayout.size.width, numberLayout.size.width) + horizontalPaddingPx)
                        .coerceAtMost(maxWidthPx)
                        .toSp()
                }
                val heightSp = with(density) {
                    (answerLayout.size.height + numberLayout.size.height).toSp()
                }
                inlineMap[inlineId] = InlineTextContent(
                    placeholder = Placeholder(
                        width = widthSp,
                        height = heightSp,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = numberText,
                            style = numberStyle,
                            color = numberColor,
                            modifier = Modifier.offset(y = 2.dp)
                        )
                        Text(
                            text = mixedAnswer,
                            style = answerStyle,
                            color = primaryColor
                        )
                    }
                }
                appendInlineContent(inlineId, alternateText = answer)
            }
            lastIndex = match.range.last + 1
        }
        if (lastIndex < questionText.length) {
            val tailSegment = questionText.substring(lastIndex)
            append(buildMixedCopticAnnotatedString(tailSegment, copticFontFamily))
        }
    }
    return annotated to inlineMap
}

@Preview
@Composable
private fun FillBlankAnswerInputPreview() {
    Theme {
        FillBlankAnswerInput(
            questionId = 1L,
            questionText = "تُصلّى صلاة {{1}} قبل تقديم {{2}}",
            blankIndices = listOf(1, 2),
            blankAnswers = mapOf(1 to "باكر"),
            isCopticKeyboardEnabled = false,
            activeCopticTarget = null,
            onBlankAnswerChange = { _, _ -> },
            onFocusBlank = {}
        )
    }
}
