package com.meowplay.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The eight Sugar moods from the iOS mascot. */
enum class MascotMood { HAPPY, CURIOUS, WINK, SLEEPY, SHOCKED, SMUG, EATING, LOVE }

private val FurLight = Color(0xFFF7F4EF)
private val FurSilver = Color(0xFFC9C8D3)
private val FurTip = Color(0xFFA7A6B0)
private val FurOutline = Color(0xFF9E9DAA)
private val EarPink = Color(0xFFF4B6C4)
private val EyeCopper = Color(0xFFE3A33C)
private val EyeDark = Color(0xFF4A3B33)
private val NosePink = Color(0xFFF4A9B8)
private val BlushPink = Color(0xFFFFB3C6)
private val HeartPink = Color(0xFFFF6F91)

/** A vector drawing of Sugar, the silver-shaded British Shorthair mascot. */
@Composable
fun SugarMascot(mood: MascotMood, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        drawSugar(mood)
    }
}

private fun DrawScope.drawSugar(mood: MascotMood) {
    val w = this.size.width
    val h = this.size.height
    val faceCenter = Offset(0.5f * w, 0.57f * h)
    val faceRadius = 0.36f * w

    // Ears (outer + inner)
    val leftEar = Path().apply {
        moveTo(0.20f * w, 0.30f * h)
        lineTo(0.22f * w, 0.05f * h)
        lineTo(0.43f * w, 0.20f * h)
        close()
    }
    val rightEar = Path().apply {
        moveTo(0.80f * w, 0.30f * h)
        lineTo(0.78f * w, 0.05f * h)
        lineTo(0.57f * w, 0.20f * h)
        close()
    }
    drawPath(leftEar, FurSilver)
    drawPath(rightEar, FurSilver)
    val leftInner = Path().apply {
        moveTo(0.25f * w, 0.25f * h)
        lineTo(0.26f * w, 0.12f * h)
        lineTo(0.37f * w, 0.21f * h)
        close()
    }
    val rightInner = Path().apply {
        moveTo(0.75f * w, 0.25f * h)
        lineTo(0.74f * w, 0.12f * h)
        lineTo(0.63f * w, 0.21f * h)
        close()
    }
    drawPath(leftInner, EarPink)
    drawPath(rightInner, EarPink)
    drawPath(leftEar, FurOutline, style = Stroke(width = 0.022f * w, cap = StrokeCap.Round))
    drawPath(rightEar, FurOutline, style = Stroke(width = 0.022f * w, cap = StrokeCap.Round))

    // Round face with soft top-down silver shading
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(FurTip.copy(alpha = 0.85f), FurSilver.copy(alpha = 0.55f), FurLight),
            startY = faceCenter.y - faceRadius,
            endY = faceCenter.y + faceRadius,
        ),
        radius = faceRadius,
        center = faceCenter,
    )
    drawCircle(color = FurOutline, radius = faceRadius, center = faceCenter, style = Stroke(width = 0.022f * w))

    // Cheeks
    drawOval(
        color = BlushPink.copy(alpha = 0.55f),
        topLeft = Offset(0.20f * w, 0.63f * h),
        size = Size(0.14f * w, 0.075f * h),
    )
    drawOval(
        color = BlushPink.copy(alpha = 0.55f),
        topLeft = Offset(0.66f * w, 0.63f * h),
        size = Size(0.14f * w, 0.075f * h),
    )

    val eyeY = 0.55f * h
    val leftEyeX = 0.375f * w
    val rightEyeX = 0.625f * w
    val eyeR = 0.062f * w

    when (mood) {
        MascotMood.HAPPY -> {
            drawHappyEye(leftEyeX, eyeY, 0.15f * w)
            drawHappyEye(rightEyeX, eyeY, 0.15f * w)
        }
        MascotMood.CURIOUS -> {
            drawOpenEye(leftEyeX, eyeY, eyeR * 1.15f, extraSparkle = true)
            drawOpenEye(rightEyeX, eyeY, eyeR * 1.15f, extraSparkle = true)
        }
        MascotMood.WINK -> {
            drawOpenEye(leftEyeX, eyeY, eyeR)
            drawHappyEye(rightEyeX, eyeY, 0.15f * w)
        }
        MascotMood.SLEEPY -> {
            drawSleepyEye(leftEyeX, eyeY, 0.14f * w)
            drawSleepyEye(rightEyeX, eyeY, 0.14f * w)
        }
        MascotMood.SHOCKED -> {
            drawRoundEye(leftEyeX, eyeY, eyeR * 1.25f)
            drawRoundEye(rightEyeX, eyeY, eyeR * 1.25f)
        }
        MascotMood.SMUG -> {
            drawSleepyEye(leftEyeX, eyeY, 0.15f * w)
            drawSleepyEye(rightEyeX, eyeY, 0.15f * w)
        }
        MascotMood.EATING -> {
            drawHappyEye(leftEyeX, eyeY, 0.15f * w)
            drawHappyEye(rightEyeX, eyeY, 0.15f * w)
        }
        MascotMood.LOVE -> {
            drawHeartEye(leftEyeX, eyeY, 0.085f * w)
            drawHeartEye(rightEyeX, eyeY, 0.085f * w)
        }
    }

    // Nose (brick pink triangle)
    val nose = Path().apply {
        moveTo(0.455f * w, 0.645f * h)
        lineTo(0.545f * w, 0.645f * h)
        lineTo(0.5f * w, 0.695f * h)
        close()
    }
    drawPath(nose, NosePink)

    // Mouth: small "w" curve under the nose
    val mouthStroke = Stroke(width = 0.02f * w, cap = StrokeCap.Round)
    drawArc(
        color = EyeDark.copy(alpha = 0.75f),
        startAngle = 20f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(0.43f * w, 0.665f * h),
        size = Size(0.07f * w, 0.055f * h),
        style = mouthStroke,
    )
    drawArc(
        color = EyeDark.copy(alpha = 0.75f),
        startAngle = 30f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(0.50f * w, 0.665f * h),
        size = Size(0.07f * w, 0.055f * h),
        style = mouthStroke,
    )

    if (mood == MascotMood.EATING) {
        // A little salmon treat peeking out
        drawOval(
            color = Color(0xFFFF9E7A),
            topLeft = Offset(0.475f * w, 0.715f * h),
            size = Size(0.06f * w, 0.035f * h),
        )
    }
    if (mood == MascotMood.CURIOUS || mood == MascotMood.SHOCKED) {
        drawCircle(color = EyeDark.copy(alpha = 0.8f), radius = 0.02f * w, center = Offset(0.5f * w, 0.74f * h))
    }

    // Whiskers
    val whisker = Stroke(width = 0.012f * w, cap = StrokeCap.Round)
    val whiskerColor = FurOutline.copy(alpha = 0.6f)
    drawLine(whiskerColor, Offset(0.16f * w, 0.64f * h), Offset(0.05f * w, 0.62f * h), whisker.width, StrokeCap.Round)
    drawLine(whiskerColor, Offset(0.17f * w, 0.69f * h), Offset(0.06f * w, 0.71f * h), whisker.width, StrokeCap.Round)
    drawLine(whiskerColor, Offset(0.84f * w, 0.64f * h), Offset(0.95f * w, 0.62f * h), whisker.width, StrokeCap.Round)
    drawLine(whiskerColor, Offset(0.83f * w, 0.69f * h), Offset(0.94f * w, 0.71f * h), whisker.width, StrokeCap.Round)
}

