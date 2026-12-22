package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.EmoteParser
import com.example.chat.MentionMatcher
import com.example.data.model.AppPreferences
import com.example.data.model.ChatDensity
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSearchFilter
import com.example.data.model.ChatSearchState
import com.example.data.model.DeletedBadgeStyle
import com.example.data.model.ModerationStatus
import com.example.data.model.MultistreamTab
import com.example.data.model.StreamConnectionState
import com.example.i18n.appStrings
import com.example.ui.components.parseColorSafe
import com.example.ui.theme.KickGreen
import com.example.ui.theme.ModAmber
import com.example.ui.theme.OledBlack
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatPanel(
    tab: MultistreamTab,
    prefs: AppPreferences,
    searchState: ChatSearchState,
    isSignedIn: Boolean,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchFilterChange: (ChatSearchFilter) -> Unit,
    onSearchStep: (Int) -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onSignInClick: () -> Unit,
    onAddHighlight: (String) -> Unit,
    onAddBlockedWord: (String) -> Unit,
    onBookmarkMessage: (ChatMessage) -> Unit,
    onCopiedFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var draft by remember(tab.channelSlug) { mutableStateOf("") }
    var replyTarget by remember(tab.channelSlug) { mutableStateOf<ChatMessage?>(null) }
    var selectedMessage by remember { mutableStateOf<ChatMessage?>(null) }

    val highlightAccent = remember(prefs.mentionHighlightColor) { Color(prefs.mentionHighlightColor.hex) }

    // Käyttäjän estolista ei koskaan piilota moderaattorien poistamia viestejä!
    val visibleMessages = remember(tab.messages, prefs.blockedWords, searchState.isOpen, searchState.filter, searchState.query) {
        val base = tab.messages.filter { msg ->
            if (msg.moderationStatus != ModerationStatus.ACTIVE) true
            else !MentionMatcher.containsBlockedWord(msg.content, prefs.blockedWords)
        }
        if (!searchState.isOpen) {
            base
        } else {
            val q = searchState.query.trim().lowercase().removePrefix("@")
            base.filter { msg ->
                val filterOk = when (searchState.filter) {
                    ChatSearchFilter.ALL -> true
                    ChatSearchFilter.MENTIONS -> msg.isMention
                    ChatSearchFilter.DELETED -> msg.moderationStatus != ModerationStatus.ACTIVE
                    ChatSearchFilter.BACKGROUND -> msg.receivedInBackground
                }
                val qOk = if (q.isEmpty()) true else {
                    msg.content.lowercase().contains(q) || msg.senderName.lowercase().contains(q)
                }
                filterOk && qOk
            }
        }
    }

    val firstBgIndex = remember(visibleMessages, prefs.showBackgroundDivider) {
        if (!prefs.showBackgroundDivider) -1
        else visibleMessages.indexOfFirst { it.receivedInBackground }
    }

    val lastMentionIndex by remember(visibleMessages) {
        derivedStateOf { visibleMessages.indexOfLast { it.isMention } }
    }

    val isAtBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (listState.layoutInfo.totalItemsCount - 3).coerceAtLeast(0)
        }
    }

    // Auto-scroll to newest live message when search is closed
    LaunchedEffect(visibleMessages.size, prefs.autoScroll, searchState.isOpen) {
        if (!searchState.isOpen && prefs.autoScroll && visibleMessages.isNotEmpty() && isAtBottom) {
            listState.scrollToItem(visibleMessages.lastIndex)
        }
    }

    // Jump to active search match
    LaunchedEffect(searchState.currentMatchIndex, searchState.matchIds) {
        if (searchState.isOpen && searchState.matchIds.isNotEmpty()) {
            val targetId = searchState.matchIds.getOrNull(searchState.currentMatchIndex) ?: return@LaunchedEffect
            val idx = visibleMessages.indexOfFirst { it.id == targetId }
            if (idx >= 0) listState.animateScrollToItem(idx)
        }
    }

    val mentionToken = remember(draft) {
        val lastWord = draft.substringAfterLast(" ")
        if (lastWord.startsWith("@") && lastWord.length >= 1) lastWord.drop(1) else null
    }
    val mentionSuggestions = remember(mentionToken, tab.recentSenders, prefs.maxMentionSuggestions) {
        if (mentionToken == null) emptyList()
        else tab.recentSenders
            .filter { it.startsWith(mentionToken, ignoreCase = true) }
            .take(prefs.maxMentionSuggestions)
    }

    val timeFmt = remember(prefs.use24HourFormat) {
        SimpleDateFormat(if (prefs.use24HourFormat) "HH:mm" else "h:mm a", Locale.getDefault())
    }

    val verticalPad = when (prefs.chatDensity) {
        ChatDensity.COMPACT -> 4.dp
        ChatDensity.NORMAL -> 6.dp
        ChatDensity.RELAXED -> 9.dp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .imePadding()
    ) {
        // Chat Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val statusColor = when (tab.chatConnectionState) {
                        StreamConnectionState.CONNECTED -> KickGreen
                        StreamConnectionState.CONNECTING, StreamConnectionState.RECONNECTING -> ModAmber
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                    Text(
                        text = "#${tab.channelSlug}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (tab.chatConnectionState) {
                            StreamConnectionState.CONNECTING -> s.connecting
                            StreamConnectionState.RECONNECTING -> s.reconnecting
                            else -> "${tab.messages.size}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onToggleSearch(!searchState.isOpen) },
                    modifier = Modifier.testTag("chat_search_toggle")
                ) {
                    Icon(
                        imageVector = if (searchState.isOpen) Icons.Filled.Close else Icons.Filled.Search,
                        contentDescription = s.chatSearchHint,
                        tint = if (searchState.isOpen) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Expandable In-Chat Search Bar
        AnimatedVisibility(visible = searchState.isOpen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = searchState.query,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text(s.chatSearchHint, style = MaterialTheme.typography.bodySmall, maxLines = 1) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KickGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.weight(1f).testTag("chat_search_input")
                    )
                    if (searchState.matchIds.isNotEmpty()) {
                        Text(
                            text = "${searchState.currentMatchIndex + 1}/${searchState.matchIds.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KickGreen
                        )
                        IconButton(onClick = { onSearchStep(-1) }, modifier = Modifier.testTag("chat_search_prev")) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null)
                        }
                        IconButton(onClick = { onSearchStep(1) }, modifier = Modifier.testTag("chat_search_next")) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chips = listOf(
                        ChatSearchFilter.ALL to s.chatFilterAll,
                        ChatSearchFilter.MENTIONS to s.chatFilterMentions,
                        ChatSearchFilter.DELETED to s.chatFilterDeleted,
                        ChatSearchFilter.BACKGROUND to s.chatFilterBackground
                    )
                    chips.forEach { (filter, label) ->
                        FilterChip(
                            selected = searchState.filter == filter,
                            onClick = { onSearchFilterChange(filter) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("chat_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Messages List
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (visibleMessages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchState.isOpen) s.chatNoMatches else s.chatEmptyWaiting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().testTag("chat_messages_list"),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(visibleMessages, key = { _, m -> m.id }) { idx, msg ->
                        if (idx == firstBgIndex) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = KickGreen.copy(alpha = 0.5f))
                                Text(
                                    text = s.unreadBgDivider,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KickGreen
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f), color = KickGreen.copy(alpha = 0.5f))
                            }
                        }

                        val isModerated = msg.moderationStatus != ModerationStatus.ACTIVE
                        val rowBg = when {
                            msg.isMention -> highlightAccent.copy(alpha = 0.14f)
                            isModerated && prefs.deletedBadgeStyle == DeletedBadgeStyle.BORDER -> ModAmber.copy(alpha = 0.08f)
                            prefs.alternatingRows && idx % 2 == 1 -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
                            else -> Color.Transparent
                        }

                        val sideAccent = when {
                            msg.isMention -> highlightAccent
                            isModerated && prefs.deletedBadgeStyle == DeletedBadgeStyle.BORDER -> ModAmber
                            else -> Color.Transparent
                        }

                        val renderedText = remember(msg.content, prefs.showEmotes) {
                            EmoteParser.formatMessageText(msg.content, prefs.showEmotes)
                        }

                        val nameColor = if (prefs.showUserColors) parseColorSafe(msg.senderColorHex, KickGreen)
                        else MaterialTheme.colorScheme.onSurface

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = { selectedMessage = msg }
                                )
                                .padding(horizontal = 10.dp, vertical = verticalPad),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (sideAccent != Color.Transparent) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .padding(top = 2.dp)
                                        .background(sideAccent, RoundedCornerShape(2.dp))
                                        .size(width = 3.dp, height = 16.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = buildAnnotatedString {
                                        if (prefs.showTimestamps) {
                                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (prefs.chatFontSizeSp - 2).coerceAtLeast(9).sp)) {
                                                append("${timeFmt.format(Date(msg.timestamp))} ")
                                            }
                                        }
                                        if (prefs.showBadges && msg.badges.isNotEmpty()) {
                                            msg.badges.take(2).forEach { badge ->
                                                withStyle(SpanStyle(color = KickGreen, fontWeight = FontWeight.Bold, fontSize = (prefs.chatFontSizeSp - 2).coerceAtLeast(9).sp)) {
                                                    append("[${badge.take(3).uppercase()}] ")
                                                }
                                            }
                                        }
                                        withStyle(SpanStyle(color = nameColor, fontWeight = FontWeight.SemiBold)) {
                                            append("${msg.senderName}: ")
                                        }
                                        val bodyColor = if (msg.isSystemMessage) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface
                                        withStyle(SpanStyle(color = bodyColor)) {
                                            append(renderedText)
                                        }
                                    },
                                    fontSize = prefs.chatFontSizeSp.sp,
                                    lineHeight = (prefs.chatFontSizeSp + 5).sp
                                )

                                // Hillitty moderointi- tai mainintamerkintä (alkuperäinen viesti AINA näkyvissä!)
                                if (msg.isMention || (isModerated && prefs.deletedBadgeStyle == DeletedBadgeStyle.MUTED_TAG)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (msg.isMention) {
                                            Text(
                                                text = "@ ${s.mentionBadge}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = highlightAccent
                                            )
                                        }
                                        if (isModerated && prefs.deletedBadgeStyle == DeletedBadgeStyle.MUTED_TAG) {
                                            val tagLabel = when (msg.moderationStatus) {
                                                ModerationStatus.DELETED_BY_MOD -> s.modDeletedTag
                                                ModerationStatus.USER_TIMED_OUT -> s.modTimeoutTag
                                                ModerationStatus.USER_BANNED -> s.modBanTag
                                                ModerationStatus.ACTIVE -> ""
                                            }
                                            if (tagLabel.isNotBlank()) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = ModAmber, modifier = Modifier.size(11.dp))
                                                    Text(tagLabel, style = MaterialTheme.typography.labelSmall, color = ModAmber)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating buttons: Jump to Mention & Back to Live
            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (lastMentionIndex >= 0 && !searchState.isOpen) {
                    SmallFloatingActionButton(
                        onClick = { scope.launch { listState.animateScrollToItem(lastMentionIndex) } },
                        containerColor = highlightAccent,
                        contentColor = OledBlack,
                        modifier = Modifier.testTag("chat_jump_mention_btn")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = s.jumpToMention, modifier = Modifier.size(18.dp))
                    }
                }
                if (!isAtBottom && !searchState.isOpen && visibleMessages.isNotEmpty()) {
                    SmallFloatingActionButton(
                        onClick = { scope.launch { listState.animateScrollToItem(visibleMessages.lastIndex) } },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = KickGreen,
                        modifier = Modifier.testTag("chat_back_to_live_btn")
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = s.backToLive, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // @-Mention Autocomplete Strip
        AnimatedVisibility(visible = mentionSuggestions.isNotEmpty() && isSignedIn) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mentionSuggestions.forEach { user ->
                    Surface(
                        onClick = {
                            val prefix = draft.substringBeforeLast("@")
                            draft = "$prefix@$user "
                        },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, KickGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "@$user",
                            style = MaterialTheme.typography.labelMedium,
                            color = KickGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Reply Banner
        AnimatedVisibility(visible = replyTarget != null) {
            replyTarget?.let { rt ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "@${rt.senderName}: ${rt.content.take(40)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = KickGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { replyTarget = null }) {
                        Icon(Icons.Filled.Close, contentDescription = s.cancel, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Composer / Sign-in Gate
        if (!isSignedIn) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.chatSignInPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onSignInClick,
                    color = KickGreen,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("chat_sign_in_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = OledBlack, modifier = Modifier.size(16.dp))
                        Text(s.chatSignInButton, style = MaterialTheme.typography.labelLarge, color = OledBlack)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(s.chatPlaceholder, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KickGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft, replyTarget?.id)
                            draft = ""
                            replyTarget = null
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = s.chatPlaceholder,
                        tint = if (draft.isNotBlank()) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Long-press quick action dialog
    selectedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { selectedMessage = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text(msg.senderName, style = MaterialTheme.typography.titleMedium, color = KickGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(msg.content, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.size(4.dp))
                    ActionRow(Icons.Filled.ContentCopy, s.actionCopy) {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("chat", "${msg.senderName}: ${msg.content}"))
                        onCopiedFeedback()
                        selectedMessage = null
                    }
                    ActionRow(Icons.AutoMirrored.Filled.Reply, s.actionReply) {
                        replyTarget = msg
                        draft = "@${msg.senderName} $draft"
                        selectedMessage = null
                    }
                    ActionRow(Icons.Filled.AlternateEmail, s.actionAddHighlight) {
                        onAddHighlight(msg.senderName)
                        selectedMessage = null
                    }
                    ActionRow(Icons.Filled.Block, s.actionAddBlocked) {
                        onAddBlockedWord(msg.content.split(" ").firstOrNull().orEmpty())
                        selectedMessage = null
                    }
                    ActionRow(Icons.Filled.BookmarkAdd, s.actionBookmarkMsg) {
                        onBookmarkMessage(msg)
                        selectedMessage = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMessage = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = KickGreen, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
