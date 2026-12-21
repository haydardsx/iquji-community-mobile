import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun ReadingPreferences(t: (String, String) -> String = { en, _ -> en }) {
    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium)) {
        var progress by remember { mutableStateOf(true) }
        var minutes by remember { mutableStateOf(false) }
        IqujiSectionHeader(title = t("Reading preferences", "阅读设置"), subtitle = t("Page footer", "页脚信息"))
        IqujiSettingsGroup {
            val inset = Modifier.padding(horizontal = IqujiThemeTokens.spacing.medium)
            IqujiSwitchRow(t("Show progress", "显示阅读进度"), progress, { progress = it }, inset)
            IqujiSwitchRow(t("Show time left", "显示剩余时间"), minutes, { minutes = it }, inset)
        }
        val footer = listOfNotNull(
            "32%".takeIf { progress },
            t("8 min left", "还需 8 分钟").takeIf { minutes },
        ).joinToString(" · ").ifEmpty { t("Hidden", "已隐藏") }
        IqujiKeyValueRow(t("Preview", "预览"), footer)
    }
}
