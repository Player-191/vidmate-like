package com.antigravity.feature.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.antigravity.core.ui.components.CategoryChips
import com.antigravity.core.ui.components.CategoryItem
import com.antigravity.core.ui.components.FeedSkeleton
import com.antigravity.core.ui.components.VideoCard
import com.antigravity.core.ui.components.VideoCardData
import com.antigravity.core.ui.components.VideoCardSkeleton
import com.antigravity.core.ui.components.VideoItem
import com.antigravity.domain.model.Video
import com.antigravity.domain.model.VideoCategory

/**
 * Feed Screen - Main home screen with video discovery.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onVideoClick: (String) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trendingVideos = viewModel.trendingVideos.collectAsLazyPagingItems()
    val continueWatching by viewModel.continueWatching.collectAsStateWithLifecycle()

    val isRefreshing = trendingVideos.loadState.refresh is LoadState.Loading

    Scaffold(
        topBar = {
            FeedTopBar(
                onSearchClick = onSeeAllClick,
                onNotificationClick = { /* TODO */ }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.onAction(FeedAction.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Show skeleton while loading initially
            AnimatedVisibility(
                visible = trendingVideos.loadState.refresh is LoadState.Loading && 
                          trendingVideos.itemCount == 0,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                FeedSkeleton()
            }

            // Main content
            AnimatedVisibility(
                visible = trendingVideos.itemCount > 0 || 
                          trendingVideos.loadState.refresh !is LoadState.Loading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                FeedContent(
                    trendingVideos = trendingVideos,
                    continueWatching = continueWatching,
                    categories = viewModel.categories,
                    selectedCategory = uiState.selectedCategory,
                    onCategoryClick = { category ->
                        viewModel.onAction(FeedAction.SelectCategory(category))
                    },
                    onVideoClick = onVideoClick,
                    onFavoriteClick = { video ->
                        viewModel.onAction(FeedAction.ToggleFavorite(video))
                    },
                    onSeeAllClick = onSeeAllClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedTopBar(
    onSearchClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "🚀",
                    fontSize = 24.sp
                )
                Text(
                    text = "Anti-Gravity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onNotificationClick) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
    )
}

@Composable
private fun FeedContent(
    trendingVideos: LazyPagingItems<Video>,
    continueWatching: List<Video>,
    categories: List<VideoCategory?>,
    selectedCategory: VideoCategory?,
    onCategoryClick: (VideoCategory?) -> Unit,
    onVideoClick: (String) -> Unit,
    onFavoriteClick: (Video) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Category chips
        item {
            CategoryChips(
                categories = categories.map { category ->
                    CategoryItem(
                        id = category?.name ?: "all",
                        name = category?.displayName ?: "All"
                    )
                },
                selectedId = selectedCategory?.name ?: "all",
                onCategoryClick = { item ->
                    val category = categories.find { it?.name == item.id }
                    onCategoryClick(category)
                }
            )
        }

        // Continue Watching Section
        if (continueWatching.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "📺 Continue Watching",
                    onSeeAllClick = onSeeAllClick
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continueWatching) { video ->
                        VideoItem(
                            video = video.toCardData(),
                            onClick = { onVideoClick(video.id) },
                            onMoreClick = { /* TODO */ },
                            modifier = Modifier.fillParentMaxWidth(0.85f)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        // Trending Section Header
        item {
            SectionHeader(
                title = "🔥 Trending Now",
                onSeeAllClick = onSeeAllClick
            )
        }

        // Trending Videos
        items(
            count = trendingVideos.itemCount,
            key = { index -> trendingVideos[index]?.id ?: index }
        ) { index ->
            val video = trendingVideos[index]
            if (video != null) {
                VideoCard(
                    video = video.toCardData(),
                    onClick = { onVideoClick(video.id) },
                    onFavoriteClick = { onFavoriteClick(video) },
                    onDownloadClick = { onVideoClick(video.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            } else {
                VideoCardSkeleton(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Loading indicator for pagination
        if (trendingVideos.loadState.append is LoadState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VideoCardSkeleton()
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        androidx.compose.material3.TextButton(onClick = onSeeAllClick) {
            Text(
                text = "See All",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Extension to convert Video domain model to UI data class.
 */
private fun Video.toCardData(): VideoCardData {
    return VideoCardData(
        id = id,
        title = title,
        thumbnailUrl = thumbnailUrl,
        channelName = channelName,
        viewCount = viewCount,
        duration = duration,
        uploadedAt = uploadedAt,
        isFavorite = isFavorite
    )
}
