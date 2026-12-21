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
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun ReadingLibrary(t: (String, String) -> String = { en, _ -> en }) {
    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium)) {
        val books = listOf(
            t("City of rain", "雨城来信") to t("Stories", "短篇小说"),
            t("A path through the dunes", "沙丘小径") to t("Travel", "旅行"),
            t("Wildflowers at dusk", "暮色中的野花") to t("Nature", "自然"),
        )
        var selected by remember { mutableStateOf<Int?>(null) }
        val book = selected?.let { books[it] }
        if (book == null) {
            IqujiSectionHeader(title = t("Weekend reads", "周末读物"), subtitle = t("3 books", "共 3 本"))
            books.forEachIndexed { index, (title, genre) ->
                IqujiListItem(title, meta = genre, showChevron = true, onClick = { selected = index })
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
}
