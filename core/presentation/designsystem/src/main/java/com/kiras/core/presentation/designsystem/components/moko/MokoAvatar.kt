package com.kiras.core.presentation.designsystem.components.moko

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.MokoBelly
import com.kiras.core.presentation.designsystem.MokoBellyLight
import com.kiras.core.presentation.designsystem.MokoBlush
import com.kiras.core.presentation.designsystem.MokoBody
import com.kiras.core.presentation.designsystem.MokoBodyDark
import com.kiras.core.presentation.designsystem.MokoBodyLight
import com.kiras.core.presentation.designsystem.MokoBookCover
import com.kiras.core.presentation.designsystem.MokoFoot
import com.kiras.core.presentation.designsystem.MokoHeart
import com.kiras.core.presentation.designsystem.MokoHorn
import com.kiras.core.presentation.designsystem.MokoHornLight
import com.kiras.core.presentation.designsystem.MokoInk
import com.kiras.core.presentation.designsystem.MokoIris
import com.kiras.core.presentation.designsystem.MokoLimb
import com.kiras.core.presentation.designsystem.MokoMouth
import com.kiras.core.presentation.designsystem.MokoPage
import com.kiras.core.presentation.designsystem.MokoPageLine
import com.kiras.core.presentation.designsystem.MokoSleepMark
import com.kiras.core.presentation.designsystem.MokoSparkle
import com.kiras.core.presentation.designsystem.MokoSpot
import com.kiras.core.presentation.designsystem.MokoTongue
import com.kiras.core.presentation.designsystem.MokoTuft
import com.kiras.core.presentation.designsystem.MokoTuftLight

@Composable
fun MokoAvatar(
    mood: MokoMood,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .aspectRatio(200f / 220f)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
    ) {
        withTransform({ scale(size.width / 200f, size.height / 220f, pivot = Offset.Zero) }) {
            drawMoko(mood)
        }
    }
}

private fun DrawScope.drawMoko(mood: MokoMood) {
    drawTuft()
    drawHorns()
    if (mood.armPose() == MokoArmPose.SIDE) drawSideArms(lowered = false)
    if (mood.armPose() == MokoArmPose.SIDE_LOW) drawSideArms(lowered = true)
    if (mood.armPose() == MokoArmPose.RAISED) drawRaisedArms()
    drawFeet()
    drawBody()
    drawOval(
        brush = Brush.radialGradient(listOf(MokoBellyLight, MokoBelly), center = Offset(100f, 145f), radius = 50f),
        topLeft = Offset(56f, 134f),
        size = Size(88f, 64f)
    )
    drawCircle(MokoSpot.copy(alpha = 0.7f), radius = 5f, center = Offset(70f, 70f))
    drawCircle(MokoSpot.copy(alpha = 0.7f), radius = 4f, center = Offset(132f, 64f))
    drawCircle(MokoSpot.copy(alpha = 0.7f), radius = 3f, center = Offset(142f, 80f))
    drawBlush()
    drawEyes(mood)
    drawMouth(mood)
    when (mood) {
        MokoMood.STUDYING -> drawBook()
        MokoMood.CHEERING -> drawHeart()
        MokoMood.SLEEPY -> {
            drawFrontPaws(Offset(80f, 168f), Offset(120f, 168f))
            drawSleepMarks()
        }
        MokoMood.EXCITED, MokoMood.PROUD -> drawSparkles()
        else -> Unit
    }
}

private fun MokoMood.armPose(): MokoArmPose = when (this) {
    MokoMood.EXCITED, MokoMood.PROUD -> MokoArmPose.RAISED
    MokoMood.BORED -> MokoArmPose.SIDE_LOW
    MokoMood.STUDYING, MokoMood.CHEERING, MokoMood.SLEEPY -> MokoArmPose.FRONT
    else -> MokoArmPose.SIDE
}

private fun DrawScope.drawTuft() {
    val brush = Brush.verticalGradient(listOf(MokoTuftLight, MokoTuft), startY = 27f, endY = 43f)
    val left = Path().apply {
        moveTo(93f, 43f)
        cubicTo(89f, 37f, 91f, 31f, 96f, 32f)
        cubicTo(97.5f, 35.5f, 98f, 39f, 99f, 43f)
        close()
    }
    val middle = Path().apply {
        moveTo(96.5f, 43f)
        cubicTo(95f, 35f, 98.5f, 27f, 103.5f, 28f)
        cubicTo(103.5f, 32.5f, 102f, 37.5f, 103.5f, 43f)
        close()
    }
    val right = Path().apply {
        moveTo(101.5f, 43f)
        cubicTo(103.5f, 37f, 108f, 34.5f, 110.5f, 38f)
        cubicTo(108f, 39f, 106f, 41f, 106f, 44f)
        close()
    }
    drawPath(left, brush)
    drawPath(middle, brush)
    drawPath(right, brush)
}

