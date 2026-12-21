import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSettingsGroup
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextField

@Composable
internal fun ReadingListForm(t: Labels) {
    var draft by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    if (saved) {
        IqujiSectionHeader(title = t("List created", "已创建清单"), subtitle = draft.trim())
        IqujiButton({ saved = false }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Edit name", "编辑名称"))
        }
        return
    }
    IqujiSectionHeader(title = t("New reading list", "新建阅读清单"))
    IqujiTextField(
        value = draft,
        onValueChange = { draft = it; invalid = false },
        label = t("List name", "清单名称"),
        supportingText = if (invalid) t("Enter a list name", "请输入清单名称") else t("Try “Weekend reads”", "例如「周末读物」"),
        isError = invalid,
    )
    IqujiButton({ invalid = draft.isBlank(); saved = !invalid }, Modifier.fillMaxWidth()) {
        IqujiText(t("Create list", "创建清单"))
    }
}

@Composable
internal fun ReadingLibrary(t: Labels) {
    val books = listOf(
        t("City of rain", "雨城来信") to t("Stories", "短篇小说"),
        t("A path through the dunes", "沙丘小径") to t("Travel", "旅行"),
        t("Wildflowers at dusk", "暮色中的野花") to t("Nature", "自然"),
    )
    var selected by remember { mutableStateOf<Int?>(null) }
    val book = selected?.let { books[it] }
    if (book == null) {
        IqujiSectionHeader(title = t("Weekend reads", "周末读物"), subtitle = t("3 books", "共 3 本"))
        IqujiSettingsGroup {
            books.forEachIndexed { index, (title, genre) ->
                IqujiListItem(title, meta = genre, showChevron = true, onClick = { selected = index })
            }
        }
    } else {
        IqujiSectionHeader(title = book.first)
        IqujiKeyValueRow(t("Genre", "分类"), book.second)
        IqujiKeyValueRow(t("List", "清单"), t("Weekend reads", "周末读物"))
        IqujiButton({ selected = null }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Back to list", "返回清单"))
        }
    }
}

@Composable
internal fun ReadingPreferences(t: Labels) {
    var progress by remember { mutableStateOf(true) }
    var minutes by remember { mutableStateOf(false) }
    IqujiSectionHeader(title = t("Reading preferences", "阅读设置"), subtitle = t("Page footer", "页脚信息"))
    IqujiSettingsGroup {
        val inset = Modifier.padding(horizontal = 12.dp)
        IqujiSwitchRow(t("Show progress", "显示阅读进度"), progress, { progress = it }, inset)
        IqujiSwitchRow(t("Show time left", "显示剩余时间"), minutes, { minutes = it }, inset)
    }
    val footer = listOfNotNull(
        "32%".takeIf { progress },
        t("8 min left", "还需 8 分钟").takeIf { minutes },
    ).joinToString(" · ").ifEmpty { t("Hidden", "已隐藏") }
    IqujiKeyValueRow(t("Preview", "预览"), footer)
}
