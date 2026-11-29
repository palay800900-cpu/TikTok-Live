package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ConnectionStatus
import com.example.model.EventType
import com.example.model.LiveEventLog
import com.example.model.LiveUiState
import com.example.ui.components.AvatarProfileCircle
import com.example.ui.components.ConnectionStatusChip
import com.example.ui.components.LivePulseIndicator
import com.example.ui.theme.LocalDhammaColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MyanmarFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StreamLogScreen(
    uiState: LiveUiState,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onToggleChime: (Boolean) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onSelectFilter: (EventType?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhammaColors.current
    var urlInput by remember(uiState.wsUrl) { mutableStateOf(uiState.wsUrl) }

    val filteredLogs = remember(uiState.eventLogs, uiState.selectedLogFilter) {
        if (uiState.selectedLogFilter == null) uiState.eventLogs
        else uiState.eventLogs.filter { it.type == uiState.selectedLogFilter }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.stageBgMid, colors.teakDeepest)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.stream_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.goldLight,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LivePulseIndicator(
                            isActivelyUpdating = uiState.isStreamActivelyUpdating,
                            lastUpdateMs = uiState.lastStreamUpdateMs
                        )
                        ConnectionStatusChip(status = uiState.connectionStatus)
                    }
                }
            }

            // TikFinity WebSocket Bridge Configuration Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.teakPanel.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.36f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text(stringResource(R.string.ws_endpoint_label)) },
                            supportingText = {
                                Text(
                                    text = stringResource(R.string.ws_endpoint_helper),
                                    fontSize = 11.sp,
                                    color = colors.goldPale.copy(alpha = 0.65f)
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.goldRadiant,
                                unfocusedBorderColor = colors.goldRadiant.copy(alpha = 0.35f),
                                focusedLabelColor = colors.goldLight,
                                focusedTextColor = colors.yawgiCream,
                                unfocusedTextColor = colors.yawgiCream
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ws_url_input")
                        )

                        uiState.connectionMessage?.let { msg ->
                            Text(
                                text = msg,
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = colors.goldPale.copy(alpha = 0.78f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onConnect(urlInput) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.liveEmeraldDeep,
                                    contentColor = colors.yawgiCream
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("connect_ws_button")
                            ) {
                                Icon(Icons.Default.Cable, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_connect), fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = onDisconnect,
                                enabled = uiState.connectionStatus == ConnectionStatus.CONNECTED ||
                                    uiState.connectionStatus == ConnectionStatus.CONNECTING,
                                border = BorderStroke(1.dp, colors.giftRose.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("disconnect_ws_button")
                            ) {
                                Icon(Icons.Default.LinkOff, contentDescription = null, tint = colors.giftRose, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_disconnect), color = colors.giftRose)
                            }
                        }

                        HorizontalDivider(color = colors.goldRadiant.copy(alpha = 0.2f))

                        SettingToggleRow(
                            label = stringResource(R.string.label_auto_reconnect),
                            checked = uiState.autoReconnect,
                            onCheckedChange = onToggleAutoReconnect,
                            tag = "auto_reconnect_switch"
                        )
                        SettingToggleRow(
                            label = stringResource(R.string.label_chime_sound),
                            checked = uiState.chimeEnabled,
                            onCheckedChange = onToggleChime,
                            tag = "log_chime_switch"
                        )
                        SettingToggleRow(
                            label = stringResource(R.string.label_demo_stream),
                            checked = uiState.demoModeEnabled,
                            onCheckedChange = onToggleDemoMode,
                            tag = "log_demo_switch"
                        )
                    }
                }
            }

            // Filter Chips
            item {
                val filterOptions = listOf(
                    null to stringResource(R.string.filter_all),
                    EventType.COMMENT to stringResource(R.string.filter_comments),
                    EventType.FOLLOW to stringResource(R.string.filter_follows),
                    EventType.GIFT to stringResource(R.string.filter_gifts),
                    EventType.LIKE to stringResource(R.string.filter_likes)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterOptions) { (filterType, label) ->
                        val selected = uiState.selectedLogFilter == filterType
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filterType) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.goldRadiant,
                                selectedLabelColor = colors.teakDeepest,
                                containerColor = colors.teakPanel,
                                labelColor = colors.goldPale
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("filter_chip_${filterType?.name ?: "ALL"}")
                        )
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.teakPanel,
                        border = BorderStroke(1.dp, colors.goldRadiant.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = stringResource(R.string.log_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.goldPale.copy(alpha = 0.72f),
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(items = filteredLogs, key = { it.id }) { entry ->
                    EventLogRowCard(entry = entry)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val colors = LocalDhammaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.goldPale,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = colors.goldLight),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun EventLogRowCard(entry: LiveEventLog) {
    val colors = LocalDhammaColors.current
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    val (badgeText, badgeColor) = when (entry.type) {
        EventType.COMMENT -> "CHAT" to colors.commentSky
        EventType.FOLLOW -> "FOLLOW" to colors.liveEmerald
        EventType.SHARE -> "SHARE" to colors.shareViolet
        EventType.JOIN -> "JOIN" to colors.goldPale
        EventType.GIFT -> "GIFT" to colors.giftRose
        EventType.LIKE -> "LIKE" to colors.lotusPink
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_log_item"),
        shape = RoundedCornerShape(14.dp),
        color = colors.teakPanel.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarProfileCircle(
                name = entry.userName,
                avatarUrl = entry.avatarUrl,
                isVip = entry.type == EventType.GIFT,
                sizeDp = 34
            )
            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.userName,
                        fontFamily = MyanmarFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.yawgiCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = MonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = entry.message,
                    fontFamily = MyanmarFontFamily,
                    fontSize = 12.sp,
                    color = colors.goldPale.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = timeFormatter.format(Date(entry.timestampMs)),
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                color = colors.goldPale.copy(alpha = 0.55f)
            )
        }
    }
}
