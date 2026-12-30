package com.iquji.mobile.community.component.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 全局文字大小挡位预设，支持不改动组件调用直接统一缩放排版层级。 */
public enum class TextSizePreset(public val scale: Float) {
    Compact(0.90f),
    Standard(1.00f),
    Large(1.12f),
    ExtraLarge(1.24f),
}

/** 全局排版风格预设，调整字重、行高疏密与字距性格。 */
public enum class TypographyStylePreset(
    internal val lineHeightMultiplier: Float,
    internal val letterSpacingMultiplier: Float,
    internal val bodyWeight: FontWeight,
    internal val headingWeight: FontWeight,
) {
    /** 均衡默认风格，兼顾移动端信息密度与呼吸感。 */
    Standard(1.00f, 1.00f, FontWeight.Normal, FontWeight.SemiBold),

    /** 宽松阅读风格，适当拉高正文行高并减弱标题字重。 */
    Editorial(1.08f, 0.90f, FontWeight.Normal, FontWeight.Medium),

    /** 紧凑工具风格，收紧行高并轻微强化小号标签识别度。 */
    Compact(0.93f, 1.05f, FontWeight.Normal, FontWeight.Bold),
}

/** 独立字体与排版偏好配置。 */
@Immutable
public data class TypographyConfig(
    val fontFamily: FontFamily = FontFamily.Default,
    val sizePreset: TextSizePreset = TextSizePreset.Standard,
    val stylePreset: TypographyStylePreset = TypographyStylePreset.Standard,
    val customScale: Float = 1f,
    val lineHeightMultiplier: Float = 1f,
    val letterSpacingMultiplier: Float = 1f,
) {
    internal val effectiveScale: Float
        get() = (sizePreset.scale * customScale.finiteOrDefault()).coerceIn(0.75f, 1.6f)
}

private fun Float.finiteOrDefault(): Float = if (isFinite()) this else 1f

/** 语义化极简文字阶梯；完全独立于 Material Typography。 */
@Immutable
public data class ThemeTypography(
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val displaySmall: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
)

/** 排版阶梯构造工厂。 */
public object ThemeTypographyDefaults {
    public fun build(config: TypographyConfig = TypographyConfig()): ThemeTypography {
        val scale = config.effectiveScale
        val style = config.stylePreset
        val lhFactor = style.lineHeightMultiplier * config.lineHeightMultiplier.finiteOrDefault().coerceIn(0.8f, 1.5f)
        val lsFactor = style.letterSpacingMultiplier * config.letterSpacingMultiplier.finiteOrDefault().coerceIn(0.5f, 1.5f)

        fun textStyle(
            baseSize: Float,
            baseLineHeight: Float,
            weight: FontWeight,
            tracking: Float = 0f,
        ): TextStyle {
            // 仅约束主题自身的缩放；sp 仍由系统按用户的字体偏好解析。
            val size = maxOf(11f, baseSize * scale)
            val lineHeight = maxOf(baseLineHeight * scale * lhFactor, size * if (baseSize <= 16f) 1.3f else 1.1f)
            return TextStyle(
                fontFamily = config.fontFamily,
                fontWeight = weight,
                fontSize = size.sp,
                lineHeight = lineHeight.sp,
                letterSpacing = (tracking * scale * lsFactor).sp,
            )
        }

        val headingW = style.headingWeight
        val bodyW = style.bodyWeight
        return ThemeTypography(
            labelSmall = textStyle(11f, 15.4f, FontWeight.Medium),
            labelMedium = textStyle(12f, 17.4f, FontWeight.Medium),
            labelLarge = textStyle(14f, 20.3f, headingW),
            bodySmall = textStyle(13f, 20.15f, bodyW),
            bodyMedium = textStyle(14f, 21.7f, bodyW),
            bodyLarge = textStyle(16f, 24.8f, bodyW),
            titleSmall = textStyle(16f, 21.6f, headingW, -0.2f),
            titleMedium = textStyle(19f, 24.7f, headingW, -0.3f),
            titleLarge = textStyle(23f, 28.75f, FontWeight.Bold, -0.5f),
            headlineSmall = textStyle(27f, 32.4f, FontWeight.Bold, -0.6f),
            headlineMedium = textStyle(33f, 38.0f, FontWeight.Bold, -0.8f),
            headlineLarge = textStyle(40f, 44.8f, FontWeight.Bold, -1.0f),
            displaySmall = textStyle(42f, 46.2f, FontWeight.Bold, -1.0f),
            displayMedium = textStyle(54f, 58.3f, FontWeight.Bold, -1.2f),
            displayLarge = textStyle(62f, 64.5f, FontWeight.Bold, -1.4f),
        )
    }
}