private fun DrawScope.drawHorns() {
    val brush = Brush.verticalGradient(listOf(MokoHornLight, MokoHorn), startY = 14f, endY = 64f)
    val left = Path().apply {
        moveTo(58f, 64f)
        cubicTo(48f, 42f, 52f, 22f, 66f, 14f)
        cubicTo(70f, 30f, 78f, 46f, 84f, 58f)
        close()
    }
    val right = Path().apply {
        moveTo(142f, 64f)
        cubicTo(152f, 42f, 148f, 22f, 134f, 14f)
        cubicTo(130f, 30f, 122f, 46f, 116f, 58f)
        close()
    }
    drawPath(left, brush)
    drawPath(right, brush)
}

private fun DrawScope.drawLimb(center: Offset, radiusX: Float, radiusY: Float, degrees: Float) {
    rotate(degrees, pivot = center) {
        drawOval(
            color = MokoLimb,
            topLeft = Offset(center.x - radiusX, center.y - radiusY),
            size = Size(radiusX * 2, radiusY * 2)
        )
    }
}

private fun DrawScope.drawSideArms(lowered: Boolean) {
    if (lowered) {
        drawLimb(Offset(38f, 156f), 13f, 20f, -10f)
        drawLimb(Offset(162f, 156f), 13f, 20f, 10f)
    } else {
        drawLimb(Offset(36f, 146f), 14f, 20f, -25f)
        drawLimb(Offset(164f, 146f), 14f, 20f, 25f)
    }
}

private fun DrawScope.drawRaisedArms() {
    drawLimb(Offset(30f, 112f), 14f, 20f, 30f)
    drawLimb(Offset(170f, 112f), 14f, 20f, -30f)
}

private fun DrawScope.drawFrontPaws(left: Offset, right: Offset) {
    drawLimb(left, 12f, 14f, 0f)
    drawLimb(right, 12f, 14f, 0f)
}

private fun DrawScope.drawFeet() {
    drawOval(MokoFoot, topLeft = Offset(52f, 193f), size = Size(44f, 22f))
    drawOval(MokoFoot, topLeft = Offset(104f, 193f), size = Size(44f, 22f))
    listOf(66f, 78f, 122f, 134f).forEach { x ->
        drawOval(MokoBelly, topLeft = Offset(x - 4f, 197.5f), size = Size(8f, 5f))
    }
}

private fun DrawScope.drawBody() {
    val body = Path().apply {
        moveTo(100f, 38f)
        cubicTo(150f, 38f, 176f, 76f, 176f, 124f)
        cubicTo(176f, 176f, 144f, 202f, 100f, 202f)
        cubicTo(56f, 202f, 24f, 176f, 24f, 124f)
        cubicTo(24f, 76f, 50f, 38f, 100f, 38f)
        close()
    }
    val brush = Brush.radialGradient(
        colorStops = arrayOf(0f to MokoBodyLight, 0.55f to MokoBody, 1f to MokoBodyDark),
        center = Offset(85f, 90f),
        radius = 125f
    )
    drawPath(body, brush)
    val measure = PathMeasure().apply { setPath(body, false) }
    var distance = 0f
    var index = 0
    while (distance < measure.length) {
        val radius = if (index % 2 == 0) 3.4f else 2.6f
        drawCircle(brush = brush, radius = radius, center = measure.getPosition(distance))
        distance += 6.5f
        index++
    }
}

private fun DrawScope.drawBlush() {
    listOf(Offset(56f, 136f), Offset(144f, 136f)).forEach { center ->
        drawOval(
            brush = Brush.radialGradient(
                listOf(MokoBlush.copy(alpha = 0.85f), MokoBlush.copy(alpha = 0f)),
                center = center,
                radius = 14f
            ),
            topLeft = Offset(center.x - 14f, center.y - 9f),
            size = Size(28f, 18f)
        )
    }
}

