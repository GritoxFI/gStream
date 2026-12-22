package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.FavoriteChannelEntity
import com.example.data.db.StreamBookmarkEntity
import com.example.data.db.WatchHistoryEntity
import com.example.data.model.StreamViewMode
import com.example.i18n.appStrings
import com.example.ui.components.ChannelListCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.KickGreen
import com.example.ui.theme.OledBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteChannelEntity>,
    onRefresh: () -> Unit,
    onOpenChannel: (String, StreamViewMode?, Boolean) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    Box(modifier = modifier.fillMaxSize().background(OledBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(s.navFavorites, style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("favorites_refresh_btn")) {
                    Icon(Icons.Filled.Refresh, contentDescription = s.refreshAll, tint = KickGreen)
                }
            }

            if (favorites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                    EmptyStateCard(
                        icon = Icons.Filled.Favorite,
                        title = s.favoritesEmptyTitle,
                        body = s.favoritesEmptyBody
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites, key = { it.slug }) { fav ->
                        ChannelListCard(
                            slug = fav.slug,
                            displayName = fav.displayName,
                            avatarUrl = fav.avatarUrl,
                            categoryName = fav.categoryName,
                            isLive = fav.isLiveCache,
                            viewerCount = fav.viewerCountCache,
                            isFavorite = true,
                            onOpen = { onOpenChannel(fav.slug, null, true) },
                            onAddTab = { onOpenChannel(fav.slug, null, false) },
                            onOpenChatOnly = { onOpenChannel(fav.slug, StreamViewMode.CHAT_ONLY, true) },
                            onToggleFavorite = { onRemoveFavorite(fav.slug) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    history: List<WatchHistoryEntity>,
    bookmarks: List<StreamBookmarkEntity>,
    onOpenChannel: (String) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    var selectedTab by remember { mutableIntStateOf(0) }
    val dateFmt = remember { SimpleDateFormat("dd.MM. HH:mm", Locale.getDefault()) }

    Box(modifier = modifier.fillMaxSize().background(OledBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.navHistory, style = MaterialTheme.typography.headlineMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("history_seg_history")
                    ) { Text(s.tabHistory) }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("history_seg_bookmarks")
                    ) { Text(s.tabBookmarks) }
                }
            }

            if (selectedTab == 0) {
                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Filled.History,
                            title = s.historyEmptyTitle,
                            body = s.historyEmptyBody
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(history, key = { it.id }) { item ->
                            Surface(
                                onClick = { onOpenChannel(item.channelSlug) },
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = KickGreen)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.displayName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            item.streamTitle.ifBlank { "#${item.channelSlug}" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${dateFmt.format(Date(item.lastWatchedAt))} · ${item.lastMode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteHistory(item.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (bookmarks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Filled.Bookmark,
                            title = s.tabBookmarks,
                            body = s.bookmarksEmptyBody
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Surface(
                                onClick = { onOpenChannel(bm.channelSlug) },
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(bm.timestampLabel, style = MaterialTheme.typography.labelMedium, color = KickGreen)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.displayName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            bm.note.ifBlank { "#${bm.channelSlug}" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