private fun DrawScope.drawOpenEye(cx: Float, cy: Float, r: Float, extraSparkle: Boolean = false) {
    drawCircle(color = EyeCopper, radius = r, center = Offset(cx, cy))
    drawCircle(color = EyeDark, radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.22f))
    // Vertical pupil
    drawOval(
        color = EyeDark,
        topLeft = Offset(cx - r * 0.28f, cy - r * 0.62f),
        size = Size(r * 0.56f, r * 1.24f),
    )
    drawCircle(color = Color.White, radius = r * 0.28f, center = Offset(cx + r * 0.36f, cy - r * 0.4f))
    if (extraSparkle) {
        drawCircle(color = Color.White, radius = r * 0.14f, center = Offset(cx - r * 0.38f, cy + r * 0.3f))
    }
}

private fun DrawScope.drawRoundEye(cx: Float, cy: Float, r: Float) {
    drawCircle(color = Color.White, radius = r, center = Offset(cx, cy))
    drawCircle(color = EyeDark, radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.2f))
    drawCircle(color = EyeDark, radius = r * 0.42f, center = Offset(cx, cy))
    drawCircle(color = Color.White, radius = r * 0.16f, center = Offset(cx + r * 0.18f, cy - r * 0.18f))
}

private fun DrawScope.drawHappyEye(cx: Float, cy: Float, width: Float) {
    val topLeft = Offset(cx - width / 2f, cy - width * 0.3f)
    drawArc(
        color = EyeDark,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = topLeft,
        size = Size(width, width * 0.8f),
        style = Stroke(width = width * 0.16f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawSleepyEye(cx: Float, cy: Float, width: Float) {
    val topLeft = Offset(cx - width / 2f, cy - width * 0.3f)
    drawArc(
        color = EyeDark,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = topLeft,
        size = Size(width, width * 0.7f),
        style = Stroke(width = width * 0.16f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawHeartEye(cx: Float, cy: Float, r: Float) {
    drawCircle(color = HeartPink, radius = r * 0.55f, center = Offset(cx - r * 0.42f, cy - r * 0.22f))
    drawCircle(color = HeartPink, radius = r * 0.55f, center = Offset(cx + r * 0.42f, cy - r * 0.22f))
    val path = Path().apply {
        moveTo(cx - r * 0.9f, cy)
        lineTo(cx + r * 0.9f, cy)
        lineTo(cx, cy + r * 1.05f)
        close()
    }
    drawPath(path, HeartPink)
}
