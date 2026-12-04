package com.iquji.mobile.community.component.shape

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** 连续曲率平滑圆角预设强度；数值越大，直线边进入圆弧的曲率过渡越柔和。 */
public enum class CornerSmoothing(public val factor: Float) {
    /** 无平滑过渡，退化为标准圆弧圆角。 */
    None(0f),

    /** 轻微曲率过渡，适合紧凑型标签或小徽标。 */
    Subtle(0.35f),

    /** 均衡默认平滑度，兼具干练线条与柔和边角。 */
    Standard(0.6f),

    /** 接近移动端系统面板与浮层的顺滑超椭圆曲率。 */
    Continuous(0.8f),
}

/** 四个边角独立的圆角半径集合。 */
@Immutable
public data class SmoothCornerRadii(
    val topStart: Dp = 0.dp,
    val topEnd: Dp = 0.dp,
    val bottomEnd: Dp = 0.dp,
    val bottomStart: Dp = 0.dp,
) {
    public constructor(all: Dp) : this(all, all, all, all)
}

/**
 * 连续曲率平滑圆角形状（Squircle / G2 近似）。
 *
 * 通过在边角切入端延长三次贝塞尔控制柄距离，减轻普通圆形倒角在直边交接处产生的突兀折点，
 * 当 `smoothing` 接近 0 时自动退化为原生 `Outline.Rounded` 以保持轻量渲染路径。
 */
@Immutable
public class SmoothRoundedCornerShape(
    public val topStart: Dp = 0.dp,
    public val topEnd: Dp = 0.dp,
    public val bottomEnd: Dp = 0.dp,
    public val bottomStart: Dp = 0.dp,
    public val smoothing: Float = CornerSmoothing.Standard.factor,
) : Shape {

    public constructor(
        radius: Dp,
        smoothing: Float = CornerSmoothing.Standard.factor,
    ) : this(radius, radius, radius, radius, smoothing)

    public constructor(
        radii: SmoothCornerRadii,
        smoothing: Float = CornerSmoothing.Standard.factor,
    ) : this(
        topStart = radii.topStart,
        topEnd = radii.topEnd,
        bottomEnd = radii.bottomEnd,
        bottomStart = radii.bottomStart,
        smoothing = smoothing,
    )

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect.Zero)
        }
        val smooth = smoothing.coerceIn(0f, 1f)
        val raw = with(density) {
            if (layoutDirection == LayoutDirection.Ltr) {
                floatArrayOf(topStart.toPx(), topEnd.toPx(), bottomEnd.toPx(), bottomStart.toPx())
            } else {
                floatArrayOf(topEnd.toPx(), topStart.toPx(), bottomStart.toPx(), bottomEnd.toPx())
            }
        }
        val clamped = clampRadiiToBounds(size.width, size.height, raw[0], raw[1], raw[2], raw[3])
        val tl = clamped[0]
        val tr = clamped[1]
        val br = clamped[2]
        val bl = clamped[3]

        if (tl <= 0f && tr <= 0f && br <= 0f && bl <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        if (smooth <= 0.01f) {
            return Outline.Rounded(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    topLeftCornerRadius = CornerRadius(tl),
                    topRightCornerRadius = CornerRadius(tr),
                    bottomRightCornerRadius = CornerRadius(br),
                    bottomLeftCornerRadius = CornerRadius(bl),
                ),
            )
        }
        return Outline.Generic(buildSmoothPath(size.width, size.height, tl, tr, br, bl, smooth))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothRoundedCornerShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }

    override fun toString(): String =
        "SmoothRoundedCornerShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, bottomStart=$bottomStart, smoothing=$smoothing)"
}

/** 构造全圆/胶囊平滑形状；当尺寸退化为正方形时呈圆形，长方形时呈对称半圆胶囊。 */
public val PillSmoothShape: Shape = SmoothRoundedCornerShape(radius = 999.dp, smoothing = CornerSmoothing.Subtle.factor)

