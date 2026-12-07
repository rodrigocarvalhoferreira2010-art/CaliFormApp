package com.example.caliform.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextPrimary

@Composable
fun CaliformBrandWordmark(
    fontSize: TextUnit = 22.sp,
    letterSpacing: TextUnit = 0.5.sp,
    caliColor: Color = CaliTextPrimary,
    formColor: Color = CaliTextAccentRed,
    suffix: String = "",
    suffixColor: Color = caliColor,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Normal,
                    color = caliColor
                )
            ) {
                append("Cali")
            }
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.ExtraBold,
                    color = formColor
                )
            ) {
                append("Form")
            }
            if (suffix.isNotEmpty()) {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Medium,
                        color = suffixColor
                    )
                ) {
                    append(suffix)
                }
            }
        },
        fontSize = fontSize,
        letterSpacing = letterSpacing,
        maxLines = 1,
        modifier = modifier
    )
}
