import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiModalSheet
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextField
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun ActivityFinder(t: (String, String) -> String = { en, _ -> en }) {
    data class Event(val title: String, val venue: String, val time: String, val fee: Int)
    val events = listOf(
        Event(t("Photo walk", "街头摄影漫步"), t("Clock tower", "钟楼广场"), "08:30", 0),
        Event(t("Clay workshop", "陶艺工作坊"), t("Kiln House", "窑火工坊"), "10:00", 80),
        Event(t("Garden tour", "植物园导览"), t("East gate", "植物园东门"), "14:00", 0),
        Event(t("Sunset paddle", "日落划艇"), t("Lake pier", "湖畔码头"), "17:30", 60),
    )
    fun price(event: Event) = if (event.fee == 0) t("Free", "免费") else "¥${event.fee}"
    var query by remember { mutableStateOf("") }
    var freeOnly by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Event?>(null) }
    val results = events.filter { event ->
        (!freeOnly || event.fee == 0) && listOf(event.title, event.venue).any {
            it.contains(query.trim(), ignoreCase = true)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium)) {
        IqujiSectionHeader(t("Saturday outings", "周六去哪儿"))
        IqujiTextField(query, { query = it }, t("Search events or venues", "搜索活动或地点"))
        IqujiSwitchRow(t("Free events only", "只看免费活动"), freeOnly, { freeOnly = it })
        if (results.isEmpty()) {
            IqujiEmptyState(
                title = t("No matching events", "没有符合条件的活动"),
                action = {
                    IqujiButton({ query = ""; freeOnly = false }, style = IqujiButtonStyle.Secondary) {
                        IqujiText(t("Clear filters", "清除筛选"))
                    }
                },
            )
        }
        results.forEach { event ->
            IqujiListItem(
                title = event.title,
                subtitle = "${event.time} · ${event.venue}",
                meta = price(event),
                showChevron = true,
                onClick = { selected = event },
            )
        }
    }
    selected?.let { event ->
        IqujiModalSheet(onDismissRequest = { selected = null }, title = event.title) {
            IqujiKeyValueRow(t("Meeting point", "集合地点"), event.venue)
            IqujiKeyValueRow(t("Start time", "开始时间"), event.time)
            IqujiKeyValueRow(t("Per person", "每人费用"), price(event))
            IqujiButton({ selected = null }, Modifier.fillMaxWidth()) {
                IqujiText(t("Back to results", "返回搜索结果"))
            }
        }
    }
}
