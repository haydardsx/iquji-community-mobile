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
    val tl: Float,
    val tr: Float,
    val br: Float,
    val bl: Float,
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
    // 同一拐角在两条边上使用相同的切入长度，避免矮面板的端点被拉成长椭圆。
    val factor = 1f + smoothing.coerceIn(0f, 1f) * 0.45f
    fun extent(radius: Float, horizontal: Float, vertical: Float): Float {
        if (radius <= 0f) return 0f
        return radius * minOf(factor, w / (radius + horizontal), h / (radius + vertical))
    }
    return SquircleHandles(
        tl = extent(tl, tr, bl),
        tr = extent(tr, tl, br),
        br = extent(br, bl, tr),
        bl = extent(bl, br, tl),
    )
}

/**
 * 控制点距角点的偏移量。三次曲线中点到边的距离为 (切入长度 + 3 × 偏移量) / 8。
 * 延长切入段时同步补偿控制点，保持中点与标称半径的四分之一圆重合。
 */
internal fun controlInset(radius: Float, extent: Float): Float =
    radius * (1f - 0.5522848f) - (extent - radius) / 3f

private fun buildSmoothPath(
    w: Float,
    h: Float,
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
    smoothing: Float,
): Path {
    val handles = computeSquircleHandles(w, h, tl, tr, br, bl, smoothing)
    return Path().apply {
        moveTo(handles.tl, 0f)
        lineTo(w - handles.tr, 0f)
        if (tr > 0f) {
            val inset = controlInset(tr, handles.tr)
            cubicTo(w - inset, 0f, w, inset, w, handles.tr)
        }
        lineTo(w, h - handles.br)
        if (br > 0f) {
            val inset = controlInset(br, handles.br)
            cubicTo(w, h - inset, w - inset, h, w - handles.br, h)
        }
        lineTo(handles.bl, h)
        if (bl > 0f) {
            val inset = controlInset(bl, handles.bl)
            cubicTo(inset, h, 0f, h - inset, 0f, h - handles.bl)
        }
        lineTo(0f, handles.tl)
        if (tl > 0f) {
            val inset = controlInset(tl, handles.tl)
            cubicTo(0f, inset, inset, 0f, handles.tl, 0f)
        }
        close()
    }
}