internal fun clampRadiiToBounds(
    width: Float,
    height: Float,
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
): FloatArray {
    var rTL = tl.coerceAtLeast(0f)
    var rTR = tr.coerceAtLeast(0f)
    var rBR = br.coerceAtLeast(0f)
    var rBL = bl.coerceAtLeast(0f)

    var scale = 1f
    if (rTL + rTR > width && rTL + rTR > 0f) scale = min(scale, width / (rTL + rTR))
    if (rBL + rBR > width && rBL + rBR > 0f) scale = min(scale, width / (rBL + rBR))
    if (rTL + rBL > height && rTL + rBL > 0f) scale = min(scale, height / (rTL + rBL))
    if (rTR + rBR > height && rTR + rBR > 0f) scale = min(scale, height / (rTR + rBR))

    if (scale < 1f) {
        rTL *= scale
        rTR *= scale
        rBR *= scale
        rBL *= scale
    }
    return floatArrayOf(rTL, rTR, rBR, rBL)
}

internal data class SquircleHandles(
    val tlX: Float,
    val tlY: Float,
    val trX: Float,
    val trY: Float,
    val brX: Float,
    val brY: Float,
    val blX: Float,
    val blY: Float,
    val kappaRatio: Float,
)

internal fun computeSquircleHandles(
    w: Float,
    h: Float,
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
    smoothing: Float,
): SquircleHandles {
    val topHalfLeft = if (tl + tr > 0f) w * (tl / (tl + tr)) else w * 0.5f
    val topHalfRight = w - topHalfLeft
    val bottomHalfRight = if (br + bl > 0f) w * (br / (br + bl)) else w * 0.5f
    val bottomHalfLeft = w - bottomHalfRight
    val rightHalfTop = if (tr + br > 0f) h * (tr / (tr + br)) else h * 0.5f
    val rightHalfBottom = h - rightHalfTop
    val leftHalfBottom = if (bl + tl > 0f) h * (bl / (bl + tl)) else h * 0.5f
    val leftHalfTop = h - leftHalfBottom

    val factor = 1f + smoothing * 0.45f
    val kRatio = 0.5522848f * (1f - smoothing * 0.18f)

    return SquircleHandles(
        tlX = min(topHalfLeft, tl * factor),
        tlY = min(leftHalfTop, tl * factor),
        trX = min(topHalfRight, tr * factor),
        trY = min(rightHalfTop, tr * factor),
        brX = min(bottomHalfRight, br * factor),
        brY = min(rightHalfBottom, br * factor),
        blX = min(bottomHalfLeft, bl * factor),
        blY = min(leftHalfBottom, bl * factor),
        kappaRatio = kRatio,
    )
}

private fun buildSmoothPath(
    w: Float,
    h: Float,
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
    smoothing: Float,
): Path {
    // 每条半边独立计算不重叠的最大切入长度，并在拐角控制柄处按 kappa + smooth 权重平滑收敛。
    val handles = computeSquircleHandles(w, h, tl, tr, br, bl, smoothing)
    val kRatio = handles.kappaRatio

    return Path().apply {
        moveTo(handles.tlX, 0f)
        lineTo(w - handles.trX, 0f)
        if (tr > 0f) {
            cubicTo(w - handles.trX + tr * kRatio, 0f, w, handles.trY - tr * kRatio, w, handles.trY)
        } else {
            lineTo(w, 0f)
        }
        lineTo(w, h - handles.brY)
        if (br > 0f) {
            cubicTo(w, h - handles.brY + br * kRatio, w - handles.brX + br * kRatio, h, w - handles.brX, h)
        } else {
            lineTo(w, h)
        }
        lineTo(handles.blX, h)
        if (bl > 0f) {
            cubicTo(handles.blX - bl * kRatio, h, 0f, h - handles.blY + bl * kRatio, 0f, h - handles.blY)
        } else {
            lineTo(0f, h)
        }
        lineTo(0f, handles.tlY)
        if (tl > 0f) {
            cubicTo(0f, handles.tlY - tl * kRatio, handles.tlX - tl * kRatio, 0f, handles.tlX, 0f)
        } else {
            lineTo(0f, 0f)
        }
        close()
    }
}
