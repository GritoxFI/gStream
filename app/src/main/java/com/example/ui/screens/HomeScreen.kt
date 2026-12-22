package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.FavoriteChannelEntity
import com.example.data.db.StreamBookmarkEntity
import com.example.data.db.WatchHistoryEntity
import com.example.data.model.KickChannelInfo
import com.example.data.model.MultistreamTab
import com.example.data.model.StreamViewMode
import com.example.i18n.appStrings
import com.example.ui.components.ChannelListCard
import com.example.ui.components.LiveBadgePill
import com.example.ui.theme.KickGreen
import com.example.ui.theme.KickGreenContainer
import com.example.ui.theme.OledBlack

@Composable
fun HomeScreen(
    favorites: List<FavoriteChannelEntity>,
    history: List<WatchHistoryEntity>,
    bookmarks: List<StreamBookmarkEntity>,
    openTabs: List<MultistreamTab>,
    searchResult: KickChannelInfo?,
    isSearching: Boolean,
    searchError: String?,
    onSearchChannel: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenChannel: (String, StreamViewMode?, Boolean) -> Unit,
    onToggleFavorite: (String, String, String?, String, Boolean, Int) -> Unit,
    onReturnToPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val focusManager = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    val favSlugs = remember(favorites) { favorites.map { it.slug }.toSet() }
    val quickSlugs = remember { listOf("xqc", "trainwreckstv", "adinross", "roshtein", "nickmercs", "stake") }

    Box(modifier = modifier.fillMaxSize().background(OledBlack), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // OLED Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_oled_wave),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x55000000), Color(0xBB000000), OledBlack)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White
                            )
                            LiveBadgePill(label = s.unofficialTag.uppercase(), isLive = true)
                        }
                        Text(
                            text = s.homeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Search Bar
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(s.searchChannelHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = KickGreen)
                        },
                        trailingIcon = {
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = KickGreen)
                            } else if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    onClearSearch()
                                }) {
                                    Icon(Icons.Filled.Clear, contentDescription = s.cancel)
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        if (query.isNotBlank()) {
                                            focusManager.clearFocus()
                                            onSearchChannel(query)
                                        }
                                    },
                                    modifier = Modifier.testTag("home_search_submit")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = s.openStream)
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (query.isNotBlank()) {
                                focusManager.clearFocus()
                                onSearchChannel(query)
                            }
                        }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KickGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("home_channel_search_input")
                    )

                    // Quick starter chips
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${s.popularStartersTitle}:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        quickSlugs.forEach { slug ->
                            Surface(
                                onClick = {
                                    query = slug
                                    onSearchChannel(slug)
                                },
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.testTag("quick_chip_$slug")
                            ) {
                                Text(
                                    text = "#$slug",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    // Search result card
                    AnimatedVisibility(visible = searchResult != null) {
                        searchResult?.let { info ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!searchError.isNullOrBlank()) {
                                    Text(
                                        text = searchError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                ChannelListCard(
                                    slug = info.slug,
                                    displayName = info.displayName,
                                    avatarUrl = info.avatarUrl,
                                    categoryName = info.categoryName.ifBlank { info.streamTitle },
                                    isLive = info.isLive,
                                    viewerCount = info.viewerCount,
                                    isFavorite = info.slug in favSlugs,
                                    onOpen = { onOpenChannel(info.slug, null, true) },
                                    onAddTab = { onOpenChannel(info.slug, null, false) },
                                    onOpenChatOnly = { onOpenChannel(info.slug, StreamViewMode.CHAT_ONLY, true) },
                                    onToggleFavorite = {
                                        onToggleFavorite(
                                            info.slug, info.displayName, info.avatarUrl,
                                            info.categoryName, info.isLive, info.viewerCount
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Active Multistream return banner
            if (openTabs.isNotEmpty()) {
                item {
                    Surface(
                        onClick = onReturnToPlayer,
                        color = KickGreenContainer,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, KickGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("return_to_player_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Tab, contentDescription = null, tint = KickGreen)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.activeSessionsBanner}: ${openTabs.size}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = KickGreen
                                )
                                Text(
                                    text = openTabs.joinToString(" · ") { it.displayName },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = s.returnToPlayer,
                                style = MaterialTheme.typography.labelLarge,
                                color = KickGreen
                            )
                        }
                    }
                }
            }

            // Continue Watching
            history.firstOrNull()?.let { latest ->
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = KickGreen, modifier = Modifier.size(18.dp))
                            Text(s.continueWatching, style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            onClick = { onOpenChannel(latest.channelSlug, null, true) },
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().testTag("continue_watching_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = KickGreen, modifier = Modifier.size(36.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(latest.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        latest.streamTitle.ifBlank { "#${latest.channelSlug}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = s.openStream, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Live / Pinned Favorites
            if (favorites.isNotEmpty()) {
                item {
                    Text(
                        text = s.navFavorites,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(favorites.take(4), key = { it.slug }) { fav ->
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
                        onToggleFavorite = {
                            onToggleFavorite(fav.slug, fav.displayName, fav.avatarUrl, fav.categoryName, fav.isLiveCache, fav.viewerCountCache)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Recent Bookmarks
            if (bookmarks.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = KickGreen, modifier = Modifier.size(18.dp))
                            Text(s.quickBookmarks, style = MaterialTheme.typography.titleMedium)
                        }
                        bookmarks.take(3).forEach { bm ->
                            Surface(
                                onClick = { onOpenChannel(bm.channelSlug, null, true) },
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = bm.timestampLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KickGreen
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.displayName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            bm.note.ifBlank { "#${bm.channelSlug}" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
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
