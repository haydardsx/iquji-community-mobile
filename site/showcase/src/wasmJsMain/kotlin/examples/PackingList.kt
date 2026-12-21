import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCheckboxRow
import com.iquji.mobile.community.component.ui.IqujiProgressIndicator
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun PackingList(t: (String, String) -> String = { en, _ -> en }) {
    val items = listOf(
        t("Water bottle", "水壶"), t("Sun hat", "遮阳帽"), t("Rain jacket", "雨衣"),
        t("Camera", "相机"), t("Spare battery", "备用电池"), t("Trail map", "徒步地图"),
    )
    var packed by remember { mutableStateOf(setOf(0, 1)) }
    var confirming by remember { mutableStateOf(false) }
    val spacing = IqujiThemeTokens.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.large)) {
        if (confirming) {
            IqujiSectionHeader(
                title = t("Clear all checks?", "清空全部勾选？"),
                subtitle = t("The six items will stay on your list.", "清单中的六件物品都会保留。"),
            )
            IqujiButton({ confirming = false }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Cancel", "取消"))
            }
            IqujiButton({ packed = emptySet(); confirming = false }, Modifier.fillMaxWidth()) {
                IqujiText(t("Clear all", "全部清空"))
            }
            return@Column
        }
        IqujiSectionHeader(
            title = t("Day hike", "徒步一日游"),
            subtitle = t("Ridge trail · 8 km", "山脊步道 · 8 公里"),
            actionLabel = t("Clear checks", "清空勾选").takeIf { packed.isNotEmpty() },
            onActionClick = { confirming = true },
        )
        IqujiProgressIndicator(
            progress = packed.size.toFloat() / items.size,
            label = if (packed.size == items.size) t("Ready to go", "已全部装好")
            else t("${packed.size} of ${items.size} packed", "已装好 ${packed.size} / ${items.size} 件"),
        )
        IqujiSettingsGroup {
            items.forEachIndexed { index, item ->
                IqujiCheckboxRow(
                    label = item,
                    checked = index in packed,
                    onCheckedChange = { packed = if (it) packed + index else packed - index },
                    modifier = Modifier.padding(horizontal = spacing.medium),
                )
            }
        }
    }
}
