package com.iquji.mobile.community.component.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.iquji.mobile.community.component.core.TimeValue

private val topics = listOf(IqujiChoice("ui", "Design"), IqujiChoice("test", "Testing"))

@Composable
private fun Code(value: String, update: (String) -> Unit) {
    IqujiOneTimeCodeField(value, update, label = "Verification code")
}

@Composable
private fun Loading(progress: Float?) {
    IqujiProgressOverlay(progress = progress, label = { IqujiText("Loading") })
}

@Composable
private fun Profile(picture: Painter, edit: () -> Unit) {
    IqujiSettingsGroup {
        IqujiSettingsRow(headline = { IqujiText("Profile") }, trailing = { IqujiAvatar(picture, null) }, onClick = edit)
    }
}

@Composable
private fun Search(query: String, update: (String) -> Unit, select: (IqujiChoice) -> Unit, close: () -> Unit) {
    IqujiSearchDialog(topics, "Topics", IqujiChoiceSearch(query, update, "Search"), "No matches", "Close", select, close)
}

@Composable
private fun Select(selected: Set<String>, update: (Set<String>) -> Unit, close: () -> Unit) {
    IqujiMultiSelectDialog(topics, selected, update, close, "Topics", "Done", "No matches")
}

@Composable
private fun Table() {
    IqujiDataTable(listOf(IqujiTableColumn("Topic")), topics, key = IqujiChoice::key, modifier = Modifier.height(240.dp)) { item, _ ->
        IqujiText(item.label)
    }
}

@Composable
private fun Pages(page: Int, update: (Int) -> Unit) {
    IqujiPagination(page, 10, 30, update, "Previous", "Next") { IqujiText("${it.page} / ${it.pages}") }
}

@Composable
private fun Steps(current: String, select: (String) -> Unit) {
    IqujiFormSteps(listOf(IqujiFormStep("details", "Details"), IqujiFormStep("review", "Review")), current, select)
}

@Composable
private fun History() {
    LazyColumn { IqujiTimelineItems(listOf(IqujiTimelineEntry("created", "Created", status = "Complete"))) }
}

@Composable
private fun Colors(selected: Color, update: (Color) -> Unit) {
    val navy = requireNotNull(IqujiParseHexColor("#145"))
    IqujiColorPicker(selected, update, label = "Color", palette = listOf(IqujiColorChoice("Navy", navy)))
}

@Composable
private fun Feedback(available: Boolean) {
    if (available) IqujiStatusBanner("Sync", "Up to date", tone = IqujiStatusTone.Positive)
    else IqujiEmptyState(title = "Nothing here", body = "Choose a topic")
}

@Composable
private fun Logs(filter: String) {
    IqujiLogViewer(listOf(IqujiLogEntry(1, "Started", "INFO")), "No entries", query = filter)
}

@Composable
private fun Guide(show: Boolean, dismiss: () -> Unit) {
    val anchors = IqujiRememberTourAnchors()
    Box(Modifier.IqujiTourAnchor("step", anchors)) { IqujiText("New item") }
    if (show) IqujiTourPrompt(anchors, "step", dismiss) { IqujiText("Start here") }
}

@Composable
private fun ExtendedAppSamples(picture: Painter) {
    IqujiFloatingActionButton(onClick = {}, label = "New", icon = { IqujiText("+") }, size = IqujiFabSize.Extended, glass = true)
    IqujiTag("Beta", tone = IqujiStatusTone.Info, style = IqujiTagStyle.Soft, onClose = {})
    IqujiCountBadge(count = 0, dot = true) { IqujiText("Inbox") }
    IqujiSectionHeader("Section", subtitle = "Subtitle", actionLabel = "More", onActionClick = {})
    IqujiDivider(orientation = IqujiDividerOrientation.Vertical, insetStart = 4.dp)
    IqujiStickyBottomBar { IqujiText("Save") }
    IqujiTextArea("notes", onValueChange = {}, label = "Notes", maxLength = 120)
    IqujiRangeSlider(10f..40f, onValuesChange = {}, valueRange = 0f..100f, minSpan = 5f)
    IqujiRatingBar(rating = 3.5f, allowHalf = true, onRatingChange = {})
    IqujiWheelPicker(topics, selectedIndex = 0, onSelectedIndexChange = {}, itemLabel = { it.label })
    IqujiOptionPickerSheet("Pick", topics, "ui", onConfirm = {}, onDismissRequest = {})
    IqujiTimePickerDialog("Time", TimeValue(9, 30), "OK", "Cancel", onConfirm = {}, onDismissRequest = {})
    IqujiModalSheet(onDismissRequest = {}, title = "Sheet") { IqujiText("Body") }
    IqujiInputDialog(onDismissRequest = {}, title = "Rename", fieldLabel = "Name", confirmLabel = "OK", dismissLabel = "Cancel", onConfirm = {})
    IqujiPopupMenu(expanded = true, onDismissRequest = {}, items = listOf(IqujiMenuItem("edit", "Edit", onClick = {})))
    IqujiSideDrawer(visible = false, onDismissRequest = {}) { IqujiText("Drawer") }
    IqujiBreadcrumb(listOf(IqujiBreadcrumbItem("home", "Home", onClick = {}), IqujiBreadcrumbItem("detail", "Detail")))
    IqujiListItem("Title", subtitle = "Sub", meta = "12:00", showChevron = true, onClick = {})
    IqujiKeyValueRow("Version", "0.2.0", copyable = true)
    IqujiSwipeActionRow(listOf(IqujiSwipeAction("del", "Delete", destructive = true, onClick = {}))) {
        IqujiText("Row")
    }
    IqujiSkeletonListItem()
    IqujiPullToRefresh(refreshing = false, onRefresh = {}) { IqujiText("Feed") }
    IqujiNoticeBar("Scheduled maintenance tonight", tone = IqujiStatusTone.Warning, actionLabel = "Details", onActionClick = {})
    IqujiAvatarGroup(listOf(IqujiAvatarItem("a", picture, null)))
    IqujiStatCard("Active Users", "12,480", delta = "+8.2%", tone = IqujiStatusTone.Positive, sparkline = listOf(10f, 14f, 12f, 18f))
    IqujiCarousel(pageCount = 2) { page -> IqujiText("Slide $page") }
}
