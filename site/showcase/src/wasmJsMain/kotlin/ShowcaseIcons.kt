import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import com.iquji.mobile.community.component.ui.IqujiLocalContentColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

internal enum class ShowcaseIconKind {
    Sun,
    Moon,
    Sparkle,
    Sliders,
    Home,
    Profile,
    Inbox,
    Star,
    Back,
    More,
    Minus,
    Plus,
}

/** 轻量矢量描边图标，确保 Web/Wasm 手机预览与原生渲染零缺字且线条统一。 */
@Composable
internal fun ShowcaseIcon(kind: ShowcaseIconKind, modifier: Modifier = Modifier) {
    val tint = IqujiLocalContentColor.current
    Canvas(modifier.size(18.dp)) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        when (kind) {
            ShowcaseIconKind.Sun -> {
                drawCircle(tint, radius = w * 0.21f, style = stroke)
                listOf(
                    Offset(w * 0.5f, h * 0.08f) to Offset(w * 0.5f, h * 0.18f),
                    Offset(w * 0.5f, h * 0.82f) to Offset(w * 0.5f, h * 0.92f),
                    Offset(w * 0.08f, h * 0.5f) to Offset(w * 0.18f, h * 0.5f),
                    Offset(w * 0.82f, h * 0.5f) to Offset(w * 0.92f, h * 0.5f),
                ).forEach { (start, end) ->
                    drawLine(tint, start, end, strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
            ShowcaseIconKind.Moon -> drawPath(
                Path().apply {
                    moveTo(w * 0.68f, h * 0.22f)
                    cubicTo(w * 0.35f, h * 0.24f, w * 0.24f, h * 0.58f, w * 0.48f, h * 0.78f)
                    cubicTo(w * 0.62f, h * 0.86f, w * 0.78f, h * 0.78f, w * 0.82f, h * 0.66f)
                    cubicTo(w * 0.62f, h * 0.68f, w * 0.50f, h * 0.44f, w * 0.68f, h * 0.22f)
                },
                color = tint,
                style = stroke,
            )
            ShowcaseIconKind.Sparkle -> drawPath(
                Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.60f, h * 0.40f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.60f, h * 0.60f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.40f, h * 0.60f)
                    lineTo(w * 0.14f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.40f)
                    close()
                },
                color = tint,
                style = stroke,
            )
            ShowcaseIconKind.Sliders -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.32f), Offset(w * 0.82f, h * 0.32f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.38f, h * 0.32f), style = stroke)
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.68f), style = stroke)
            }
            ShowcaseIconKind.Home -> drawPath(
                Path().apply {
                    moveTo(w * 0.18f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.82f, h * 0.46f)
                    moveTo(w * 0.26f, h * 0.42f)
                    lineTo(w * 0.26f, h * 0.82f)
                    lineTo(w * 0.74f, h * 0.82f)
                    lineTo(w * 0.74f, h * 0.42f)
                },
                color = tint,
                style = stroke,
            )
            ShowcaseIconKind.Profile -> {
                drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.33f), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(w * 0.22f, h * 0.82f)
                        cubicTo(w * 0.24f, h * 0.60f, w * 0.76f, h * 0.60f, w * 0.78f, h * 0.82f)
                    },
                    color = tint,
                    style = stroke,
                )
            }
            ShowcaseIconKind.Inbox -> {
                drawRect(tint, topLeft = Offset(w * 0.16f, h * 0.24f), size = Size(w * 0.68f, h * 0.52f), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(w * 0.18f, h * 0.28f)
                        lineTo(w * 0.50f, h * 0.55f)
                        lineTo(w * 0.82f, h * 0.28f)
                    },
                    color = tint,
                    style = stroke,
                )
            }
            ShowcaseIconKind.Star -> drawPath(
                Path().apply {
                    moveTo(w * 0.50f, h * 0.15f)
                    lineTo(w * 0.60f, h * 0.39f)
                    lineTo(w * 0.86f, h * 0.41f)
                    lineTo(w * 0.66f, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.84f)
                    lineTo(w * 0.50f, h * 0.70f)
                    lineTo(w * 0.28f, h * 0.84f)
                    lineTo(w * 0.34f, h * 0.58f)
                    lineTo(w * 0.14f, h * 0.41f)
                    lineTo(w * 0.40f, h * 0.39f)
                    close()
                },
                color = tint,
                style = stroke,
            )
            ShowcaseIconKind.Back -> drawPath(
                Path().apply {
                    moveTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.34f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.78f)
                },
                color = tint,
                style = stroke,
            )
            ShowcaseIconKind.More -> {
                drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.26f, h * 0.50f))
                drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.50f, h * 0.50f))
                drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.74f, h * 0.50f))
            }
            ShowcaseIconKind.Minus -> {
                drawLine(tint, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            ShowcaseIconKind.Plus -> {
                drawLine(tint, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.74f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
        }
    }
}
