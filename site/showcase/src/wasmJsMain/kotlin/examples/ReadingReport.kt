import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiProgressIndicator
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiStatCard
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun ReadingReport(t: (String, String) -> String = { en, _ -> en }) {
    var period by remember { mutableStateOf("current") }
    val days = listOf(
        t("Monday", "周一"), t("Tuesday", "周二"), t("Wednesday", "周三"), t("Thursday", "周四"),
        t("Friday", "周五"), t("Saturday", "周六"), t("Sunday", "周日"),
    )
    val minutes = if (period == "current") listOf(10, 25, 15, 20, 10, 35, 25)
    else listOf(30, 25, 15, 30, 20, 35, 25)
    val total = minutes.sum()
    val goal = 150
    val spacing = IqujiThemeTokens.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.large)) {
        IqujiSectionHeader(t("Reading report", "阅读周报"))
        IqujiSegmentedSelector(
            choices = listOf(
                IqujiChoice("last", t("Last week", "上周")),
                IqujiChoice("current", t("This week", "本周")),
            ),
            selected = period,
            onSelected = { period = it },
        )
        IqujiStatCard(
            title = t("Time spent reading", "阅读时长"),
            value = t("$total min", "$total 分钟"),
            sparkline = minutes.map { it.toFloat() },
        )
        IqujiProgressIndicator(
            progress = (total.toFloat() / goal).coerceAtMost(1f),
            label = if (total >= goal) t("Goal reached · $goal min", "已达标 · 目标 $goal 分钟")
            else t("Weekly goal · $goal min", "每周目标 · $goal 分钟"),
        )
        IqujiSettingsGroup {
            days.forEachIndexed { index, day ->
                val value = minutes[index]
                IqujiKeyValueRow(
                    day, t("$value min", "$value 分钟"),
                    modifier = Modifier.padding(horizontal = spacing.large),
                )
            }
        }
    }
}
