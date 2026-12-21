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
import com.iquji.mobile.community.component.ui.IqujiCheckboxRow
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextArea
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun WorkshopReview(t: (String, String) -> String = { en, _ -> en }) {
    val options = listOf(
        IqujiChoice("slow", t("Too slow", "偏慢")),
        IqujiChoice("right", t("Just right", "刚好")),
        IqujiChoice("fast", t("Too fast", "偏快")),
    )
    var pace by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    var again by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.large)) {
        IqujiSectionHeader(
            title = if (saved) t("Feedback saved", "已保存评价") else t("How was the pace?", "课程节奏如何？"),
            subtitle = t("Clay workshop · Saturday", "陶艺工作坊 · 周六"),
        )
        if (saved) {
            IqujiKeyValueRow(t("Pace", "节奏"), options.first { it.key == pace }.label)
            IqujiKeyValueRow(t("Attend again", "再次参加"), if (again) t("Yes", "愿意") else t("Undecided", "暂未决定"))
            if (note.isNotBlank()) IqujiText(note.trim(), style = IqujiThemeTokens.typography.bodyMedium)
            IqujiButton({ saved = false }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Edit feedback", "编辑评价"))
            }
        } else {
            IqujiSegmentedSelector(options, pace, { pace = it })
            IqujiTextArea(
                value = note,
                onValueChange = { note = it },
                label = t("Comments (optional)", "补充意见（选填）"),
                placeholder = t("What would you change?", "有哪些地方可以改进？"),
                maxLength = 120,
            )
            IqujiCheckboxRow(t("I would attend again", "我愿意再次参加"), again, { again = it })
            IqujiButton({ saved = true }, Modifier.fillMaxWidth(), enabled = pace != null) {
                IqujiText(t("Save feedback", "保存评价"))
            }
        }
    }
}
