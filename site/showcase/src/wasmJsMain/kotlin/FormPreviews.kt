import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.ui.IqujiThemeTokens
import com.iquji.mobile.community.component.ui.IqujiButton
import com.iquji.mobile.community.component.ui.IqujiButtonStyle
import com.iquji.mobile.community.component.ui.IqujiCard
import com.iquji.mobile.community.component.ui.IqujiCheckboxRow
import com.iquji.mobile.community.component.ui.IqujiChoice
import com.iquji.mobile.community.component.ui.IqujiDatePickerDialog
import com.iquji.mobile.community.component.ui.IqujiDropdownField
import com.iquji.mobile.community.component.ui.IqujiFilterChip
import com.iquji.mobile.community.component.ui.IqujiOneTimeCodeField
import com.iquji.mobile.community.component.ui.IqujiPasswordField
import com.iquji.mobile.community.component.ui.IqujiRadioGroup
import com.iquji.mobile.community.component.ui.IqujiSearchField
import com.iquji.mobile.community.component.ui.IqujiSegmentedSelector
import com.iquji.mobile.community.component.ui.IqujiSlider
import com.iquji.mobile.community.component.ui.IqujiSwitchRow
import com.iquji.mobile.community.component.ui.IqujiText
import com.iquji.mobile.community.component.ui.IqujiTextField

@Composable
internal fun TextFieldPreview(t: Labels) {
    var name by rememberSaveable { mutableStateOf("") }
    var hasError by rememberSaveable { mutableStateOf(false) }
    IqujiCard {
        IqujiTextField(
            value = name,
            onValueChange = { name = it; hasError = false },
            label = t("Display name", "显示名称"),
            supportingText = if (hasError) t("Name cannot be blank", "请输入有效名称") else t("Shown on your public profile", "将用于展示个人资料"),
            isError = hasError,
        )
        IqujiButton({ hasError = name.isBlank() }, style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Validate input", "校验输入"))
        }
    }
}

@Composable
internal fun PasswordFieldPreview(t: Labels) {
    var pwd by rememberSaveable { mutableStateOf("demo-secret") }
    IqujiCard {
        IqujiPasswordField(
            value = pwd,
            onValueChange = { pwd = it },
            label = t("Password", "访问密码"),
            revealLabel = t("Show", "显示"),
            concealLabel = t("Hide", "隐藏"),
        )
    }
}

@Composable
internal fun SearchFieldPreview(t: Labels) {
    var query by rememberSaveable { mutableStateOf("") }
    val items = listOf(t("Blur effect", "高斯模糊"), t("Soft shadow", "轻阴影"), t("Spring motion", "弹簧动效"))
    val filtered = items.filter { it.contains(query, ignoreCase = true) }
    IqujiCard {
        IqujiSearchField(query, { query = it }, label = t("Search styles...", "搜索组件特性…"))
        filtered.forEach { IqujiText(it, style = IqujiThemeTokens.typography.bodyMedium) }
    }
}

@Composable
internal fun OneTimeCodePreview(t: Labels) {
    var code by rememberSaveable { mutableStateOf("128") }
    IqujiCard {
        IqujiOneTimeCodeField(code, { code = it }, label = t("6-digit verification code", "六位动态验证码"))
    }
}

@Composable
internal fun DropdownFieldPreview(t: Labels) {
    val regions = listOf(
        IqujiChoice("apac", t("Asia Pacific", "亚太区域"), t("Low latency edge", "低延迟节点")),
        IqujiChoice("eu", t("Europe", "欧洲区域")),
        IqujiChoice("us", t("North America", "北美区域")),
    )
    var selected by rememberSaveable { mutableStateOf("apac") }
    IqujiCard {
        IqujiDropdownField(
            choices = regions,
            selected = selected,
            onSelected = { selected = it },
            label = t("Region", "部署节点"),
        )
    }
}

@Composable
internal fun DatePickerPreview(t: Labels) {
    var open by rememberSaveable { mutableStateOf(false) }
    var dateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    IqujiCard {
        IqujiButton({ open = true }, Modifier.fillMaxWidth(), style = IqujiButtonStyle.Secondary) {
            IqujiText(t("Open date picker", "打开毛玻璃日期选择器"))
        }
        IqujiText(
            dateMillis?.let { t("Selected timestamp: $it", "已选时间戳：$it") } ?: t("No date selected", "尚未选择日期"),
            style = IqujiThemeTokens.typography.bodySmall,
        )
    }
    if (open) {
        IqujiDatePickerDialog(
            selectedMillis = dateMillis,
            onDateSelected = { dateMillis = it },
            onDismissRequest = { open = false },
            confirmLabel = t("Apply", "确定"),
            dismissLabel = t("Cancel", "取消"),
            title = t("Choose a date", "选择日期"),
        )
    }
}

@Composable
internal fun CheckboxRowPreview(t: Labels) {
    var c1 by rememberSaveable { mutableStateOf(true) }
    var c2 by rememberSaveable { mutableStateOf(false) }
    IqujiCard {
        IqujiCheckboxRow(t("Enable backdrop blur", "开启背景高斯模糊"), c1, { c1 = it })
        IqujiCheckboxRow(t("Reduce motion", "减弱动画强度"), c2, { c2 = it })
    }
}

@Composable
internal fun RadioGroupPreview(t: Labels) {
    var selected by rememberSaveable { mutableStateOf("auto") }
    IqujiCard {
        IqujiRadioGroup(
            choices = listOf(
                IqujiChoice("auto", t("System default", "跟随系统"), t("Matches device light/dark mode", "自动同步系统深浅外观")),
                IqujiChoice("light", t("Always light", "始终浅色")),
                IqujiChoice("dark", t("Always dark", "始终深色")),
            ),
            selected = selected,
            onSelected = { selected = it },
        )
    }
}

@Composable
internal fun SwitchRowPreview(t: Labels) {
    var s1 by rememberSaveable { mutableStateOf(true) }
    var s2 by rememberSaveable { mutableStateOf(false) }
    IqujiCard {
        IqujiSwitchRow(t("Glass navigation bars", "半透明毛玻璃导航栏"), s1, { s1 = it })
        IqujiSwitchRow(t("Silent notifications", "静音通知提醒"), s2, { s2 = it })
    }
}

@Composable
internal fun SegmentedSelectorPreview(t: Labels) {
    var selected by rememberSaveable { mutableStateOf("week") }
    IqujiCard {
        IqujiSegmentedSelector(
            choices = listOf(
                IqujiChoice("day", t("Day", "日")),
                IqujiChoice("week", t("Week", "周")),
                IqujiChoice("month", t("Month", "月")),
            ),
            selected = selected,
            onSelected = { selected = it },
        )
    }
}

@Composable
internal fun FilterChipPreview(t: Labels) {
    var chips by rememberSaveable { mutableStateOf(setOf("blur", "motion")) }
    val items = listOf("blur" to t("Blur", "毛玻璃"), "shadow" to t("Light shadow", "轻阴影"), "motion" to t("Motion", "微动效"))
    IqujiCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { (key, label) ->
                IqujiFilterChip(label, key in chips, {
                    chips = if (key in chips) chips - key else chips + key
                })
            }
        }
    }
}

@Composable
internal fun SliderPreview(t: Labels) {
    var strength by rememberSaveable { mutableFloatStateOf(6f) }
    IqujiCard {
        IqujiSlider(
            value = strength,
            onValueChange = { strength = it },
            valueRange = 0f..10f,
            steps = 9,
            valueLabel = { t("Blur intensity", "模糊强度") + " · ${it.toInt()}" },
        )
    }
}
