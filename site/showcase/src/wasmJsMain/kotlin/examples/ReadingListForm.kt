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
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextField
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun ReadingListForm(t: (String, String) -> String = { en, _ -> en }) {
    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium)) {
        var draft by remember { mutableStateOf("") }
        var invalid by remember { mutableStateOf(false) }
        var saved by remember { mutableStateOf(false) }
        if (saved) {
            IqujiSectionHeader(title = t("List created", "已创建清单"), subtitle = draft.trim())
            IqujiButton({ saved = false }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Edit name", "编辑名称"))
            }
            return@Column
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
}
