import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiEmptyState
import com.iquji.mobile.community.component.ui.IqujiListItem
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiStatusTone
import com.iquji.mobile.community.component.ui.IqujiTag
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun NotificationInbox(t: (String, String) -> String = { en, _ -> en }) {
    val notices = listOf(
        t("Workshop moved", "工作坊地点变更") to t("Meet in Room 3 at 10:00.", "10:00 在三号教室集合。"),
        t("Trail update", "步道更新") to t("The ridge trail is open again.", "山脊步道已恢复开放。"),
        t("Your photos", "活动照片") to t("12 new photos from the walk.", "摄影漫步新增 12 张照片。"),
    )
    var filter by remember { mutableStateOf("all") }
    var unread by remember { mutableStateOf(setOf(0, 1)) }
    var previous by remember { mutableStateOf(emptySet<Int>()) }

    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.medium)) {
        IqujiSectionHeader(
            title = t("Inbox", "收件箱"),
            subtitle = t("${unread.size} unread", "${unread.size} 条未读"),
            actionLabel = when {
                previous.isNotEmpty() -> t("Undo", "撤销")
                unread.isNotEmpty() -> t("Mark all read", "全部已读")
                else -> null
            },
            onActionClick = {
                if (previous.isEmpty()) {
                    previous = unread
                    unread = emptySet()
                } else {
                    unread = previous
                    previous = emptySet()
                }
            },
        )
        IqujiSegmentedSelector(
            choices = listOf(IqujiChoice("all", t("All", "全部")), IqujiChoice("unread", t("Unread", "未读"))),
            selected = filter,
            onSelected = { filter = it },
        )
        if (filter == "unread" && unread.isEmpty()) {
            IqujiEmptyState(t("All caught up", "没有未读消息"), body = t("Choose All to review messages.", "切回「全部」可查看历史消息。"))
        }
        notices.forEachIndexed { index, (title, message) ->
            val isUnread = index in unread
            if (filter == "all" || isUnread) {
                IqujiListItem(
                    title = title,
                    subtitle = message,
                    trailing = {
                        if (isUnread) IqujiTag(t("New", "未读"), tone = IqujiStatusTone.Info)
                        else IqujiTag(t("Read", "已读"))
                    },
                    onClick = {
                        previous = emptySet()
                        unread = if (isUnread) unread - index else unread + index
                    },
                )
            }
        }
    }
}
