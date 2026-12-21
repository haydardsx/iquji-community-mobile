import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiFormStep
import com.iquji.mobile.community.component.ui.IqujiFormSteps
import com.iquji.mobile.community.component.ui.IqujiKeyValueRow
import com.iquji.mobile.community.component.ui.IqujiRadioGroup
import com.iquji.mobile.community.component.ui.IqujiSectionHeader
import com.iquji.mobile.community.component.ui.IqujiStepper
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiThemeTokens

@Composable
fun WorkshopBooking(t: (String, String) -> String = { en, _ -> en }) {
    var step by remember { mutableStateOf("choose") }
    var time by remember { mutableStateOf("10:00") }
    var seats by remember { mutableIntStateOf(2) }

    Column(verticalArrangement = Arrangement.spacedBy(IqujiThemeTokens.spacing.large)) {
        IqujiSectionHeader(
            title = t("Clay workshop", "陶艺工作坊"),
            subtitle = t("Saturday · Kiln House · ¥80 per seat", "周六 · 窑火工坊 · 每位 ¥80"),
        )
        IqujiFormSteps(
            steps = listOf(
                IqujiFormStep("choose", t("Session", "选择场次"), enabled = step != "done"),
                IqujiFormStep("review", t("Review", "核对信息"), enabled = step != "done"),
                IqujiFormStep("done", t("Booked", "预约成功"), enabled = step == "done"),
            ),
            current = step,
            onStepSelected = { step = it },
        )
        if (step == "choose") {
            IqujiRadioGroup(
                choices = listOf("10:00", "14:00", "16:00").map { IqujiChoice(it, it) },
                selected = time,
                onSelected = { time = it },
            )
            IqujiKeyValueRow(t("Seats", "人数"), "", trailing = {
                IqujiStepper(
                    seats, { seats = it }, minValue = 1, maxValue = 4,
                    decreaseLabel = t("Remove seat", "减少人数"),
                    increaseLabel = t("Add seat", "增加人数"),
                )
            })
        } else {
            IqujiKeyValueRow(t("Start time", "开始时间"), time)
            IqujiKeyValueRow(t("Seats", "人数"), seats.toString())
        }
        IqujiKeyValueRow(t("Total", "合计"), "¥${seats * 80}")
        when (step) {
            "choose" -> IqujiButton({ step = "review" }, Modifier.fillMaxWidth()) {
                IqujiText(t("Review booking", "核对预约"))
            }
            "review" -> IqujiButton({ step = "done" }, Modifier.fillMaxWidth()) {
                IqujiText(t("Confirm booking", "确认预约"))
            }
            "done" -> IqujiButton({ step = "choose" }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
                IqujiText(t("Change booking", "修改预约"))
            }
        }
    }
}