private fun DrawScope.drawOpenEye(centerX: Float, extraSparkle: Boolean) {
    drawOval(MokoInk, topLeft = Offset(centerX - 17f, 90f), size = Size(34f, 40f))
    drawOval(MokoIris, topLeft = Offset(centerX - 12f, 109f), size = Size(24f, 18f))
    drawCircle(Color.White, radius = 6.5f, center = Offset(centerX + 6f, 102f))
    drawCircle(Color.White, radius = 3f, center = Offset(centerX - 6f, 121f))
    if (extraSparkle) drawCircle(Color.White, radius = 2f, center = Offset(centerX - 2f, 110f))
}

private fun DrawScope.drawCurve(from: Offset, control: Offset, to: Offset, width: Float, color: Color = MokoInk) {
    val path = Path().apply {
        moveTo(from.x, from.y)
        quadraticTo(control.x, control.y, to.x, to.y)
    }
    drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawEyes(mood: MokoMood) {
    when (mood) {
        MokoMood.HAPPY -> {
            drawOpenEye(72f, extraSparkle = false)
            drawOpenEye(128f, extraSparkle = false)
        }
        MokoMood.EXCITED -> {
            drawOpenEye(72f, extraSparkle = true)
            drawOpenEye(128f, extraSparkle = true)
        }
        MokoMood.CHEERING -> {
            drawCurve(Offset(56f, 88f), Offset(68f, 82f), Offset(84f, 90f), 3f)
            drawCurve(Offset(144f, 88f), Offset(132f, 82f), Offset(116f, 90f), 3f)
            drawOpenEye(72f, extraSparkle = true)
            drawOpenEye(128f, extraSparkle = true)
        }
        MokoMood.SURPRISED -> {
            drawCurve(Offset(56f, 86f), Offset(70f, 78f), Offset(84f, 86f), 3f)
            drawCurve(Offset(116f, 86f), Offset(130f, 78f), Offset(144f, 86f), 3f)
            listOf(72f, 128f).forEach { x ->
                drawOval(MokoInk, topLeft = Offset(x - 16f, 92f), size = Size(32f, 36f))
                drawCircle(Color.White, radius = 6f, center = Offset(x + 5f, 103f))
                drawCircle(Color.White, radius = 2.6f, center = Offset(x - 5f, 118f))
            }
        }
        MokoMood.PROUD -> {
            drawCurve(Offset(56f, 116f), Offset(72f, 96f), Offset(88f, 116f), 5f)
            drawCurve(Offset(112f, 116f), Offset(128f, 96f), Offset(144f, 116f), 5f)
        }
        MokoMood.SLEEPY -> {
            drawCurve(Offset(56f, 112f), Offset(72f, 124f), Offset(88f, 112f), 4f)
            drawCurve(Offset(112f, 112f), Offset(128f, 124f), Offset(144f, 112f), 4f)
        }
        MokoMood.BORED -> listOf(72f, 128f).forEach { x ->
            drawArc(
                color = MokoInk,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(x - 16f, 96f),
                size = Size(32f, 28f)
            )
            drawCircle(Color.White, radius = 3f, center = Offset(x + 6f, 114f))
            drawLine(MokoInk, Offset(x - 19f, 110f), Offset(x + 19f, 110f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
        MokoMood.STUDYING -> listOf(72f, 128f).forEach { x ->
            val eye = Path().apply {
                moveTo(x - 16f, 110f)
                quadraticTo(x, 106f, x + 16f, 110f)
                quadraticTo(x + 14f, 128f, x, 128f)
                quadraticTo(x - 14f, 128f, x - 16f, 110f)
                close()
            }
            drawPath(eye, MokoInk)
            drawCircle(Color.White, radius = 3.5f, center = Offset(x + 5f, 116f))
            drawCurve(Offset(x - 18f, 109f), Offset(x, 102f), Offset(x + 18f, 109f), 3f)
        }
    }
}

private fun DrawScope.drawCatMouth(offsetY: Float) {
    val path = Path().apply {
        moveTo(91f, 129f + offsetY)
        quadraticTo(95.5f, 135f + offsetY, 100f, 129.5f + offsetY)
        quadraticTo(104.5f, 135f + offsetY, 109f, 129f + offsetY)
    }
    drawPath(path, MokoMouth, style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawMouth(mood: MokoMood) {
    when (mood) {
        MokoMood.HAPPY, MokoMood.CHEERING -> drawCatMouth(offsetY = 0f)
        MokoMood.STUDYING -> drawCatMouth(offsetY = 7f)
        MokoMood.EXCITED, MokoMood.PROUD -> {
            val mouth = Path().apply {
                moveTo(93f, 128.5f)
                quadraticTo(100f, 130f, 107f, 128.5f)
                quadraticTo(106.5f, 140f, 100f, 140f)
                quadraticTo(93.5f, 140f, 93f, 128.5f)
                close()
            }
            val tongue = Path().apply {
                moveTo(95.5f, 136f)
                quadraticTo(100f, 132.5f, 104.5f, 136f)
                quadraticTo(103.5f, 140f, 100f, 140f)
                quadraticTo(96.5f, 140f, 95.5f, 136f)
                close()
            }
            drawPath(mouth, MokoMouth)
            drawPath(tongue, MokoTongue)
        }
        MokoMood.SURPRISED -> {
            drawOval(MokoMouth, topLeft = Offset(95.5f, 127.5f), size = Size(9f, 11f))
            drawOval(MokoTongue, topLeft = Offset(97.2f, 132.9f), size = Size(5.6f, 5.2f))
        }
        MokoMood.BORED -> {
            val path = Path().apply {
                moveTo(91f, 131f)
                quadraticTo(95.5f, 128f, 100f, 131f)
                quadraticTo(104.5f, 134f, 109f, 131f)
            }
            drawPath(path, MokoMouth, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
        }
        MokoMood.SLEEPY -> drawOval(MokoMouth, topLeft = Offset(96.5f, 130.5f), size = Size(7f, 9f))
    }
}

private fun DrawScope.drawBook() {
    val cover = Path().apply {
        moveTo(50f, 158f)
        quadraticTo(76f, 150f, 100f, 160f)
        quadraticTo(124f, 150f, 150f, 158f)
        lineTo(150f, 198f)
        quadraticTo(124f, 190f, 100f, 202f)
        quadraticTo(76f, 190f, 50f, 198f)
        close()
    }
    val leftPage = Path().apply {
        moveTo(55f, 158f)
        quadraticTo(78f, 152f, 100f, 161f)
        lineTo(100f, 196f)
        quadraticTo(78f, 188f, 55f, 193f)
        close()
    }
    val rightPage = Path().apply {
        moveTo(145f, 158f)
        quadraticTo(122f, 152f, 100f, 161f)
        lineTo(100f, 196f)
        quadraticTo(122f, 188f, 145f, 193f)
        close()
    }
    drawPath(cover, MokoBookCover)
    drawPath(leftPage, MokoPage)
    drawPath(rightPage, MokoPage)
    listOf(166f, 174f, 182f).forEach { y ->
        drawCurve(Offset(63f, y), Offset(78f, y - 4f), Offset(92f, y + 2f), 2f, MokoPageLine)
    }
    listOf(168f, 176f).forEach { y ->
        drawCurve(Offset(107f, y), Offset(122f, y - 6f), Offset(137f, y - 2f), 2f, MokoPageLine)
    }
    drawFrontPaws(Offset(50f, 176f), Offset(150f, 176f))
}

private fun DrawScope.drawHeart() {
    val heart = Path().apply {
        moveTo(100f, 196f)
        cubicTo(78f, 180f, 72f, 164f, 82f, 158f)
        cubicTo(90f, 153f, 100f, 164f, 100f, 164f)
        cubicTo(100f, 164f, 110f, 153f, 118f, 158f)
        cubicTo(128f, 164f, 122f, 180f, 100f, 196f)
        close()
    }
    drawPath(heart, MokoHeart)
    drawFrontPaws(Offset(74f, 172f), Offset(126f, 172f))
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float) {
    val inner = radius * 0.3f
    val sparkle = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(sparkle, MokoSparkle)
}

private fun DrawScope.drawSparkles() {
    drawSparkle(Offset(26f, 56f), 11f)
    drawSparkle(Offset(176f, 44f), 8f)
    drawSparkle(Offset(186f, 84f), 5f)
}

private fun DrawScope.drawSleepMarks() {
    val big = Path().apply {
        moveTo(150f, 28f)
        lineTo(162f, 28f)
        lineTo(150f, 42f)
        lineTo(162f, 42f)
    }
    val small = Path().apply {
        moveTo(167f, 10f)
        lineTo(175f, 10f)
        lineTo(167f, 19f)
        lineTo(175f, 19f)
    }
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(big, MokoSleepMark, style = stroke)
    drawPath(small, MokoSleepMark, style = stroke)
}

@Preview(showBackground = true)
@Composable
private fun MokoAvatarPreview() {
    JobTrackerTheme {
        MokoAvatar(mood = MokoMood.HAPPY, modifier = Modifier.width(200.dp))
    }
}
