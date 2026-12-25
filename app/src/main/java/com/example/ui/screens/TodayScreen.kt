package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.DataStatus
import com.example.domain.HistoryCategory
import com.example.domain.HistorySurprise
import com.example.ui.components.CategoryStampChip
import com.example.ui.components.CompactSurpriseCard
import com.example.ui.components.EditorialRule
import com.example.ui.components.HistoryImageBanner
import com.example.ui.components.YearCatalogBadge
import com.example.ui.components.shareSurprise
import com.example.ui.theme.CrimsonSealDeep
import com.example.ui.theme.GoldSealHighlight
import com.example.ui.theme.WarmWhite

@Composable
fun TodayScreen(
    dateHeader: String,
    featuredSurprise: HistorySurprise?,
    isRevealed: Boolean,
    streakCount: Int,
    status: DataStatus,
    selectedCategory: HistoryCategory?,
    otherSurprises: List<HistorySurprise>,
    onBreakSeal: () -> Unit,
    onDrawAnother: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectCategory: (HistoryCategory?) -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleBookmark: (HistorySurprise) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                TodayTopHeader(
                    dateHeader = dateHeader,
                    streakCount = streakCount,
                    isLoading = status is DataStatus.Loading,
                    onRefresh = onRefresh,
                    onOpenSettings = onOpenSettings,
                )
            }

            if (status is DataStatus.OfflineFallback) {
                item {
                    OfflineNoticeBanner(message = status.message)
                }
            }

            item {
                AnimatedContent(
                    targetState = Pair(isRevealed, featuredSurprise?.id),
                    transitionSpec = {
                        (fadeIn(tween(320)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        )) togetherWith fadeOut(tween(180))
                    },
                    label = "daily_surprise_reveal",
                ) { (revealed, _) ->
                    val surprise = featuredSurprise
                    if (!revealed || surprise == null) {
                        SealedDispatchCard(
                            clueEra = surprise?.eraLabel ?: "Across the Centuries",
                            clueCategory = surprise?.category?.displayLabel ?: "Curated",
                            onBreakSeal = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBreakSeal()
                            },
                        )
                    } else {
                        RevealedFeaturedCard(
                            surprise = surprise,
                            onOpenDetail = { onOpenDetail(surprise.id) },
                            onToggleBookmark = { onToggleBookmark(surprise) },
                            onShare = { shareSurprise(context, surprise) },
                            onDrawAnother = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDrawAnother()
                            },
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(2.dp))
                EditorialRule()
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.today_headline_on_this_day),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = if (status is DataStatus.Live) {
                                    stringResource(R.string.today_source_live)
                                } else {
                                    stringResource(R.string.today_source_curated)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    val filterCategories = listOf(
                        null to stringResource(R.string.cat_all),
                        HistoryCategory.SELECTED to stringResource(R.string.cat_selected),
                        HistoryCategory.EVENTS to stringResource(R.string.cat_events),
                        HistoryCategory.BIRTHS to stringResource(R.string.cat_births),
                        HistoryCategory.HOLIDAYS to stringResource(R.string.cat_holidays),
                        HistoryCategory.CURATED to stringResource(R.string.cat_curated),
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filterCategories, key = { it.first?.storageKey ?: "all" }) { (category, label) ->
                            CategoryStampChip(
                                label = label,
                                selected = selectedCategory == category,
                                onClick = { onSelectCategory(category) },
                                modifier = Modifier.testTag("today_filter_${category?.storageKey ?: "all"}"),
                            )
                        }
                    }
                }
            }

            items(otherSurprises, key = { it.id }) { surprise ->
                CompactSurpriseCard(
                    surprise = surprise,
                    onClick = { onOpenDetail(surprise.id) },
                    onToggleBookmark = { onToggleBookmark(surprise) },
                )
            }

            if (otherSurprises.isEmpty() && status !is DataStatus.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.explore_no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayTopHeader(
    dateHeader: String,
    streakCount: Int,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = dateHeader,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            if (streakCount > 0) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.today_streak_label, streakCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("today_refresh_button"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.today_refresh_desc),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("today_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.today_settings_desc),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineNoticeBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SealedDispatchCard(
    clueEra: String,
    clueCategory: String,
    onBreakSeal: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "seal_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wax_seal_scale",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_mystery_envelope)
    } else {
        null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onBreakSeal)
            .testTag("sealed_dispatch_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, GoldSealHighlight.copy(alpha = 0.55f)),
        tonalElevation = 4.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 4.35f),
        ) {
            AsyncImage(
                model = R.drawable.img_mystery_envelope,
                contentDescription = stringResource(R.string.envelope_image_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x9918120D),
                                Color(0x5518120D),
                                Color(0xDC18120D),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color(0xB31F1711),
                    border = BorderStroke(1.dp, GoldSealHighlight.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldSealHighlight,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.seal_ready_eyebrow).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmWhite,
                        )
                    }
                }

                // Tactile Wax Seal trigger
                Surface(
                    onClick = onBreakSeal,
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(92.dp)
                        .testTag("break_seal_button"),
                    shape = CircleShape,
                    color = CrimsonSealDeep,
                    border = BorderStroke(2.5.dp, GoldSealHighlight.copy(alpha = 0.85f)),
                    shadowElevation = 10.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.seal_action),
                                tint = GoldSealHighlight,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "UNSEAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmWhite,
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.seal_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmWhite,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.seal_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmWhite.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.seal_clue_format, clueEra, clueCategory),
                        style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                        color = GoldSealHighlight,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun RevealedFeaturedCard(
    surprise: HistorySurprise,
    onOpenDetail: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onDrawAnother: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .clickable(onClick = onOpenDetail)
                .testTag("featured_revealed_card"),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 2.dp,
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                ) {
                    HistoryImageBanner(
                        imageUrl = surprise.imageUrl,
                        contentDescription = surprise.headline,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x44000000),
                                        Color.Transparent,
                                        Color(0xAA17120D),
                                    ),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        YearCatalogBadge(
                            yearLabel = surprise.yearLabel,
                            emphasized = true,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xB31F1711),
                        ) {
                            Text(
                                text = surprise.eraLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Text(
                        text = surprise.category.displayLabel.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldSealHighlight,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    )
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = surprise.headline,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = surprise.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Button(
                            onClick = onOpenDetail,
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("featured_read_story_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.detail_read_more),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.testTag("featured_bookmark_button"),
                            ) {
                                Icon(
                                    imageVector = if (surprise.isBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Outlined.BookmarkBorder
                                    },
                                    contentDescription = stringResource(
                                        if (surprise.isBookmarked) R.string.detail_bookmark_remove
                                        else R.string.detail_bookmark_add,
                                    ),
                                    tint = if (surprise.isBookmarked) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier.testTag("featured_share_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = stringResource(R.string.detail_share_desc),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onDrawAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("surprise_again_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.today_surprise_again),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
