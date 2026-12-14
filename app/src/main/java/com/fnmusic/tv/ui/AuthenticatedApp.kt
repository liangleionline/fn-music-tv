@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.fnmusic.tv.ui

import android.graphics.Bitmap
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import androidx.tv.material3.Button as TvMaterialButton
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Border
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.Text
import com.fnmusic.tv.AuthenticatedAppDependencies
import com.fnmusic.tv.CrashLogStore
import com.fnmusic.tv.NowPlayingPresentation
import com.fnmusic.tv.NowPlayingResourceState
import com.fnmusic.tv.decodeArtwork
import com.fnmusic.tv.core.data.repository.CurrentLyrics
import com.fnmusic.tv.core.data.repository.FolderChildren
import com.fnmusic.tv.core.data.repository.FolderDir
import com.fnmusic.tv.core.data.repository.SearchResults
import com.fnmusic.tv.core.data.repository.SessionState
import com.fnmusic.tv.core.model.Album
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import com.fnmusic.tv.core.model.Artist
import com.fnmusic.tv.core.model.CoverVariant
import com.fnmusic.tv.core.model.Page
import com.fnmusic.tv.core.model.PlayerStyle
import com.fnmusic.tv.core.model.Playlist
import com.fnmusic.tv.core.model.Track
import com.fnmusic.tv.core.model.playback.QueueSource
import com.fnmusic.tv.core.model.playback.QueueKind
import com.fnmusic.tv.core.model.playback.PlayMode
import com.fnmusic.tv.core.model.playback.PlaybackQueueItem
import com.fnmusic.tv.core.model.playback.NowPlayingIdentity
import com.fnmusic.tv.core.model.playback.MAX_ACTIVE_QUEUE_ITEMS
import com.fnmusic.tv.core.model.playback.QueuePageItem
import com.fnmusic.tv.core.model.playback.QueuePageSegment
import com.fnmusic.tv.core.model.playback.boundedQueueWindow
import com.fnmusic.tv.core.playback.PlaybackUiState
import com.fnmusic.tv.core.playback.PlaybackProgressState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.sqrt

private val LocalAuthenticatedDependencies = staticCompositionLocalOf<AuthenticatedAppDependencies> {
    error("Missing authenticated app dependencies")
}

internal val LocalLibraryRetainedState = staticCompositionLocalOf<LibraryRetainedStateStore> {
    error("Missing library retained state")
}

private const val FULL_CATALOG_PAGE_SIZE = 12

@Composable
internal fun AuthenticatedApp(
    container: AuthenticatedAppDependencies,
    session: SessionState.SignedIn,
    playback: PlaybackUiState,
    onExitApplication: () -> Unit,
) {
    var stack by remember(session.user.guid) { mutableStateOf(listOf<LibraryRoute>(LibraryRoute.Home)) }
    var lastHomeBackAt by remember(session.user.guid) { mutableStateOf(0L) }
    val route = stack.last()
    val context = LocalContext.current
    val stateHolder = rememberSaveableStateHolder()
    val retainedScope = rememberCoroutineScope()
    val retainedState = remember(session.user.guid, retainedScope) {
        LibraryRetainedStateStore(retainedScope)
    }
    val routeStateLifecycle = remember(session.user.guid) { LibraryRouteStateLifecycle() }
    val playerVisualContinuity = remember(session.user.guid) { PlayerVisualContinuity() }
    val open: (LibraryRoute) -> Unit = { stack = stack + it }
    val root: (LibraryRoute) -> Unit = { stack = listOf(it) }
    val back: () -> Unit = { if (stack.size > 1) stack = stack.dropLast(1) }
    // 打开 App / 回到前台时自动同步服务器歌单（只读，不反向写入服务器）。
    // 首次进入由首页首次加载即可拿到最新数据；此后每次回到前台都强制刷新歌单列表，
    // 使服务器端新增/改名/删除的歌单同步显示。首页与“全部歌单”共用同一份歌单状态。
    var playlistResumeSynced by remember(session.user.guid) { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (playlistResumeSynced) {
            val playlistState = retainedState.list<Playlist>("playlists")
            retainedState.syncList(playlistState) {
                container.musicRepository.playlists(forceRefresh = true)
            }
        } else {
            playlistResumeSynced = true
        }
    }
    // 登录后后台预热搜索索引（歌手、专辑全量载入内存），保证搜索即时返回且覆盖完整；账号切换时自动重建
    LaunchedEffect(session.user.guid) {
        runCatching { container.musicRepository.warmSearchIndex() }
    }
    LaunchedEffect(route) {
        container.updateController.setAutomaticPromptAllowed(route !is LibraryRoute.Player)
    }
    DisposableEffect(container.updateController) {
        onDispose { container.updateController.setAutomaticPromptAllowed(true) }
    }
    LaunchedEffect(route.storageKey()) { lastHomeBackAt = 0L }
    LaunchedEffect(stack) {
        routeStateLifecycle.update(stack).forEach { removedRoute ->
            stateHolder.removeState(removedRoute.storageKey())
            retainedState.remove(removedRoute.retainedStateKeys())
        }
    }
    BackHandler {
        when {
            stack.size > 1 -> stack = stack.dropLast(1)
            route == LibraryRoute.My -> root(LibraryRoute.Home)
            route == LibraryRoute.Home -> {
                val now = SystemClock.elapsedRealtime()
                if (isHomeBackConfirmed(lastHomeBackAt, now)) {
                    lastHomeBackAt = 0L
                    onExitApplication()
                } else {
                    lastHomeBackAt = now
                    Toast.makeText(context, "再按一次退出", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    LaunchedEffect(playback.error) {
        if (playback.error?.requiresSessionVerification == true) {
            container.authenticatedActions.verifyCurrentSession()
        }
    }

    stateHolder.SaveableStateProvider(route.storageKey()) {
        CompositionLocalProvider(
            LocalAuthenticatedDependencies provides container,
            LocalLibraryRetainedState provides retainedState,
        ) {
            when (route) {
        LibraryRoute.Home -> BrowseHome(
            container,
            playback,
            onMy = { root(LibraryRoute.My) },
            onSearch = { open(LibraryRoute.Search) },
            onPlaylist = { open(LibraryRoute.PlaylistDetail(it)) },
            onFavorites = { open(LibraryRoute.Favorites) },
            onFolders = { open(LibraryRoute.Folders) },
            onAll = { open(LibraryRoute.AllPlaylists) },
            onPlayer = { open(LibraryRoute.Player(null)) },
        )
        LibraryRoute.My -> BrowseMy(
            container,
            session,
            playback,
            onHome = { root(LibraryRoute.Home) },
            onSearch = { open(LibraryRoute.Search) },
            onArtists = { open(LibraryRoute.Artists) },
            onAlbums = { open(LibraryRoute.Albums) },
            onAllTracks = { open(LibraryRoute.AllTracks) },
            onPlaylists = { open(LibraryRoute.AllPlaylists) },
            onPlaylist = { open(LibraryRoute.PlaylistDetail(it)) },
            onArtist = { open(LibraryRoute.ArtistDetail(it)) },
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onSettings = { open(LibraryRoute.Settings) },
            onPlayer = { open(LibraryRoute.Player(null)) },
        )
        LibraryRoute.AllPlaylists -> AllPlaylists(container, onOpen = { open(LibraryRoute.PlaylistDetail(it)) })
        LibraryRoute.Folders -> FolderBrowserScreen(
            container,
            onPlayTrack = { open(LibraryRoute.Player(it)) },
            onBack = back,
        )
        LibraryRoute.Search -> SearchScreen(
            container,
            onPlayTrack = { open(LibraryRoute.Player(it)) },
            onOpenPlaylist = { open(LibraryRoute.PlaylistDetail(it)) },
            onOpenArtist = { open(LibraryRoute.ArtistDetail(it)) },
            onOpenAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onBack = back,
        )
        is LibraryRoute.PlaylistDetail -> TrackCollection(
            container = container,
            stateKey = "playlist:${route.playlist.guid.value}:tracks",
            title = route.playlist.name,
            coverId = route.playlist.coverId,
            loader = { container.musicRepository.playlistTracks(route.playlist.guid.value, it) },
            queueSource = { sort -> QueueSource.Playlist(route.playlist.guid.value, sort) },
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "歌单",
                declaredTrackCount = route.playlist.trackCount,
                onBack = back,
            ),
        )
        LibraryRoute.Artists -> ArtistGrid(container, onOpen = { open(LibraryRoute.ArtistDetail(it)) })
        LibraryRoute.Albums -> AlbumGrid(container, onOpen = { open(LibraryRoute.AlbumDetail(it)) })
        LibraryRoute.AllTracks -> TrackCollection(
            container = container,
            stateKey = "all-tracks",
            title = "全部歌曲",
            coverId = null,
            loader = container.musicRepository::allTracks,
            queueSource = QueueSource::LibraryAllTracks,
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "音乐库",
                artworkFallback = CollectionArtworkFallback.Collection,
                onBack = back,
            ),
            primaryAction = TrackCollectionPrimaryAction.StartRoam {
                open(LibraryRoute.Player(null))
            },
        )
        LibraryRoute.Favorites -> {
            val favoriteState by container.musicRepository.favoriteState.collectAsStateWithLifecycle()
            TrackCollection(
                container = container,
                stateKey = "favorites:tracks",
                title = "收藏",
                loader = container.musicRepository::favoriteTracks,
                queueSource = QueueSource::Favorites,
                onPlayer = { open(LibraryRoute.Player(it)) },
                detailHeader = TrackDetailHeader(
                    kind = "收藏",
                    artworkFallback = CollectionArtworkFallback.Favorites,
                    onBack = back,
                ),
                contentRevision = favoriteState.revision,
                emptyMessage = "还没有收藏歌曲",
            )
        }
        is LibraryRoute.ArtistDetail -> ArtistDetail(
            container = container,
            artist = route.artist,
            onBack = back,
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onPlayer = { open(LibraryRoute.Player(it)) },
        )
        is LibraryRoute.AlbumDetail -> TrackCollection(
            container = container,
            stateKey = "album:${route.album.guid.value}:tracks",
            title = route.album.name,
            subtitle = route.album.artistName.orEmpty(),
            coverId = route.album.coverId,
            loader = { container.musicRepository.albumTracksPage(route.album.sourceGuids.map { it.value }, it) },
            queueSource = { sort ->
                QueueSource.Album(
                    route.album.guid.value,
                    sort,
                    route.album.sourceGuids.map { it.value },
                )
            },
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "专辑",
                extraMetadata = route.album.releaseDate,
                declaredTrackCount = route.album.trackCount,
                onBack = back,
            ),
            discGrouped = true,
        )
        is LibraryRoute.Player -> {
            // 点击歌曲（文件夹 / 搜索结果等直接 open(Player(track)) 的入口）：
            // 在路由层统一消费 track——若当前队列还没有这首曲目则立即播放；
            // 队列已包含（如 TrackCollection.play() 已先播放整条队列再导航）则只打开界面不重复播放。
            val pendingTrack = route.track
            val pendingGuid = pendingTrack?.guid?.value
            LaunchedEffect(pendingGuid) {
                val track = pendingTrack ?: return@LaunchedEffect
                val controller = container.playbackController
                val alreadyQueued = controller.state.value.queueItems.any { it.mediaId == track.guid.value }
                if (!alreadyQueued) {
                    val prepared = container.musicRepository.prepare(track)
                    controller.playQueue(listOf(prepared), autoPlay = true)
                }
            }
            ImmersivePlayer(
            container = container,
            playback = playback,
            visualContinuity = playerVisualContinuity,
            onExitRoam = {
                retainedScope.launch {
                    stack = if (container.playbackController.exitRoamDurably()) {
                        stack.dropLast(1) + LibraryRoute.Player(null)
                    } else {
                        listOf(LibraryRoute.Home)
                    }
                }
            },
        )
        }
                LibraryRoute.Settings -> SettingsScreen(container)
            }
        }
    }
}

@Composable
private fun LibraryTopBar(
    playback: PlaybackUiState,
    selectedHome: Boolean,
    onHome: () -> Unit,
    onMy: () -> Unit,
    onSearch: () -> Unit,
    onPlayer: () -> Unit,
    modifier: Modifier = Modifier,
    nowPlayingFocus: FocusRequester,
    homeTabFocus: FocusRequester,
    myTabFocus: FocusRequester,
    searchFocus: FocusRequester,
    contentDownFocus: FocusRequester,
) {
    Row(
        Modifier.fillMaxWidth().height(70.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (playback.hasMedia) {
            NowPlayingPill(
                playback = playback,
                onClick = onPlayer,
                modifier = modifier
                    .focusProperties {
                        right = searchFocus
                        down = contentDownFocus
                    }
                    .focusRequester(nowPlayingFocus),
            )
        } else {
            Spacer(Modifier)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryTab(
                label = "搜索",
                selected = false,
                modifier = Modifier
                    .focusProperties {
                        left = if (playback.hasMedia) nowPlayingFocus else homeTabFocus
                        right = homeTabFocus
                        down = contentDownFocus
                    }
                    .focusRequester(searchFocus),
                onClick = onSearch,
            )
            SegmentedLibraryTabs(
                selectedHome = selectedHome,
                homeFocus = homeTabFocus,
                myFocus = myTabFocus,
                searchFocus = searchFocus,
                contentDownFocus = contentDownFocus,
                onHome = onHome,
                onMy = onMy,
            )
        }
    }
}

@Composable
private fun SegmentedLibraryTabs(
    selectedHome: Boolean,
    homeFocus: FocusRequester,
    myFocus: FocusRequester,
    searchFocus: FocusRequester,
    contentDownFocus: FocusRequester,
    onHome: () -> Unit,
    onMy: () -> Unit,
) {
    val containerShape = CircleShape
    Row(
        modifier = Modifier
            .size(width = 162.dp, height = 49.dp)
            .background(FnColors.SurfaceAlt, containerShape)
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), containerShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LibraryTab(
            label = "首页",
            selected = selectedHome,
            modifier = Modifier
                .focusProperties {
                    left = searchFocus
                    right = myFocus
                    down = contentDownFocus
                }
                .focusRequester(homeFocus),
            onClick = { if (!selectedHome) onHome() },
        )
        LibraryTab(
            label = "我的",
            selected = !selectedHome,
            modifier = Modifier
                .focusProperties {
                    left = homeFocus
                    right = FocusRequester.Cancel
                    down = contentDownFocus
                }
                .focusRequester(myFocus),
            onClick = { if (selectedHome) onMy() },
        )
    }
}

@Composable
private fun LibraryTab(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        modifier = modifier
            .size(width = 78.dp, height = 43.dp)
            .semantics { this.selected = selected },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) FnColors.Coral else Color.Transparent,
            contentColor = if (selected) FnColors.Background else FnColors.Muted,
            focusedContainerColor = if (selected) FnColors.Amber else FnColors.FocusFill,
            focusedContentColor = if (selected) FnColors.Background else FnColors.Text,
            pressedContainerColor = FnColors.Amber,
            pressedContentColor = FnColors.Background,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 21.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
internal fun NowPlayingPill(
    playback: PlaybackUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val shape = CircleShape
    val coverId = playback.coverId
    val fontScale = LocalDensity.current.fontScale
    val pillHeight = (42f + (fontScale - 1f).coerceAtLeast(0f) * 28f).dp
    Button(
        onClick = onClick,
        modifier = modifier
            .size(width = 186.dp, height = pillHeight)
            .semantics { contentDescription = "当前播放：${playback.title}" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.04f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.SurfaceAlt,
            contentColor = FnColors.Text,
            focusedContainerColor = Color(0xFF1D2632),
            focusedContentColor = FnColors.Text,
            pressedContainerColor = Color(0xFF232E3C),
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(start = 5.dp, top = 4.5.dp, end = 9.dp, bottom = 4.5.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (coverId != null) {
                RemoteArtwork(
                    container = LocalAuthenticatedDependencies.current,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(27.dp),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = { NowPlayingArtworkFallback(playback.title) },
                )
            } else {
                NowPlayingArtworkFallback(playback.title)
            }
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(3.5.dp).background(if (playback.isPlaying) FnColors.Coral else FnColors.Muted, CircleShape))
                    Spacer(Modifier.width(3.5.dp))
                    Text(
                        if (playback.isPlaying) "正在播放" else "已暂停",
                        color = FnColors.Muted,
                        fontSize = 9.sp,
                        lineHeight = 9.sp,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(1.5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        playback.title.ifBlank { "正在播放" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = onTitleTextLayout,
                        modifier = Modifier.weight(1f),
                    )
                    if (playback.artist.isNotBlank()) {
                        Spacer(Modifier.width(4.5.dp))
                        Text(
                            playback.artist,
                            color = FnColors.Muted,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(0.62f, fill = false),
                        )
                    }
                }
            }
            Spacer(Modifier.width(5.dp))
            Text("›", color = FnColors.Muted, fontSize = 17.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun NowPlayingArtworkFallback(title: String) {
    Box(
        Modifier.size(27.dp).background(Color(0xFF20332E), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title.trim().take(1).ifBlank { "音" }.uppercase(),
            color = FnColors.Teal,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun BrowseHome(
    container: AuthenticatedAppDependencies,
    playback: PlaybackUiState,
    onMy: () -> Unit,
    onSearch: () -> Unit,
    onPlaylist: (Playlist) -> Unit,
    onFavorites: () -> Unit,
    onFolders: () -> Unit,
    onAll: () -> Unit,
    onPlayer: () -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val preferences by container.appPreferences.state.collectAsStateWithLifecycle()
    val playlistState = retainedStore.list<Playlist>("playlists")
    val albumState = retainedStore.paged<Album>("grid:albums")
    val favoritePreviewState = retainedStore.paged<Track>("home:favorites-preview")
    val favoriteLibraryState by container.musicRepository.favoriteState.collectAsStateWithLifecycle()
    val playlistSnapshot = playlistState.snapshot
    val playlists = playlistSnapshot.entries
    // 首页只展示用户排序后的前 3 个歌单 + “全部歌单”入口。
    val homePlaylists = applyPlaylistOrder(playlists, preferences.playlistOrder).take(3)
    val playlistsLoaded = playlistSnapshot.initialLoadCompleted
    val albums = albumState.snapshot.entries
    val favoriteTracks = favoritePreviewState.snapshot.entries
    val folderArtwork = remember(albums, homePlaylists) {
        featureArtworkSlots(
            primary = albums.map { FeatureArtworkItem(it.name, it.coverId) },
            fallback = homePlaylists.map { FeatureArtworkItem(it.name, it.coverId) },
        )
    }
    val favoriteArtwork = remember(favoriteTracks) {
        featureArtworkSlots(
            primary = favoriteTracks.map { FeatureArtworkItem(it.title, it.coverId) },
        )
    }
    var focusedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    val contentFocus = remember { FocusRequester() }
    val nowPlayingFocus = remember { FocusRequester() }
    val homeTabFocus = remember { FocusRequester() }
    val myTabFocus = remember { FocusRequester() }
    val searchFocus = remember { FocusRequester() }
    val foldersFocus = remember { FocusRequester() }
    val favoritesFocus = remember { FocusRequester() }
    val playlistRowFocus = remember { FocusRequester() }
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(playlistState, container.musicRepository::playlists)
        retainedStore.loadFirstPageOnce(
            albumState,
            { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
    }
    LaunchedEffect(favoriteLibraryState.revision) {
        retainedStore.loadFirstPageForRevision(
            state = favoritePreviewState,
            revision = favoriteLibraryState.revision,
            loader = container.musicRepository::favoriteTracks,
            key = { it.guid.value },
        )
    }
    LaunchedEffect(playlistsLoaded, playback.hasMedia, focusedKey) {
        if (initialFocusRequested) return@LaunchedEffect
        val availableKeys = buildList {
            add("favorites")
            add("folders")
            if (playlistsLoaded) {
                addAll(homePlaylists.map { "playlist:${it.guid.value}" })
                add("all-playlists")
            }
            if (playback.hasMedia) add("now-playing")
        }
        focusedKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.firstOrNull()
        yield()
        if (focusedKey != null) {
            runCatching { contentFocus.requestFocus() }
            initialFocusRequested = true
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 24.dp)) {
        LibraryTopBar(
            playback = playback,
            selectedHome = true,
            onHome = {},
            onMy = onMy,
            onSearch = onSearch,
            onPlayer = {
                focusedKey = "now-playing"
                onPlayer()
            },
            modifier = Modifier
                .then(if (focusedKey == "now-playing") Modifier.focusRequester(contentFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) focusedKey = "now-playing" },
            nowPlayingFocus = nowPlayingFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            searchFocus = searchFocus,
            contentDownFocus = favoritesFocus,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Box(Modifier.width(6.dp).height(30.dp).background(FnGradients.Primary, RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(13.dp))
            Column {
                Text("飞牛音乐", fontSize = 33.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                Text("你的曲库 · 随时开播", color = FnColors.Muted, fontSize = 14.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            HomeFeatureCard(
                title = "收藏",
                kind = HomeArtworkKind.Favorites,
                artwork = favoriteArtwork,
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        up = if (playback.hasMedia) nowPlayingFocus else homeTabFocus
                        left = FocusRequester.Cancel
                        right = foldersFocus
                        down = playlistRowFocus
                    }
                    .focusRequester(favoritesFocus)
                    .then(if (focusedKey == "favorites") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "favorites" },
                onClick = {
                    focusedKey = "favorites"
                    onFavorites()
                },
            )
            HomeFeatureCard(
                title = "文件夹",
                kind = HomeArtworkKind.Folders,
                artwork = folderArtwork,
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        up = myTabFocus
                        left = favoritesFocus
                        right = FocusRequester.Cancel
                        down = playlistRowFocus
                    }
                    .focusRequester(foldersFocus)
                    .then(if (focusedKey == "folders") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "folders" },
                onClick = {
                    focusedKey = "folders"
                    onFolders()
                },
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("我的歌单", fontSize = 21.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(11.dp))
            Text("长按确定键可排序 · 前三展示在首页", color = FnColors.Muted, fontSize = 12.sp, lineHeight = 14.sp)
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            state = rowState,
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            itemsIndexed(homePlaylists.take(3), key = { _, playlist -> playlist.guid.value }) { index, playlist ->
                val key = "playlist:${playlist.guid.value}"
                HomePlaylistLockup(
                    title = playlist.name,
                    subtitle = "歌单",
                    coverId = playlist.coverId,
                    modifier = Modifier
                        .focusProperties { up = if (index == 0) favoritesFocus else foldersFocus }
                        .then(if (index == 0) Modifier.focusRequester(playlistRowFocus) else Modifier)
                        .then(if (focusedKey == key) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = key },
                    onClick = {
                        focusedKey = key
                        onPlaylist(playlist)
                    },
                )
            }
            item {
                HomePlaylistLockup(
                    title = "全部歌单",
                    subtitle = "浏览全部",
                    coverId = null,
                    fallback = HomeArtworkKind.PlaylistGrid,
                    modifier = Modifier
                        .focusProperties { up = favoritesFocus }
                        .then(if (playlists.isEmpty()) Modifier.focusRequester(playlistRowFocus) else Modifier)
                        .then(if (focusedKey == "all-playlists") Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = "all-playlists" },
                    onClick = {
                        focusedKey = "all-playlists"
                        onAll()
                    },
                )
            }
        }
        playlistSnapshot.error?.let { InlineError(it) }
    }
}

internal data class FeatureArtworkItem(
    val title: String,
    val coverId: String?,
)

internal fun featureArtworkSlots(
    primary: List<FeatureArtworkItem>,
    fallback: List<FeatureArtworkItem> = emptyList(),
    limit: Int = 3,
): List<FeatureArtworkItem> {
    if (limit <= 0) return emptyList()
    return (primary + fallback)
        .asSequence()
        .mapNotNull { item ->
            item.coverId?.trim()?.takeIf(String::isNotEmpty)?.let { item.copy(coverId = it) }
        }
        .distinctBy { it.coverId }
        .take(limit)
        .toList()
}

/** 返回父目录路径：无分隔符返回根目录（空串），已是根目录返回空串。 */
private fun parentPath(path: String): String {
    if (path.isEmpty()) return ""
    val idx = path.lastIndexOf('/')
    return if (idx < 0) "" else path.substring(0, idx)
}

/** 文件夹列表的滚动位置记忆：key 为目录路径，value 为 (首个可见项下标, 偏移像素)。 */
private class FolderScrollMemory {
    private val stored = mutableMapOf<String, Pair<Int, Int>>()

    operator fun get(path: String): Pair<Int, Int>? = stored[path]

    operator fun set(path: String, value: Pair<Int, Int>) {
        stored[path] = value
    }

    fun flatten(): List<Any> = stored.flatMap { (path, value) -> listOf(path, value.first, value.second) }

    fun restore(flat: List<Any>) {
        stored.clear()
        var i = 0
        while (i + 2 < flat.size) {
            val path = flat[i] as? String
            val index = flat[i + 1] as? Int
            val offset = flat[i + 2] as? Int
            if (path != null && index != null && offset != null) {
                stored[path] = index to offset
            }
            i += 3
        }
    }
}

private val FolderScrollMemorySaver: Saver<FolderScrollMemory, Any> = listSaver(
    save = { it.flatten() },
    restore = { FolderScrollMemory().apply { restore(it) } },
)

// 文件夹列表固定光标：焦点行始终停在可视区第几行（0 起，1 = 第 2 行）。
// 取 1 是为了让焦点行上方还能看到一行、下方留两行预览，滚动时选择框几乎不位移。
private const val FOLDER_FOCUS_ANCHOR_ROW = 1

// 歌曲列表（专辑 / 歌手 / 歌单 / 全部歌曲 / 文件夹内歌曲）的行锚定位置，
// 占可视高度的比例区间：第一次落进列表时把锚点夹在这个区间里，之后每换一行都回到锚点。
private const val TRACK_ROW_ANCHOR_MIN_FRACTION = 0.16f
private const val TRACK_ROW_ANCHOR_MAX_FRACTION = 0.72f

/**
 * 歌曲列表的"行锚定"滚动。
 *
 * 起因：这些列表原来把滚动完全交给 Compose 框架的 bring-into-view —— 按下键时高亮框先挪到
 * 下一行，框架过一两帧才把列表补滚上去，屏幕上就是"光标先动、内容后动"，也就是反馈里的"跳动"。
 *
 * 做法：焦点落到某一行的那一帧，直接用 dispatchRawDelta 把这一行拉回锚点位置，
 * 滚屏和换行在同一帧完成，框基本不动、内容整行滑过去。框架的二次补滚由
 * rememberSuppressedBringIntoViewSpec 屏蔽。
 */
private fun alignFocusedRowToAnchor(
    listState: androidx.compose.foundation.lazy.LazyListState,
    key: Any,
    anchorHolder: IntArray,
): Boolean {
    val info = listState.layoutInfo
    val viewport = info.viewportSize.height
    if (viewport <= 0) return false
    val item = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return false
    if (anchorHolder[0] < 0) {
        anchorHolder[0] = item.offset.coerceIn(
            (viewport * TRACK_ROW_ANCHOR_MIN_FRACTION).toInt(),
            (viewport * TRACK_ROW_ANCHOR_MAX_FRACTION).toInt(),
        )
        return true
    }
    val delta = item.offset - anchorHolder[0]
    if (delta != 0) listState.dispatchRawDelta(delta.toFloat())
    return true
}

/** 自己接管滚屏的那些帧里，屏蔽框架"把焦点元素挪到支点"的补滚，避免滚两遍。 */
@Composable
private fun rememberSuppressedBringIntoViewSpec(suppress: BooleanArray): BringIntoViewSpec {
    val defaultSpec = LocalBringIntoViewSpec.current
    return remember(defaultSpec, suppress) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                if (suppress[0]) 0f else defaultSpec.calculateScrollDistance(offset, size, containerSize)
        }
    }
}

@Composable
private fun FolderBrowserScreen(
    container: AuthenticatedAppDependencies,
    onPlayTrack: (Track) -> Unit,
    onBack: () -> Unit,
) {
    val repository = container.musicRepository
    val context = LocalContext.current
    var dirPath by rememberSaveable { mutableStateOf("") }
    var children by remember { mutableStateOf<FolderChildren?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<AppError?>(null) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    // 只有“从播放页返回本目录”时才把焦点落到正在播放的歌曲行；
    // 首次进入/下钻目录一律从第一条开始，避免列表停在目录中间。
    var settleNowPlaying by rememberSaveable { mutableStateOf(false) }
    // 各目录离开时的滚动位置（按目录路径记忆），返回上级时恢复
    val scrollMemory = rememberSaveable(saver = FolderScrollMemorySaver) { FolderScrollMemory() }
    // 返回上级目录后需要重新聚焦的子文件夹路径（即刚才退出的那个文件夹）
    var returnFocusPath by rememberSaveable { mutableStateOf("") }
    // 焦点所在的行（0 起）：用于“选择框不动、列表滚动”的固定光标滚动
    var focusedDirRow by remember { mutableStateOf(-1) }
    // 焦点所在的列（0 起）：上下移动时保持列不变
    var focusedDirColumn by remember { mutableStateOf(0) }
    // 正在由按键处理函数自己滚屏 + 落焦点，这期间不做锚点校正
    var keyScrollInFlight by remember { mutableStateOf(false) }
    // 由代码主动落焦点时，跳过那一次的固定光标校正（否则会把恢复的位置又顶到锚点行）
    var pendingProgrammaticRow by remember { mutableStateOf(-1) }
    // 实测的一行高度（含行间距）：上下键滚多少只按它算，
    // 不再依赖"当前行和目标行同时出现在布局快照里"（连按时快照是过期的）
    var rowPitchPx by remember { mutableStateOf(0f) }
    // 一次移动还没落实焦点（目标卡片可能还没被组合出来）时，把期间的新按键攒成一次
    var dirMoveInFlight by remember { mutableStateOf(false) }
    var pendingRowDelta by remember { mutableStateOf(0) }
    // 自己按键滚屏的那一两帧里，屏蔽 Compose 默认的"把焦点卡片挪到视觉支点"滚动
    // （Android 上默认是 PivotBringIntoViewSpec）。不屏蔽的话它会在我们滚完后再补一次滚动，
    // 屏幕上就出现"框已经跑到下面好几行、内容还没跟上"的那一帧撕裂。
    val suppressBringIntoView = remember { BooleanArray(1) }
    // 本目录歌曲行的锚点：换行时自己滚一帧，避免"框先动、屏幕后动"
    val folderTrackRowAnchor = remember { intArrayOf(-1) }
    val defaultBringIntoViewSpec = LocalBringIntoViewSpec.current
    val folderBringIntoViewSpec = remember(defaultBringIntoViewSpec) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                // 焦点在文件夹网格里时，滚动位置全部由我们自己按行号算；
                // 框架的"把焦点卡片挪到视觉支点"只会在我们滚完之后再补一次，表现为整屏上下跳。
                if (suppressBringIntoView[0] || focusedDirRow >= 0) 0f
                else defaultBringIntoViewSpec.calculateScrollDistance(offset, size, containerSize)
        }
    }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val firstDirFocus = remember { FocusRequester() }
    val backFocus = remember { FocusRequester() }
    val firstTrackFocus = remember { FocusRequester() }
    val nowPlayingTrackFocus = remember { FocusRequester() }
    val dirFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val retryFocus = remember { FocusRequester() }
    val playbackState by container.playbackController.state.collectAsStateWithLifecycle()
    val currentGuid = playbackState.queueItems.firstOrNull { it.isCurrent }?.mediaId

    fun load(path: String) {
        if (loading) return
        loading = true
        initialFocusRequested = false
        scope.launch(Dispatchers.IO) {
            runCatching { repository.folderChildren(path) }
                .onSuccess {
                    children = it
                    error = null
                    // 换了目录就清掉上一份列表的焦点行，避免固定光标逻辑拿旧行号去摆新列表
                    focusedDirRow = -1
                    // 每次文件夹加载后把诊断写入日志，可在 设置→崩溃日志 中查看“为什么卡加载”
                    CrashLogStore.appendEntry(
                        context.applicationContext,
                        "文件夹加载诊断\n" + repository.folderDiagnostics().orEmpty(),
                    )
                }
                .onFailure {
                    error = (it as? AppException)?.error ?: AppError.Unknown()
                }
            loading = false
        }
    }

    // 记住当前目录的滚动位置，供返回上级时恢复
    fun rememberScroll() {
        scrollMemory[dirPath] = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
    }

    // 切换目录：下钻时清空记忆里的返回焦点，退回上级时记住刚才所在的子文件夹
    fun openDir(path: String, focusOnReturn: String) {
        rememberScroll()
        returnFocusPath = focusOnReturn
        initialFocusRequested = false
        focusedDirRow = -1
        if (path != dirPath) {
            scope.launch { runCatching { listState.scrollToItem(0) } }
        }
        dirPath = path
    }

    fun goUp() {
        if (dirPath.isEmpty()) {
            onBack()
        } else {
            openDir(parentPath(dirPath), dirPath)
        }
    }

    LaunchedEffect(dirPath) { load(dirPath) }

    // 量一下"一行文件夹卡片"的实际高度（含 12dp 行间距）。上下键滚多少只按它算：
    // 连按时布局快照是过期的，"当前行/目标行差值"可能取不到或取到半个行，
    // 那就会滚错量 → 框乱蹦、甚至被滚出屏幕。行高是常量，量到一次就一直能用。
    val dirHeaderItems = if ((children?.dirs?.size ?: 0) > 0) 1 else 0
    LaunchedEffect(dirHeaderItems, children?.dirs?.size) {
        snapshotFlow {
            val items = listState.layoutInfo.visibleItemsInfo
            val first = items.firstOrNull { it.index == dirHeaderItems }?.offset
            val second = items.firstOrNull { it.index == dirHeaderItems + 1 }?.offset
            if (first != null && second != null) second - first else 0
        }.collect { pitch -> if (pitch > 0) rowPitchPx = pitch.toFloat() }
    }

    BackHandler { goUp() }

    val breadcrumb = remember(dirPath) {
        if (dirPath.isEmpty()) {
            "根目录"
        } else {
            "根目录 / " + dirPath.split('/').joinToString(" / ")
        }
    }

    // 点歌：以当前目录全部歌曲构建完整播放队列（从点击曲目开始），保证播放页“下一首/上一首”有后续歌曲。
    fun playFolderTracks(tracks: List<Track>, clickedIndex: Int, target: Track) {
        val playable = tracks.filter(::isTrackPlayable)
        if (playable.isEmpty()) return
        val window = boundedQueueWindow(playable, clickedIndex.coerceIn(playable.indices))
        val queue = repository.prepareQueue(window.items)
        val queueIndex = queue.indexOfFirst { it.track.guid.value == target.guid.value }
        if (queue.isEmpty() || queueIndex < 0) return
        // 记住离开时的位置：回本目录时按“正在播放”定位，回上级时按此位置恢复
        rememberScroll()
        settleNowPlaying = true
        scope.launch {
            runCatching {
                container.playbackController.playQueue(tracks = queue, startIndex = queueIndex, autoPlay = true)
            }.onSuccess { onPlayTrack(target) }
        }
    }

    // 列表项是懒加载的：首屏项还没布局完就 requestFocus 会静默失败（焦点掉到返回按钮上）。
    // 这里等到列表至少有一个可见项，再连续几帧请求焦点。
    suspend fun awaitListReady(attempts: Int = 24) {
        var attempt = 0
        while (attempt < attempts && listState.layoutInfo.visibleItemsInfo.isEmpty()) {
            withFrameNanos { }
            attempt++
        }
    }

    suspend fun focusNow(resolve: () -> FocusRequester?) {
        awaitListReady()
        repeat(3) {
            val requester = resolve()
            if (requester != null) runCatching { requester.requestFocus() }
            withFrameNanos { }
        }
    }

    LaunchedEffect(dirPath, children, loading, error) {
        if (initialFocusRequested || loading || error != null) return@LaunchedEffect
        val content = children ?: return@LaunchedEffect
        // 从播放页返回本目录：若当前正在播放的歌曲在本目录，把焦点落到它那一行。
        if (settleNowPlaying && currentGuid != null) {
            val nowPlayingIndex = content.tracks.indexOfFirst { it.guid.value == currentGuid }
            if (nowPlayingIndex >= 0) {
                // 歌曲行在 LazyColumn 中的全局索引：子文件夹标题 + 目录行 + 间隔 + “本目录歌曲”标题 + 列头 + 歌曲序号
                val trackListStart = if (content.dirs.isNotEmpty()) {
                    1 + content.dirs.chunked(4).size + 1 + 2
                } else {
                    2
                }
                yield()
                runCatching { listState.scrollToItem((trackListStart + nowPlayingIndex).coerceAtLeast(0)) }
                focusNow { nowPlayingTrackFocus }
                initialFocusRequested = true
                settleNowPlaying = false
                return@LaunchedEffect
            }
        }
        settleNowPlaying = false

        // 返回到上级目录：恢复离开时的滚动位置，并把焦点落回刚才退出的那个文件夹。
        val restoring = returnFocusPath.isNotEmpty() && parentPath(returnFocusPath) == dirPath
        val saved = if (restoring) scrollMemory[dirPath] else null
        val focusPath = returnFocusPath
        if (saved != null) {
            yield()
            runCatching { listState.scrollToItem(saved.first, saved.second) }
            // 这次是代码主动落焦点，不要让固定光标逻辑把刚恢复的位置又顶回锚点行
            val restoredRow = content.dirs.indexOfFirst { it.path == focusPath }
            pendingProgrammaticRow = if (restoredRow >= 0) restoredRow / 4 else -1
            focusNow { dirFocusRequesters[focusPath] ?: firstDirFocus }
            initialFocusRequested = true
            returnFocusPath = ""
            return@LaunchedEffect
        }
        returnFocusPath = ""

        // 其余情况（首次进入 / 下钻子目录）：列表从第一条开始，焦点落在第一项。
        yield()
        runCatching { listState.scrollToItem(0) }
        when {
            content.dirs.isNotEmpty() -> {
                pendingProgrammaticRow = 0
                focusNow { firstDirFocus }
            }
            content.tracks.isNotEmpty() -> focusNow { firstTrackFocus }
        }
        initialFocusRequested = true
    }

    // 固定光标滚动：电视端的习惯是"选择框不动、内容跟着滚"。
    // 校正只按"焦点行当前落在第几个可见槽位"来算：槽位差 × 行高 = 要补的滚动量。
    // 只用于焦点从网格外（返回按钮 / 歌曲列表）进来的那次，键盘自己移动时不做校正。
    fun alignDirRowToAnchor(rowIndex: Int, headerItems: Int) {
        if (rowPitchPx <= 0f) return
        val slot = listState.layoutInfo.visibleItemsInfo.indexOfFirst { it.index == headerItems + rowIndex }
        if (slot < 0) return
        val shift = (slot - FOLDER_FOCUS_ANCHOR_ROW) * rowPitchPx
        if (shift != 0f) listState.dispatchRawDelta(shift)
    }

    // 每帧只放行一行：等上一行画出来，再把攒下来的方向接着走一步（真正的实现在 moveDirFocusRow 之后赋值）
    var pumpPendingDirSteps: () -> Unit = {}

    // 上下键自己接管：先按行高精确滚一行，再把焦点落到目标卡片。
    // 关键：焦点必须真的落上去了才算移动成功；落不上（目标卡片还没被组合出来）就隔帧重试，
    // 三次都落不上就把这次滚动退回去。绝不先改行号——行号跑在焦点前面就是"按住方向键乱蹦、
    // 框跑出屏幕、再按也不知道自己在哪"的根因。
    fun moveDirFocusRow(delta: Int): Boolean {
        val content = children ?: return false
        val rows = content.dirs.chunked(4)
        if (rows.isEmpty()) return false
        if (dirMoveInFlight) {
            // 上一次移动还没落实（或者这一帧已经挪过一行），把方向攒起来，每帧只走一行。
            // 连按方向键时宁可每帧慢一行，也不能让焦点跑到内容前面去。
            // 但方向一旦反过来，旧方向的积压必须立刻作废：松手后按反方向，却被攒下的旧方向
            // 在第一帧又拽回去，就是"到底后按上，框弹回最后一行、要按好几次才上得去"的根因。
            if (pendingRowDelta != 0 && (pendingRowDelta > 0) != (delta > 0)) pendingRowDelta = 0
            pendingRowDelta = (pendingRowDelta + delta).coerceIn(-4, 4)
            return true
        }
        // 焦点不在文件夹卡片上（在歌曲列表里 / 刚从别处进来）时不接管按键，交回系统
        val row = focusedDirRow
        if (row !in rows.indices) {
            return false
        }
        // 非在途路径同样先清掉反向积压，避免这次已经走上去、下一帧又被旧方向拽回来
        if (pendingRowDelta != 0 && (pendingRowDelta > 0) != (delta > 0)) pendingRowDelta = 0
        val targetRow = row + delta
        if (targetRow !in rows.indices) {
            // 到边界了：按键自己消化掉，不能还给系统默认焦点搜索，
            // 否则焦点会跑到返回按钮上、甚至跑出可视区（这正是用户看到的"框飞了"）。
            // 边界处攒下的积压一律作废——它不会再有下一步去消费，留着只会在下一次
            // 反向按键成功后把我方刚走的那一行又拽回去。
            pendingRowDelta = 0
            if (delta > 0 && content.tracks.isNotEmpty()) {
                val entered = runCatching { firstTrackFocus.requestFocus() }.getOrDefault(false)
                // 歌曲行没接住（正在播放那首没挂 firstTrackFocus）就交回系统默认，别把键吞掉
                if (!entered) return false
            } else if (delta < 0) {
                runCatching { backFocus.requestFocus() }
            }
            return true
        }
        val targetDirs = rows[targetRow]
        val col = focusedDirColumn.coerceIn(0, targetDirs.lastIndex)
        val target = targetDirs[col]
        // 目标行要落在锚点槽位：直接按"第几行"算绝对下标，滚动位置不再靠累加/差值推算，
        // 这样连发时每一步都是同一个绝对坐标，不会一步步漂。
        val headerItems = if (content.dirs.isNotEmpty()) 1 else 0
        val anchorIndex = (headerItems + targetRow - FOLDER_FOCUS_ANCHOR_ROW).coerceAtLeast(0)
        val previousIndex = (headerItems + row - FOLDER_FOCUS_ANCHOR_ROW).coerceAtLeast(0)
        suppressBringIntoView[0] = true
        listState.requestScrollToItem(anchorIndex)
        keyScrollInFlight = true
        val requester = dirFocusRequesters[target.path]
        val landed = requester != null && runCatching { requester.requestFocus() }.getOrDefault(false)
        if (landed) {
            focusedDirRow = targetRow
            focusedDirColumn = col
            keyScrollInFlight = false
            // 这一行已经走完，但同一帧里不再接受下一次移动：等这一帧真正画出来、布局跟上再走下一行。
            // 否则一帧内连走多行，屏幕上就会出现"框已经下去好几行、内容还没滚"的撕裂跳。
            dirMoveInFlight = true
            scope.launch { withFrameNanos { }; pumpPendingDirSteps() }
        } else {
            dirMoveInFlight = true
            scope.launch {
                var ok = false
                for (attempt in 0 until 3) {
                    withFrameNanos { }
                    val retry = dirFocusRequesters[target.path]
                    if (retry != null && runCatching { retry.requestFocus() }.getOrDefault(false)) {
                        ok = true
                        break
                    }
                }
                if (ok) {
                    focusedDirRow = targetRow
                    focusedDirColumn = col
                } else {
                    // 焦点没落上去：把滚动退回原处，行号也没提交，下次按键还按原来的位置算
                    listState.requestScrollToItem(previousIndex)
                }
                keyScrollInFlight = false
                pumpPendingDirSteps()
            }
        }
        return true
    }

    // 每帧只放行一行：等上一行画出来，再把攒下来的方向接着走一步
    pumpPendingDirSteps = {
        dirMoveInFlight = false
        val queued = pendingRowDelta
        if (queued != 0) {
            val step = if (queued > 0) 1 else -1
            pendingRowDelta = queued - step
            moveDirFocusRow(step)
        } else {
        }
        // 移动结束后不解除屏蔽：只要焦点还在文件夹网格里，滚动就由我们自己算，
        // 交回框架会让它在左右换列 / 焦点重新进网格时补一次滚动，画面就会上下跳一下。
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DetailBackButton(
                modifier = Modifier
                    .focusRequester(backFocus)
                    .onFocusChanged {
                        // 焦点离开列表（回到返回键）：滚动决定权交回框架，下次进列表重新取锚点
                        if (it.isFocused) {
                            suppressBringIntoView[0] = false
                            folderTrackRowAnchor[0] = -1
                            focusedDirRow = -1
                        }
                    },
                onClick = { goUp() },
            )
            Spacer(Modifier.width(18.dp))
            Text("文件夹", fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(22.dp))
            Text(breadcrumb, color = FnColors.Muted, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(16.dp))
        when {
            loading && children == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("正在加载文件夹…", color = FnColors.Muted, fontSize = 17.sp)
                }
            }
            error != null && children == null -> {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    InlineError(error!!)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { load(dirPath) },
                        modifier = Modifier.focusRequester(retryFocus),
                        shape = ButtonDefaults.shape(RoundedCornerShape(12.dp), RoundedCornerShape(12.dp), RoundedCornerShape(12.dp), RoundedCornerShape(12.dp), RoundedCornerShape(12.dp)),
                        colors = ButtonDefaults.colors(
                            containerColor = FnColors.FocusFill,
                            contentColor = FnColors.Text,
                            focusedContainerColor = FnColors.Coral,
                            focusedContentColor = FnColors.Text,
                            pressedContainerColor = FnColors.Coral,
                            pressedContentColor = FnColors.Text,
                        ),
                    ) {
                        Text("重试", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            else -> {
                val content = children
                if (content == null || loading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("正在加载文件夹…", color = FnColors.Muted, fontSize = 17.sp)
                    }
                } else {
                    val dirRows = content.dirs.chunked(4)
                    CompositionLocalProvider(LocalBringIntoViewSpec provides folderBringIntoViewSpec) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.DirectionDown -> moveDirFocusRow(1)
                                Key.DirectionUp -> moveDirFocusRow(-1)
                                else -> false
                            }
                        },
                    ) {
                        if (content.dirs.isNotEmpty()) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("子文件夹", fontSize = 20.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(10.dp))
                                    Text("${content.dirs.size} 个", color = FnColors.Muted, fontSize = 13.sp)
                                }
                            }
                            dirRows.forEachIndexed { rowIndex, rowDirs ->
                                item {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    ) {
                                        rowDirs.forEachIndexed { columnIndex, dir ->
                                            // 每个文件夹卡片一个 FocusRequester：返回上级时按键路径找回并聚焦它
                                            val dirFocus = remember(dir.path) {
                                                dirFocusRequesters.getOrPut(dir.path) {
                                                    if (rowIndex == 0 && columnIndex == 0) firstDirFocus else FocusRequester()
                                                }
                                            }
                                            FolderDirCard(
                                                name = dir.name,
                                                trackCount = dir.trackCount,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .focusRequester(dirFocus)
                                                    .onFocusChanged { focusState ->
                                                        if (!focusState.isFocused) return@onFocusChanged
                                                        // 只有"换了行"才需要做锚点校正；左右移动是同一行内换列，
                                                        // 这时再校正一次会把整屏内容推上去一行（表现为框往上跳一下又落回来）
                                                        val rowChanged = rowIndex != focusedDirRow
                                                        focusedDirRow = rowIndex
                                                        focusedDirColumn = columnIndex
                                                        // 只要焦点在文件夹网格里，就由我们自己控制滚动位置；
                                                        // 否则框架的"把焦点卡片挪到支点"会额外补一次滚动，
                                                        // 表现为左右换列时整屏上下跳几十像素。
                                                        suppressBringIntoView[0] = true
                                                        if (rowIndex == pendingProgrammaticRow) {
                                                            // 代码主动落的焦点（进入目录第一项 / 返回上级原文件夹）：保持原有位置
                                                            pendingProgrammaticRow = -1
                                                        } else if (!keyScrollInFlight && rowChanged) {
                                                            // 兜底：从别处（歌曲列表 / 返回按钮）进来时也对齐到锚点行
                                                            alignDirRowToAnchor(rowIndex, if (content.dirs.isNotEmpty()) 1 else 0)
                                                        }
                                                    },
                                                onClick = { openDir(dir.path, "") },
                                            )
                                        }
                                        repeat(4 - rowDirs.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(6.dp)) }
                        }
                        if (content.tracks.isNotEmpty()) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("本目录歌曲", fontSize = 20.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(10.dp))
                                    Text("${content.tracks.size} 首", color = FnColors.Muted, fontSize = 13.sp)
                                }
                            }
                            item { DetailTrackColumnHeader() }
                            itemsIndexed(content.tracks, key = { _, track -> track.guid.value }) { index, track ->
                                DetailTrackRow(
                                    index = index,
                                    track = track,
                                    enabled = true,
                                    nowPlaying = track.guid.value == currentGuid,
                                    modifier = when {
                                        track.guid.value == currentGuid -> Modifier.focusRequester(nowPlayingTrackFocus)
                                        index == 0 -> Modifier.focusRequester(firstTrackFocus)
                                        else -> Modifier
                                    }.onFocusChanged { focusState ->
                                        // 焦点落到歌曲行上：清掉文件夹行号，
                                        // 上下换行仍由我们自己锚定滚动，不让框架"先挪框、后补滚"
                                        if (focusState.isFocused) {
                                            focusedDirRow = -1
                                            // 能自己对齐就自己滚（同一帧完成），否则交回框架
                                            suppressBringIntoView[0] =
                                                alignFocusedRowToAnchor(listState, track.guid.value, folderTrackRowAnchor)
                                        }
                                    },
                                    onClick = { playFolderTracks(content.tracks, index, track) },
                                )
                            }
                        }
                        if (content.dirs.isEmpty() && content.tracks.isEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(vertical = 64.dp), contentAlignment = Alignment.Center) {
                                    Text("此目录为空", color = FnColors.Muted, fontSize = 17.sp)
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

@Composable
private fun FolderDirCard(
    name: String,
    trackCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Button(
        onClick = onClick,
        modifier = modifier.height(92.dp).semantics { contentDescription = "文件夹 $name $trackCount 首歌曲" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.02f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.08f)), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).background(FnColors.Teal.copy(alpha = 0.16f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(26.dp)) {
                    val w = size.width
                    val h = size.height
                    val corner = CornerRadius(w * 0.09f, h * 0.09f)
                    drawRoundRect(
                        color = Color(0xFF1D4A6E),
                        topLeft = Offset(0f, 0f),
                        size = Size(w * 0.40f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.04f, h * 0.04f),
                    )
                    drawRoundRect(
                        color = Color(0xFF2A5C82),
                        topLeft = Offset(0f, h * 0.18f),
                        size = Size(w, h * 0.82f),
                        cornerRadius = corner,
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        topLeft = Offset(0f, h * 0.18f),
                        size = Size(w, h * 0.26f),
                        cornerRadius = corner,
                    )
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text("$trackCount 首歌曲", color = FnColors.Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * 把用户自定义歌单顺序（guid 列表）应用到歌单列表：
 * 已知 guid 先按用户顺序排列，其余歌单保持服务器原有顺序追加在末尾。
 * order 为空时直接返回服务器顺序。
 */
internal fun applyPlaylistOrder(
    playlists: List<Playlist>,
    order: List<String>,
): List<Playlist> {
    if (order.isEmpty()) return playlists
    val byGuid = playlists.associateBy { it.guid.value }
    val ordered = order.mapNotNull(byGuid::get)
    val known = order.toSet()
    val remaining = playlists.filter { it.guid.value !in known }
    return ordered + remaining
}

@Composable
private fun HomeFeatureCard(
    title: String,
    kind: HomeArtworkKind,
    artwork: List<FeatureArtworkItem>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val background = when (kind) {
        HomeArtworkKind.Roam -> Brush.linearGradient(
            listOf(Color(0xFF07201C), Color(0xFF0E3A31), Color(0xFF12312C)),
        )
        HomeArtworkKind.Favorites -> Brush.linearGradient(
            listOf(Color(0xFF1C1114), Color(0xFF331A1B), Color(0xFF271319)),
        )
        HomeArtworkKind.Folders -> Brush.linearGradient(
            listOf(Color(0xFF0C1B2A), Color(0xFF16354E), Color(0xFF112A40)),
        )
        HomeArtworkKind.Collection,
        HomeArtworkKind.PlaylistGrid,
        -> Brush.linearGradient(listOf(Color(0xFF141C2A), Color(0xFF1E2A3A)))
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(158.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.018f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = Color.Transparent,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.06f)), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Amber), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize().background(background).clip(shape)) {
            FeatureCoverDeck(kind, artwork, Modifier.fillMaxSize())
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.27f),
                            0.38f to Color.Black.copy(alpha = 0.06f),
                            1f to Color.Black.copy(alpha = 0.13f),
                        ),
                    ),
            )
            FeatureGlyph(
                kind = kind,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 20.dp, top = 18.dp).size(48.dp),
            )
            Text(
                title,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 18.dp),
                fontSize = 20.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FeatureCoverDeck(
    kind: HomeArtworkKind,
    artwork: List<FeatureArtworkItem>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val placements = deckPlacements(kind, artwork.size)
    Box(modifier.clipToBounds()) {
        placements.forEach { placement ->
            val item = artwork.getOrNull(placement.itemIndex) ?: return@forEach
            val artworkShape = RoundedCornerShape(7.dp)
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .size(112.dp)
                    .graphicsLayer {
                        translationX = with(density) { placement.translationXDp.dp.toPx() }
                        translationY = with(density) { placement.translationYDp.dp.toPx() }
                        rotationZ = placement.rotation
                        shadowElevation = with(density) { 7.dp.toPx() }
                        shape = artworkShape
                        clip = true
                    }
                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), artworkShape),
            ) {
                val coverId = item.coverId
                if (coverId != null) {
                    RemoteArtwork(
                        container = LocalAuthenticatedDependencies.current,
                        coverId = coverId,
                        variant = CoverVariant.Grid,
                        fallbackVariant = CoverVariant.Compact,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                        contentScale = ContentScale.Crop,
                        placeholderContent = {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF242927), artworkShape),
                            )
                        },
                    )
                } else {
                    InitialArtworkPlaceholder(
                        text = item.title,
                        accent = if (kind == HomeArtworkKind.Roam || kind == HomeArtworkKind.Folders) FnColors.Teal else FnColors.Coral,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                    )
                }
            }
        }
    }
}

private fun deckPlacements(kind: HomeArtworkKind, artworkCount: Int): List<DeckPlacement> =
    when (kind) {
        HomeArtworkKind.Roam -> when (artworkCount.coerceAtMost(3)) {
            1 -> listOf(DeckPlacement(0, -72f, 3f, 0f))
            2 -> listOf(
                DeckPlacement(0, -118f, 7f, -8f),
                DeckPlacement(1, -24f, 5f, 8f),
            )
            3 -> listOf(
                DeckPlacement(0, -146f, 6f, -11f),
                DeckPlacement(1, -76f, 8f, 0f),
                DeckPlacement(2, -8f, 3f, 10f),
            )
            else -> emptyList()
        }
        HomeArtworkKind.Favorites -> when (artworkCount.coerceAtMost(3)) {
            1 -> listOf(DeckPlacement(0, -72f, 0f, 0f))
            2 -> listOf(
                DeckPlacement(0, -118f, 7f, -6f),
                DeckPlacement(1, -24f, 7f, 6f),
            )
            3 -> listOf(
                DeckPlacement(0, -140f, 8f, -7f),
                DeckPlacement(2, -8f, 8f, 7f),
                DeckPlacement(1, -72f, 0f, 0f),
            )
            else -> emptyList()
        }
        HomeArtworkKind.Collection,
        HomeArtworkKind.PlaylistGrid,
        HomeArtworkKind.Folders,
        -> emptyList()
    }

private data class DeckPlacement(
    val itemIndex: Int,
    val translationXDp: Float,
    val translationYDp: Float,
    val rotation: Float,
)

@Composable
private fun FeatureGlyph(kind: HomeArtworkKind, modifier: Modifier = Modifier) {
    val accent = if (kind == HomeArtworkKind.Roam || kind == HomeArtworkKind.Folders) FnColors.Teal else FnColors.Coral
    Box(
        modifier
            .background(Color(0xFF0E1314).copy(alpha = 0.92f), CircleShape)
            .border(0.5.dp, Color.White.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(25.dp)) {
            if (kind == HomeArtworkKind.Favorites) {
                drawPath(heartPath(size), color = accent, style = Stroke(width = 2.2.dp.toPx()))
            } else {
                val stroke = 2.1.dp.toPx()
                val startX = size.width * 0.08f
                val endX = size.width * 0.88f
                fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x, y)
                drawLine(accent, point(startX, size.height * 0.24f), point(size.width * 0.34f, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.34f, size.height * 0.24f), point(size.width * 0.67f, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.67f, size.height * 0.76f), point(endX, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(startX, size.height * 0.76f), point(size.width * 0.34f, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.34f, size.height * 0.76f), point(size.width * 0.67f, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.67f, size.height * 0.24f), point(endX, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.24f), point(size.width * 0.75f, size.height * 0.12f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.24f), point(size.width * 0.75f, size.height * 0.36f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.76f), point(size.width * 0.75f, size.height * 0.64f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.76f), point(size.width * 0.75f, size.height * 0.88f), stroke, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun HomePlaylistLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    fallback: HomeArtworkKind? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Button(
        onClick = onClick,
        modifier = modifier
            .size(width = 192.dp, height = 176.dp)
            .onFocusChanged { focused = it.isFocused },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.02f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = Color.Transparent,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(122.dp)
                    .then(
                        if (focused) {
                            Modifier.border(1.5.dp, FnColors.Amber, shape).clip(shape)
                        } else {
                            Modifier.border(0.5.dp, Color.White.copy(alpha = 0.08f), shape).clip(shape)
                        },
                    ),
            ) {
                PlaylistTileArtwork(
                    title = title,
                    coverId = coverId,
                    accent = FnColors.Coral,
                    modifier = Modifier.fillMaxSize(),
                    featureArtwork = fallback,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(title, fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = FnColors.Muted, fontSize = 12.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

internal fun isHomeBackConfirmed(
    previousBackAt: Long,
    currentBackAt: Long,
    windowMs: Long = 2_000L,
): Boolean = previousBackAt > 0L && currentBackAt >= previousBackAt &&
    currentBackAt - previousBackAt <= windowMs

@Composable
private fun BrowseMy(
    container: AuthenticatedAppDependencies,
    session: SessionState.SignedIn,
    playback: PlaybackUiState,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onArtists: () -> Unit,
    onAlbums: () -> Unit,
    onAllTracks: () -> Unit,
    onPlaylists: () -> Unit,
    onPlaylist: (Playlist) -> Unit,
    onArtist: (Artist) -> Unit,
    onAlbum: (Album) -> Unit,
    onSettings: () -> Unit,
    onPlayer: () -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val preferences by container.appPreferences.state.collectAsStateWithLifecycle()
    val artistState = retainedStore.paged<Artist>("grid:artists")
    val albumState = retainedStore.paged<Album>("grid:albums")
    val playlistState = retainedStore.list<Playlist>("playlists")
    val artists = artistState.snapshot.entries
    val albums = albumState.snapshot.entries
    val playlists = playlistState.snapshot.entries
    val myPlaylists = applyPlaylistOrder(playlists, preferences.playlistOrder).take(8)
    val playlistsLoaded = playlistState.snapshot.initialLoadCompleted
    val artistsLoaded = artistState.snapshot.initialLoadCompleted
    val albumsLoaded = albumState.snapshot.initialLoadCompleted
    var focusedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    val contentFocus = remember { FocusRequester() }
    val nowPlayingFocus = remember { FocusRequester() }
    val homeTabFocus = remember { FocusRequester() }
    val myTabFocus = remember { FocusRequester() }
    val searchFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val switchAccountFocus = remember { FocusRequester() }
    val artistRowFocus = remember { FocusRequester() }
    val albumRowFocus = remember { FocusRequester() }
    val playlistRowFocus = remember { FocusRequester() }
    val libraryRowFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val scope = retainedStore.scope
    LaunchedEffect(Unit) {
        retainedStore.loadFirstPageOnce(
            artistState,
            { page -> container.musicRepository.artists(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
        retainedStore.loadFirstPageOnce(
            albumState,
            { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
        retainedStore.loadListOnce(playlistState, container.musicRepository::playlists)
    }
    LaunchedEffect(artistsLoaded, albumsLoaded, playback.hasMedia, focusedKey) {
        if (initialFocusRequested) return@LaunchedEffect
        val allContentLoaded = artistsLoaded && albumsLoaded
        val restoringChrome = focusedKey == "settings" || focusedKey == "switch-account" ||
            playback.hasMedia && focusedKey == "now-playing"
        if (!allContentLoaded && !restoringChrome) return@LaunchedEffect
        val availableKeys = buildList {
            if (allContentLoaded) {
                addAll(artists.take(8).map { "artist:${it.guid.value}" })
                add("all-artists")
                addAll(albums.take(8).map { "album:${it.guid.value}" })
                add("all-albums")
                addAll(myPlaylists.map { "playlist:${it.guid.value}" })
                add("all-playlists")
                add("sync-playlists")
                add("all-tracks")
            }
            if (playback.hasMedia) add("now-playing")
            add("settings")
            add("switch-account")
        }
        focusedKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.firstOrNull()
        yield()
        if (focusedKey != null) {
            runCatching { contentFocus.requestFocus() }
            initialFocusRequested = true
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp)
            .padding(top = 24.dp),
    ) {
        LibraryTopBar(
            playback = playback,
            selectedHome = false,
            onHome = onHome,
            onMy = {},
            onSearch = onSearch,
            onPlayer = {
                focusedKey = "now-playing"
                onPlayer()
            },
            modifier = Modifier
                .then(if (focusedKey == "now-playing") Modifier.focusRequester(contentFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) focusedKey = "now-playing" },
            nowPlayingFocus = nowPlayingFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            searchFocus = searchFocus,
            contentDownFocus = settingsFocus,
        )
        Spacer(Modifier.height(12.dp))
        ProfileStrip(
            username = session.user.username,
            serverName = session.server.name,
            focusedKey = focusedKey,
            restoredFocus = contentFocus,
            settingsFocus = settingsFocus,
            switchAccountFocus = switchAccountFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            artistRowFocus = artistRowFocus,
            onFocused = { focusedKey = it },
            onSettings = {
                focusedKey = "settings"
                onSettings()
            },
            onSwitchAccount = {
                focusedKey = "switch-account"
                scope.launch { container.authenticatedActions.switchAccount() }
            },
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(state = listState) {
            item {
                MediaBand(
                    "歌手",
                    artists.take(8).map {
                        val key = "artist:${it.guid.value}"
                        BandEntry(it.name, "${it.trackCount ?: 0} 首歌曲", it.coverId, BandKind.Artist, key) {
                            focusedKey = key
                            onArtist(it)
                        }
                    },
                    BandEntry("全部歌手", "浏览完整列表", null, BandKind.Artist, "all-artists") {
                        focusedKey = "all-artists"
                        onArtists()
                    },
                    focusedKey,
                    contentFocus,
                    rowFocusRequester = artistRowFocus,
                    upFocusRequester = settingsFocus,
                    downFocusRequester = albumRowFocus,
                    onFocused = { focusedKey = it },
                )
            }
            item {
                MediaBand(
                    "专辑",
                    albums.take(8).map {
                        val key = "album:${it.guid.value}"
                        BandEntry(it.name, it.artistName.orEmpty(), it.coverId, BandKind.Album, key) {
                            focusedKey = key
                            onAlbum(it)
                        }
                    },
                    BandEntry("全部专辑", "浏览完整列表", null, BandKind.Album, "all-albums") {
                        focusedKey = "all-albums"
                        onAlbums()
                    },
                    focusedKey,
                    contentFocus,
                    rowFocusRequester = albumRowFocus,
                    upFocusRequester = artistRowFocus,
                    downFocusRequester = playlistRowFocus,
                    onFocused = { focusedKey = it },
                )
            }
            item {
                MediaBand(
                    "歌单",
                    myPlaylists.map { playlist ->
                        val key = "playlist:${playlist.guid.value}"
                        BandEntry(playlist.name, "${playlist.trackCount ?: 0} 首歌曲", playlist.coverId, BandKind.Playlist, key) {
                            focusedKey = key
                            onPlaylist(playlist)
                        }
                    },
                    BandEntry("全部歌单", "浏览完整列表", null, BandKind.Playlist, "all-playlists", glyph = PlaylistGlyph.All) {
                        focusedKey = "all-playlists"
                        onPlaylists()
                    },
                    focusedKey,
                    contentFocus,
                    rowFocusRequester = playlistRowFocus,
                    upFocusRequester = albumRowFocus,
                    downFocusRequester = libraryRowFocus,
                    onFocused = { focusedKey = it },
                    extraTerminalEntry = BandEntry("同步歌单", "刷新最新自建歌单", null, BandKind.Playlist, "sync-playlists", glyph = PlaylistGlyph.Sync) {
                        focusedKey = "sync-playlists"
                        scope.launch {
                            retainedStore.syncList(playlistState) {
                                container.musicRepository.playlists(forceRefresh = true)
                            }
                        }
                    },
                )
            }
            item {
                MediaBand(
                    "音乐库",
                    emptyList(),
                    BandEntry("全部歌曲", "完整曲库", null, BandKind.Library, "all-tracks") {
                        focusedKey = "all-tracks"
                        onAllTracks()
                    },
                    focusedKey,
                    contentFocus,
                    rowFocusRequester = libraryRowFocus,
                    upFocusRequester = playlistRowFocus,
                    downFocusRequester = FocusRequester.Cancel,
                    onFocused = { focusedKey = it },
                )
            }
        }
    }
}

@Composable
private fun ProfileStrip(
    username: String,
    serverName: String,
    focusedKey: String?,
    restoredFocus: FocusRequester,
    settingsFocus: FocusRequester,
    switchAccountFocus: FocusRequester,
    homeTabFocus: FocusRequester,
    myTabFocus: FocusRequester,
    artistRowFocus: FocusRequester,
    onFocused: (String) -> Unit,
    onSettings: () -> Unit,
    onSwitchAccount: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatar(username, Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                username.ifBlank { "音乐用户" },
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            ServerChip(serverName)
        }
        Spacer(Modifier.width(12.dp))
        ProfileActionButton(
            label = "设置",
            glyph = ProfileGlyph.Settings,
            modifier = Modifier
                .width(72.dp)
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = switchAccountFocus
                    up = homeTabFocus
                    down = artistRowFocus
                }
                .focusRequester(settingsFocus)
                .then(if (focusedKey == "settings") Modifier.focusRequester(restoredFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) onFocused("settings") },
            onClick = onSettings,
        )
        Spacer(Modifier.width(8.dp))
        ProfileActionButton(
            label = "切换账号",
            glyph = ProfileGlyph.SwitchAccount,
            modifier = Modifier
                .width(102.dp)
                .focusProperties {
                    left = settingsFocus
                    right = FocusRequester.Cancel
                    up = myTabFocus
                    down = artistRowFocus
                }
                .focusRequester(switchAccountFocus)
                .then(if (focusedKey == "switch-account") Modifier.focusRequester(restoredFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) onFocused("switch-account") },
            onClick = onSwitchAccount,
        )
    }
}

@Composable
private fun ProfileAvatar(username: String, modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFF8A70), Color(0xFFD6A35E), Color(0xFF70C8AF)),
            ),
            shape = CircleShape,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            username.trim().take(1).ifBlank { "音" }.uppercase(),
            color = FnColors.Background,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ServerChip(serverName: String) {
    val shape = CircleShape
    Row(
        modifier = Modifier
            .width(132.dp)
            .height(18.dp)
            .border(0.5.dp, Color.White.copy(alpha = 0.17f), shape)
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileGlyphCanvas(ProfileGlyph.Server, Modifier.size(11.dp), Color(0xFF9FA5A8))
        Spacer(Modifier.width(5.dp))
        Text(
            serverName.ifBlank { "NAS" },
            color = Color(0xFFB7BBBE),
            fontSize = 10.sp,
            lineHeight = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private enum class ProfileGlyph { Settings, SwitchAccount, Server }

@Composable
private fun ProfileActionButton(
    label: String,
    glyph: ProfileGlyph,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.035f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = Color(0xFFC7CACC),
            focusedContainerColor = FnColors.Coral.copy(alpha = 0.08f),
            focusedContentColor = FnColors.Coral,
            pressedContainerColor = FnColors.Coral.copy(alpha = 0.13f),
            pressedContentColor = FnColors.Coral,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)), shape = shape),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
    ) {
        ProfileGlyphCanvas(glyph, Modifier.size(15.dp), LocalContentColor.current)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, lineHeight = 15.sp, maxLines = 1)
    }
}

@Composable
private fun ProfileGlyphCanvas(
    glyph: ProfileGlyph,
    modifier: Modifier = Modifier,
    color: Color,
) {
    Canvas(modifier) {
        val stroke = 1.45.dp.toPx()
        when (glyph) {
            ProfileGlyph.Settings -> {
                drawCircle(color, size.minDimension * 0.24f, center, style = Stroke(stroke))
                drawCircle(color, size.minDimension * 0.06f, center)
                repeat(8) { index ->
                    val angle = index * Math.PI.toFloat() / 4f
                    val inner = size.minDimension * 0.34f
                    val outer = size.minDimension * 0.46f
                    drawLine(
                        color,
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(angle) * inner, center.y + kotlin.math.sin(angle) * inner),
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(angle) * outer, center.y + kotlin.math.sin(angle) * outer),
                        stroke,
                        StrokeCap.Round,
                    )
                }
            }
            ProfileGlyph.SwitchAccount -> {
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.17f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.49f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.53f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.85f), stroke, StrokeCap.Round)
            }
            ProfileGlyph.Server -> {
                val shape = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.08f), size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.34f), cornerRadius = shape, style = Stroke(stroke))
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.58f), size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.34f), cornerRadius = shape, style = Stroke(stroke))
            }
        }
    }
}

private enum class BandKind { Artist, Album, Library, Playlist }

private enum class PlaylistGlyph { All, Sync }

private data class BandEntry(
    val title: String,
    val subtitle: String,
    val coverId: String?,
    val kind: BandKind,
    val focusKey: String,
    val glyph: PlaylistGlyph? = null,
    val action: (() -> Unit)? = null,
)

internal fun mediaBandReturnFocusKey(
    entryKeys: List<String>,
    terminalKey: String,
    lastFocusedKey: String?,
): String = lastFocusedKey
    ?.takeIf { it == terminalKey || it in entryKeys }
    ?: entryKeys.firstOrNull()
    ?: terminalKey

@Composable
private fun MediaBand(
    title: String,
    entries: List<BandEntry>,
    terminalEntry: BandEntry,
    focusedKey: String?,
    focusRequester: FocusRequester,
    rowFocusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    downFocusRequester: FocusRequester,
    onFocused: (String) -> Unit,
    extraTerminalEntry: BandEntry? = null,
) {
    var lastFocusedEntryKey by rememberSaveable(terminalEntry.focusKey) {
        mutableStateOf<String?>(null)
    }
    val entryKeys = entries.map(BandEntry::focusKey)
    val terminalKeys = listOfNotNull(terminalEntry.focusKey, extraTerminalEntry?.focusKey)
    val returnFocusKey = mediaBandReturnFocusKey(
        entryKeys = entryKeys,
        terminalKey = terminalKeys.firstOrNull() ?: terminalEntry.focusKey,
        lastFocusedKey = lastFocusedEntryKey,
    ).let { key -> key.takeIf { it in entryKeys || it in terminalKeys } ?: terminalEntry.focusKey }
    Column {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(entries, key = { _, entry -> entry.focusKey }) { index, entry ->
                BandLockup(
                    entry,
                    Modifier
                        .focusProperties {
                            if (index == 0) left = FocusRequester.Cancel
                            up = upFocusRequester
                            down = downFocusRequester
                        }
                        .then(if (returnFocusKey == entry.focusKey) Modifier.focusRequester(rowFocusRequester) else Modifier)
                        .then(if (focusedKey == entry.focusKey) Modifier.focusRequester(focusRequester) else Modifier)
                        .onFocusChanged {
                            if (it.isFocused) {
                                lastFocusedEntryKey = entry.focusKey
                                onFocused(entry.focusKey)
                            }
                        },
                )
            }
            item {
                BandLockup(
                    terminalEntry,
                    Modifier
                        .focusProperties {
                            if (entries.isEmpty()) left = FocusRequester.Cancel
                            // 有额外末尾条目（如“同步歌单”）时右向焦点放行，让焦点可移动到该条目。
                            if (extraTerminalEntry == null) right = FocusRequester.Cancel
                            up = upFocusRequester
                            down = downFocusRequester
                        }
                        .then(if (returnFocusKey == terminalEntry.focusKey) Modifier.focusRequester(rowFocusRequester) else Modifier)
                        .then(if (focusedKey == terminalEntry.focusKey) Modifier.focusRequester(focusRequester) else Modifier)
                        .onFocusChanged {
                            if (it.isFocused) {
                                lastFocusedEntryKey = terminalEntry.focusKey
                                onFocused(terminalEntry.focusKey)
                            }
                        },
                )
            }
            if (extraTerminalEntry != null) {
                item {
                    BandLockup(
                        extraTerminalEntry,
                        Modifier
                            .focusProperties {
                                right = FocusRequester.Cancel
                                up = upFocusRequester
                                down = downFocusRequester
                            }
                            .then(if (returnFocusKey == extraTerminalEntry.focusKey) Modifier.focusRequester(rowFocusRequester) else Modifier)
                            .then(if (focusedKey == extraTerminalEntry.focusKey) Modifier.focusRequester(focusRequester) else Modifier)
                            .onFocusChanged {
                                if (it.isFocused) {
                                    lastFocusedEntryKey = extraTerminalEntry.focusKey
                                    onFocused(extraTerminalEntry.focusKey)
                                }
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun BandLockup(entry: BandEntry, modifier: Modifier = Modifier) {
    when (entry.kind) {
        BandKind.Artist -> ArtistLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
        BandKind.Album -> AlbumLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
        BandKind.Library -> MyLibraryLockup(
            entry.title,
            entry.subtitle,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
        BandKind.Playlist -> PlaylistBandLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            glyph = entry.glyph,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
    }
}

@Composable
private fun MyLibraryLockup(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 170.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            CollectionArtworkFallbackContent(
                title = title,
                fallback = CollectionArtworkFallback.Collection,
                modifier = Modifier.size(73.dp),
                shape = artworkShape,
            )
            Spacer(Modifier.width(9.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PlaylistBandLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glyph: PlaylistGlyph? = null,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RoundedCornerShape(8.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 170.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            when {
                glyph != null -> PlaylistGlyphIcon(
                    glyph = glyph,
                    color = FnColors.Coral,
                    modifier = Modifier.size(61.dp).background(Color(0xFF2D4A46), artworkShape),
                )
                coverId != null -> RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(61.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(61.dp), artworkShape)
                    },
                )
                else -> InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(61.dp), artworkShape)
            }
            Spacer(Modifier.width(10.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

/** “全部歌单 / 同步歌单”操作条目的图标：全部=四宫格，同步=双向环形箭头。 */
@Composable
private fun PlaylistGlyphIcon(
    glyph: PlaylistGlyph,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        when (glyph) {
            PlaylistGlyph.All -> {
                // 四宫格：2x2 圆角方块
                val cell = size.minDimension * 0.30f
                val gap = size.minDimension * 0.12f
                val left = (size.width - cell * 2 - gap) / 2
                val top = (size.height - cell * 2 - gap) / 2
                listOf(
                    androidx.compose.ui.geometry.Offset(left, top),
                    androidx.compose.ui.geometry.Offset(left + cell + gap, top),
                    androidx.compose.ui.geometry.Offset(left, top + cell + gap),
                    androidx.compose.ui.geometry.Offset(left + cell + gap, top + cell + gap),
                ).forEach { origin ->
                    drawRoundRect(
                        color = color,
                        topLeft = origin,
                        size = androidx.compose.ui.geometry.Size(cell, cell),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.22f),
                    )
                }
            }
            PlaylistGlyph.Sync -> {
                // 双向环形刷新箭头：两条相对的圆弧
                val stroke = 2.2.dp.toPx()
                val radius = size.minDimension * 0.34f
                val center = this.center
                val rect = androidx.compose.ui.geometry.Rect(
                    center.x - radius,
                    center.y - radius,
                    center.x + radius,
                    center.y + radius,
                )
                drawArc(
                    color = color,
                    startAngle = 205f,
                    sweepAngle = 190f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(rect.left, rect.top),
                    size = androidx.compose.ui.geometry.Size(rect.width, rect.height),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = color,
                    startAngle = 25f,
                    sweepAngle = -190f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(rect.left, rect.top),
                    size = androidx.compose.ui.geometry.Size(rect.width, rect.height),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
private fun AllPlaylists(container: AuthenticatedAppDependencies, onOpen: (Playlist) -> Unit) {
    val retainedStore = LocalLibraryRetainedState.current
    val playlistState = retainedStore.list<Playlist>("playlists")
    val playlists = playlistState.snapshot.entries
    val preferences by container.appPreferences.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(playlistState, container.musicRepository::playlists)
    }
    // 用户自定义排序（guid 草稿）：非空时用其显示；为空时用“用户排序 + 服务器顺序”的基准顺序。
    var draftGuids by remember(playlists, preferences.playlistOrder) {
        mutableStateOf<List<String>?>(null)
    }
    val baseOrdered = applyPlaylistOrder(playlists, preferences.playlistOrder)
    val displayList = if (draftGuids != null) {
        draftGuids.orEmpty().mapNotNull { guid -> playlists.firstOrNull { it.guid.value == guid } }
    } else {
        baseOrdered
    }
    var reordering by remember { mutableStateOf(false) }
    var focusedIndex by remember { mutableStateOf(0) }
    var centerDownAt by remember { mutableStateOf(0L) }
    val listState = rememberLazyListState()
    val focusRequesters = remember(displayList.size) { List(displayList.size) { FocusRequester() } }
    var initialFocusRequested by remember { mutableStateOf(false) }

    fun startReorder() {
        if (displayList.isEmpty()) return
        draftGuids = draftGuids ?: displayList.map { it.guid.value }
        reordering = true
    }

    fun commitReorder() {
        draftGuids?.let { container.appPreferences.setPlaylistOrder(it) }
        draftGuids = null
        reordering = false
    }

    fun cancelReorder() {
        draftGuids = null
        reordering = false
    }

    fun moveBy(direction: Int) {
        if (!reordering) return
        val from = focusedIndex
        val to = (from + direction).coerceIn(displayList.indices)
        if (to == from) return
        val guids = (draftGuids ?: displayList.map { it.guid.value }).toMutableList()
        val moved = guids.removeAt(from)
        guids.add(to, moved)
        draftGuids = guids
        focusedIndex = to
        runCatching { focusRequesters[to].requestFocus() }
        scope.launch { runCatching { listState.animateScrollToItem(to) } }
    }

    LaunchedEffect(displayList.size, focusedIndex, reordering) {
        if (displayList.isEmpty() || initialFocusRequested && !reordering) return@LaunchedEffect
        val target = if (reordering) focusedIndex else focusedIndex.coerceIn(0, displayList.lastIndex.coerceAtLeast(0))
        runCatching { focusRequesters[target].requestFocus() }
        if (!reordering) initialFocusRequested = true
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 28.dp)
            .onPreviewKeyEvent { event ->
                val key = event.key
                val type = event.type
                if (key == Key.DirectionCenter || key == Key.Enter) {
                    if (type == KeyEventType.KeyDown) {
                        // 只记录首次按下的时间；遥控器长按会触发按键自动重复，不能每次都重置计时。
                        if (centerDownAt == 0L) centerDownAt = SystemClock.elapsedRealtime()
                    } else if (type == KeyEventType.KeyUp) {
                        val held = SystemClock.elapsedRealtime() - centerDownAt
                        if (reordering) {
                            commitReorder()
                        } else if (held >= REORDER_LONG_PRESS_THRESHOLD_MS) {
                            startReorder()
                        } else {
                            displayList.getOrNull(focusedIndex)?.let(onOpen)
                        }
                        centerDownAt = 0L
                    }
                    return@onPreviewKeyEvent true
                }
                if (reordering && (key == Key.DirectionLeft || key == Key.DirectionRight)) {
                    if (type == KeyEventType.KeyDown) {
                        moveBy(if (key == Key.DirectionRight) 1 else -1)
                    }
                    return@onPreviewKeyEvent true
                }
                if (key == Key.Back && type == KeyEventType.KeyDown) {
                    if (reordering) {
                        cancelReorder()
                        return@onPreviewKeyEvent true
                    }
                }
                false
            },
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("全部歌单", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (reordering) {
                            "排序模式：按左右键移动歌单，按确定键保存排序"
                        } else {
                            "共 ${displayList.size} 个歌单 · 长按确定键进入排序"
                        },
                        color = FnColors.Muted,
                        fontSize = 15.sp,
                    )
                }
                if (reordering) {
                    Text("排序中…", color = FnColors.Coral, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (displayList.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("还没有歌单", color = FnColors.Muted, fontSize = 19.sp)
                }
            } else {
                LazyRow(
                    state = listState,
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(displayList, key = { _, playlist -> playlist.guid.value }) { index, playlist ->
                        val isMoving = reordering && index == focusedIndex
                        PlaylistTile(
                            title = playlist.name,
                            subtitle = if (isMoving) "←  → 移动" else "歌单",
                            coverId = playlist.coverId,
                            accent = FnColors.Coral,
                            modifier = Modifier
                                .focusRequester(focusRequesters[index])
                                .focusProperties {
                                    up = FocusRequester.Cancel
                                    down = FocusRequester.Cancel
                                }
                                .onFocusChanged { if (it.isFocused) focusedIndex = index },
                            onClick = {
                                focusedIndex = index
                                onOpen(playlist)
                            },
                        )
                    }
                }
            }
        }
    }
}

private const val REORDER_LONG_PRESS_THRESHOLD_MS = 600L

@Composable
private fun ArtistGrid(container: AuthenticatedAppDependencies, onOpen: (Artist) -> Unit) {
    PagedCatalogPage(
        stateKey = "artists",
        title = "全部歌手",
        totalLabel = { "$it 位歌手" },
        loader = { page -> container.musicRepository.artists(page, FULL_CATALOG_PAGE_SIZE) },
        key = { it.guid.value },
    ) { artist, modifier ->
        ArtistLockup(artist.name, "${artist.trackCount ?: 0} 首歌曲", artist.coverId, modifier = modifier) { onOpen(artist) }
    }
}

@Composable
private fun AlbumGrid(container: AuthenticatedAppDependencies, onOpen: (Album) -> Unit) {
    PagedCatalogPage(
        stateKey = "albums",
        title = "全部专辑",
        totalLabel = { "$it 张专辑" },
        loader = { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        key = { it.guid.value },
    ) { album, modifier ->
        AlbumLockup(album.name, album.artistName.orEmpty(), album.coverId, modifier = modifier) { onOpen(album) }
    }
}

@Composable
private fun <T> PagedCatalogPage(
    stateKey: String,
    title: String,
    totalLabel: (Int) -> String,
    loader: suspend (Int) -> Page<T>,
    key: (T) -> String,
    item: @Composable (T, Modifier) -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val retained = retainedStore.paged<T>("grid:$stateKey")
    val snapshot = retained.snapshot
    val entries = snapshot.entries
    var currentPage by rememberSaveable(stateKey) { mutableStateOf(1) }
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var lastFocusedIndex by rememberSaveable(stateKey) { mutableStateOf(0) }
    var pendingPage by remember(stateKey) { mutableStateOf<Int?>(null) }
    var pagerFocusedTarget by remember(stateKey) { mutableStateOf<CatalogPagerTarget?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    val previousPageFocus = remember(stateKey) { FocusRequester() }
    val nextPageFocus = remember(stateKey) { FocusRequester() }

    fun load(target: Int) {
        if (retained.loading || target > 1 && !retained.snapshot.hasNext) return
        retained.loading = true
        retainedStore.scope.launch {
            runCatching { loader(target) }
                .onSuccess { retained.snapshot = retainLoadedPage(retained.snapshot, it, key) }
                .onFailure {
                    retained.snapshot = retained.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = retained.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            retained.loading = false
        }
    }
    LaunchedEffect(stateKey) {
        if (shouldLoadInitialPage(retained.snapshot)) {
            load(1)
        }
    }

    Box(Modifier.fillMaxSize()) {
        val columns = 4
        val rows = 3
        val pageSize = FULL_CATALOG_PAGE_SIZE
        val horizontalPadding = 64.dp
        val verticalPadding = 44.dp
        val gridHeight = 95.dp * rows + 14.dp * (rows - 1) + 8.dp
        val totalPages = catalogPageCount(snapshot.total, entries.size, pageSize)
        val visibleEntries = catalogPageEntries(entries, currentPage, pageSize)
        val itemFocuses = remember(stateKey, pageSize) { List(pageSize) { FocusRequester() } }
        val retryFocus = remember(stateKey) { FocusRequester() }
        val canPrevious = currentPage > 1
        val canNext = currentPage < totalPages
        val returnItemFocus = itemFocuses[
            lastFocusedIndex.coerceIn(0, visibleEntries.lastIndex.coerceAtLeast(0)),
        ]

        fun showPage(target: Int) {
            if (target !in 1..totalPages) return
            val start = catalogPageStartIndex(target, pageSize)
            if (start < entries.size) {
                currentPage = target
                pendingPage = null
            } else {
                pendingPage = target
                if (!retained.loading) load(target)
            }
        }

        LaunchedEffect(snapshot.initialLoadCompleted, entries, pageSize, focusedKey) {
            if (!snapshot.initialLoadCompleted || entries.isEmpty() || initialFocusRequested) return@LaunchedEffect
            val retainedIndex = focusedKey?.let { retainedKey -> entries.indexOfFirst { key(it) == retainedKey } } ?: -1
            val targetPage = if (retainedIndex >= 0) retainedIndex / pageSize + 1 else currentPage.coerceIn(1, totalPages)
            if (currentPage != targetPage) {
                currentPage = targetPage
                return@LaunchedEffect
            }
            val targetIndex = if (retainedIndex >= 0) retainedIndex % pageSize else 0
            focusedKey = key(visibleEntries.getOrElse(targetIndex) { visibleEntries.first() })
            lastFocusedIndex = targetIndex.coerceAtMost(visibleEntries.lastIndex)
            yield()
            runCatching { itemFocuses[lastFocusedIndex].requestFocus() }
            initialFocusRequested = true
        }

        LaunchedEffect(snapshot.initialLoadCompleted, entries, snapshot.error) {
            if (
                !snapshot.initialLoadCompleted ||
                entries.isNotEmpty() ||
                snapshot.error == null ||
                initialFocusRequested
            ) return@LaunchedEffect
            yield()
            runCatching { retryFocus.requestFocus() }
            initialFocusRequested = true
        }

        LaunchedEffect(snapshot.initialLoadCompleted, totalPages, pageSize) {
            if (snapshot.initialLoadCompleted && currentPage > totalPages) currentPage = totalPages
        }

        LaunchedEffect(currentPage, pageSize, entries.size, snapshot.page, snapshot.hasNext) {
            if (
                snapshot.initialLoadCompleted &&
                !retained.loading &&
                shouldPrefetchCatalogContinuation(currentPage, pageSize, entries.size, snapshot.hasNext)
            ) {
                load(snapshot.page + 1)
            }
        }

        LaunchedEffect(pendingPage, entries.size, snapshot.hasNext, retained.loading, snapshot.error) {
            val target = pendingPage ?: return@LaunchedEffect
            if (catalogPageStartIndex(target, pageSize) < entries.size) {
                currentPage = target.coerceAtMost(totalPages)
                pendingPage = null
            } else if (!retained.loading && snapshot.hasNext && snapshot.error == null) {
                load(target)
            } else if (!retained.loading) {
                pendingPage = null
            }
        }

        LaunchedEffect(canPrevious, canNext, pagerFocusedTarget) {
            when {
                pagerFocusedTarget == CatalogPagerTarget.Previous && !canPrevious && canNext -> {
                    yield()
                    runCatching { nextPageFocus.requestFocus() }
                }

                pagerFocusedTarget == CatalogPagerTarget.Next && !canNext && canPrevious -> {
                    yield()
                    runCatching { previousPageFocus.requestFocus() }
                }
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                snapshot.total?.let { total ->
                    Spacer(Modifier.width(14.dp))
                    Text(totalLabel(total), color = FnColors.Muted, fontSize = 12.sp)
                }
                snapshot.error?.let { error ->
                    Spacer(Modifier.width(18.dp))
                    Text(appErrorMessage(error), color = FnColors.Coral, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight),
                userScrollEnabled = false,
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(
                    count = visibleEntries.size,
                    key = { index -> key(visibleEntries[index]) },
                ) { index ->
                    val entry = visibleEntries[index]
                    val entryKey = key(entry)
                    val column = index % columns
                    val nextRowIndex = index + columns
                    val pagerTarget = catalogPagerTarget(column, columns, canPrevious, canNext)
                    item(
                        entry,
                        Modifier
                            .focusProperties {
                                left = itemFocuses.getOrNull(index - 1)
                                    ?.takeIf { column > 0 }
                                    ?: FocusRequester.Cancel
                                right = itemFocuses.getOrNull(index + 1)
                                    ?.takeIf { column < columns - 1 && index + 1 < visibleEntries.size }
                                    ?: FocusRequester.Cancel
                                up = itemFocuses.getOrNull(index - columns) ?: FocusRequester.Cancel
                                down = if (nextRowIndex < visibleEntries.size) {
                                    itemFocuses[nextRowIndex]
                                } else {
                                    when (pagerTarget) {
                                        CatalogPagerTarget.Previous -> previousPageFocus
                                        CatalogPagerTarget.Next -> nextPageFocus
                                        null -> FocusRequester.Cancel
                                    }
                                }
                            }
                            .focusRequester(itemFocuses[index])
                            .onFocusChanged {
                                if (it.isFocused) {
                                    focusedKey = entryKey
                                    lastFocusedIndex = index
                                }
                            },
                    )
                }

                if (visibleEntries.isEmpty() && snapshot.error != null) {
                    item {
                        CatalogRetryButton(
                            loading = retained.loading,
                            modifier = Modifier.focusRequester(retryFocus),
                        ) { load(1) }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            CatalogPager(
                currentPage = currentPage,
                totalPages = totalPages,
                canPrevious = canPrevious,
                canNext = canNext,
                previousFocus = previousPageFocus,
                nextFocus = nextPageFocus,
                upFocus = returnItemFocus,
                onPagerFocused = { pagerFocusedTarget = it },
                onPrevious = { showPage(currentPage - 1) },
                onNext = { showPage(currentPage + 1) },
            )
        }
    }
}

@Composable
private fun <T> GridPage(
    title: String,
    entries: List<T>,
    key: (T) -> String,
    item: @Composable (T, Modifier) -> Unit,
) {
    var focusedKey by rememberSaveable(title) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(title) { mutableStateOf(false) }
    val contentFocus = remember(title) { FocusRequester() }
    val gridState = rememberLazyGridState()
    LaunchedEffect(entries, focusedKey) {
        if (entries.isEmpty() || initialFocusRequested) return@LaunchedEffect
        val keys = entries.map(key)
        focusedKey = focusedKey?.takeIf(keys::contains) ?: keys.first()
        yield()
        runCatching { contentFocus.requestFocus() }
        initialFocusRequested = true
    }
    Column(Modifier.fillMaxSize().padding(64.dp, 44.dp)) {
        Text(title, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(entries, key = key) { entry ->
                val entryKey = key(entry)
                item(
                    entry,
                    Modifier.then(if (focusedKey == entryKey) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = entryKey },
                )
            }
        }
    }
}

private enum class ArtistDetailSection { Songs, Albums }

private data class TrackDetailTab(
    val key: String,
    val label: String,
    val selected: Boolean,
    val onFocus: () -> Unit,
    val onSelect: () -> Unit,
)

private data class TrackDetailHeader(
    val kind: String,
    val declaredTrackCount: Int? = null,
    val extraMetadata: String? = null,
    val artworkFallback: CollectionArtworkFallback = CollectionArtworkFallback.Initial,
    val tabs: List<TrackDetailTab> = emptyList(),
    val onBack: () -> Unit,
)

private enum class CollectionArtworkFallback { Initial, Artist, Favorites, Collection }

private sealed interface TrackCollectionPrimaryAction {
    data object PlayAll : TrackCollectionPrimaryAction
    data class StartRoam(val onStarted: () -> Unit) : TrackCollectionPrimaryAction
}

@Composable
private fun ArtistDetail(
    container: AuthenticatedAppDependencies,
    artist: Artist,
    onBack: () -> Unit,
    onAlbum: (Album) -> Unit,
    onPlayer: (Track) -> Unit,
) {
    val stateKey = "artist:${artist.guid.value}"
    val retainedStore = LocalLibraryRetainedState.current
    val albumState = retainedStore.paged<Album>("$stateKey:albums")
    val albumSnapshot = albumState.snapshot
    val albums = albumSnapshot.entries
    var selectedSection by rememberSaveable(stateKey) { mutableStateOf(ArtistDetailSection.Songs) }
    var focusedArea by rememberSaveable(stateKey) { mutableStateOf("songs") }
    fun loadAlbums(target: Int) {
        if (albumState.loading || target > 1 && !albumState.snapshot.hasNext) return
        albumState.loading = true
        retainedStore.scope.launch {
            runCatching { container.musicRepository.artistAlbums(artist.guid.value, target) }
                .onSuccess {
                    albumState.snapshot = retainLoadedPage(albumState.snapshot, it) { album -> album.guid.value }
                }
                .onFailure {
                    albumState.snapshot = albumState.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = albumState.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            albumState.loading = false
        }
    }
    LaunchedEffect(stateKey) {
        if (shouldLoadInitialPage(albumState.snapshot)) loadAlbums(1)
    }
    val tabs = ArtistDetailSection.entries.map { section ->
        TrackDetailTab(
            key = "artist-tab:${section.name}",
            label = if (section == ArtistDetailSection.Songs) "歌曲" else "专辑",
            selected = selectedSection == section,
            onFocus = { focusedArea = "tabs" },
            onSelect = {
                selectedSection = section
                focusedArea = "tabs"
            },
        )
    }
    TrackCollection(
        container = container,
        stateKey = "$stateKey:tracks",
        title = artist.name,
        coverId = artist.coverId,
        loader = { container.musicRepository.artistTracks(artist.guid.value, it) },
        queueSource = { sort -> QueueSource.Artist(artist.guid.value, sort) },
        onPlayer = onPlayer,
        initialFocusEnabled = selectedSection == ArtistDetailSection.Songs && focusedArea == "songs",
        onFocusOwnerChanged = { focusedArea = "songs" },
        detailHeader = TrackDetailHeader(
            kind = "歌手",
            declaredTrackCount = artist.trackCount,
            extraMetadata = artist.albumCount?.let { "$it 张专辑" },
            artworkFallback = CollectionArtworkFallback.Artist,
            tabs = tabs,
            onBack = onBack,
        ),
        showTrackList = selectedSection == ArtistDetailSection.Songs,
        alternateContent = {
            ArtistAlbumGrid(
                stateKey = "$stateKey:album-grid",
                snapshot = albumSnapshot,
                loading = albumState.loading,
                initialFocusEnabled = selectedSection == ArtistDetailSection.Albums && focusedArea == "albums",
                onLoad = ::loadAlbums,
                onFocused = { focusedArea = "albums" },
                onAlbum = onAlbum,
            )
        },
    )
}

@Composable
private fun ArtistAlbumGrid(
    stateKey: String,
    snapshot: RetainedPageSnapshot<Album>,
    loading: Boolean,
    initialFocusEnabled: Boolean,
    onLoad: (Int) -> Unit,
    onFocused: () -> Unit,
    onAlbum: (Album) -> Unit,
) {
    val albums = snapshot.entries
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    val restoredFocus = remember(stateKey) { FocusRequester() }
    val gridState = rememberLazyGridState()
    LaunchedEffect(snapshot.initialLoadCompleted, albums, initialFocusEnabled, focusedKey) {
        if (!initialFocusEnabled || !snapshot.initialLoadCompleted || albums.isEmpty() || initialFocusRequested) return@LaunchedEffect
        val availableKeys = albums.map { it.guid.value }
        val targetKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.first()
        if (focusedKey != targetKey) {
            focusedKey = targetKey
            return@LaunchedEffect
        }
        repeat(3) {
            withFrameNanos { }
            if (runCatching { restoredFocus.requestFocus() }.getOrDefault(false)) {
                initialFocusRequested = true
                return@LaunchedEffect
            }
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        modifier = Modifier.fillMaxSize().padding(top = 12.dp),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (albums.isEmpty() && loading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("正在加载专辑", color = FnColors.Muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 20.dp))
            }
        }
        items(albums, key = { it.guid.value }) { album ->
            val index = albums.indexOf(album)
            DetailAlbumCard(
                album = album,
                modifier = Modifier
                    .then(if (focusedKey == album.guid.value) Modifier.focusRequester(restoredFocus) else Modifier)
                    .onFocusChanged {
                        if (it.isFocused) {
                            focusedKey = album.guid.value
                            onFocused()
                            if (snapshot.hasNext && index >= albums.size - 6) onLoad(snapshot.page + 1)
                        }
                    },
                onClick = {
                    focusedKey = album.guid.value
                    onAlbum(album)
                },
            )
        }
        if (albums.isEmpty() && !loading && snapshot.error != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Button(onClick = { onLoad(1) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("专辑加载失败，重试")
                }
            }
        }
        if (snapshot.hasNext) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Button(
                    enabled = !loading,
                    onClick = { onLoad(snapshot.page + 1) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(if (loading) "正在加载" else "加载更多专辑")
                }
            }
        }
    }
}

@Composable
private fun DetailAlbumCard(album: Album, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val container = LocalAuthenticatedDependencies.current
    val albumCoverId = album.coverId
    val shape = RoundedCornerShape(6.dp)
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(106.dp)
            .onFocusChanged { state ->
                if (state.isFocused && albumCoverId != null) {
                    container.artworkBitmapCache.prefetch(albumCoverId, CoverVariant.Grid)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Surface,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(9.dp),
    ) {
        val contentColor = LocalContentColor.current
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            val artworkShape = RoundedCornerShape(4.dp)
            if (albumCoverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = albumCoverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(88.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(album.name, FnColors.Coral, Modifier.fillMaxSize(), artworkShape)
                    },
                )
            } else {
                InitialArtworkPlaceholder(album.name, FnColors.Coral, Modifier.size(88.dp), artworkShape)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(
                    album.name,
                    color = contentColor,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val metadata = listOfNotNull(
                    album.releaseDate?.takeIf(String::isNotBlank),
                    album.trackCount?.let { "$it 首" },
                ).joinToString(" · ")
                if (metadata.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        metadata,
                        color = contentColor.copy(alpha = 0.68f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackCollection(
    container: AuthenticatedAppDependencies,
    stateKey: String,
    title: String,
    subtitle: String = "",
    coverId: String? = null,
    loader: suspend (Int) -> Page<Track>,
    queueSource: (String) -> QueueSource,
    onPlayer: (Track) -> Unit,
    initialFocusEnabled: Boolean = true,
    onFocusOwnerChanged: () -> Unit = {},
    detailHeader: TrackDetailHeader,
    primaryAction: TrackCollectionPrimaryAction = TrackCollectionPrimaryAction.PlayAll,
    showTrackList: Boolean = true,
    alternateContent: @Composable () -> Unit = {},
    contentRevision: Long = 0L,
    emptyMessage: String = "暂无歌曲",
    /** 专辑详情：按碟号分组显示（CD1、CD2…，无碟号统一进「＃」组）。 */
    discGrouped: Boolean = false,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val retained = retainedStore.tracks(stateKey)
    val snapshot = retained.snapshot
    val tracks = snapshot.tracks
    val loadedPages = snapshot.loadedPages
    val page = snapshot.page
    val hasNext = snapshot.hasNext
    val loading = retained.loading
    val error = snapshot.error
    val expectedTotal = snapshot.expectedTotal
    val expectedSort = snapshot.expectedSort
    val playbackState by container.playbackController.state.collectAsStateWithLifecycle()
    val currentGuid = playbackState.queueItems.firstOrNull { it.isCurrent }?.mediaId
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    var settleNowPlaying by remember(stateKey) { mutableStateOf(true) }
    val restoredFocus = remember(stateKey) { FocusRequester() }
    val listState = rememberLazyListState()
    val actionScope = rememberCoroutineScope()
    var primaryActionRunning by remember(stateKey) { mutableStateOf(false) }
    var loadedContentRevision by rememberSaveable(stateKey) { mutableStateOf<Long?>(null) }
    fun setError(value: AppError?) {
        retained.snapshot = retained.snapshot.copy(error = value)
    }
    fun load(target: Int) {
        if (retained.loading) return
        retained.loading = true
        retainedStore.scope.launch {
            runCatching { loader(target) }
                .onSuccess {
                    retained.snapshot = retainTrackCollectionPage(retained.snapshot, it, target)
                }
                .onFailure {
                    retained.snapshot = retained.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = retained.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            retained.loading = false
        }
    }
    fun play(index: Int) {
        val target = tracks.getOrNull(index)?.takeIf(::isTrackPlayable) ?: return
        val window = exactTrackQueueWindow(loadedPages, index) ?: run {
            setError(AppError.CollectionChanged)
            return
        }
        val queue = container.musicRepository.prepareQueue(window.items)
        val queueIds = queue.map { it.track.guid.value }
        val segmentIds = window.segments.flatMap(QueuePageSegment::mediaIds)
        val queueIndex = queue.indexOfFirst { it.track.guid == target.guid }
        if (queueIds != segmentIds || queueIndex < 0) {
            setError(AppError.TranscodeUnavailable)
            return
        }
        if (queue.isEmpty()) {
            setError(AppError.TranscodeUnavailable)
            return
        }
        val sort = expectedSort ?: run {
            setError(AppError.CollectionChanged)
            return
        }
        actionScope.launch {
            val transition = runCatching {
                container.playbackController.playQueue(
                    tracks = queue,
                    startIndex = queueIndex,
                    source = queueSource(sort),
                    windowStart = window.segments.first().sourceStartIndex,
                    firstPage = window.segments.first().page,
                    lastPage = window.segments.last().page,
                    knownTotal = expectedTotal,
                    segments = window.segments,
                )
            }.getOrElse {
                setError(AppError.Unknown(it.message))
                return@launch
            }
            if (transition == null) {
                setError(AppError.TranscodeUnavailable)
                return@launch
            }
            runCatching { transition.awaitCommitted() }
                .onSuccess {
                    setError(null)
                    onPlayer(target)
                }
                .onFailure { setError(AppError.Unknown(it.message)) }
        }
    }
    fun runPrimaryAction() {
        when (val action = primaryAction) {
            TrackCollectionPrimaryAction.PlayAll -> play(tracks.indexOfFirst(::isTrackPlayable))
            is TrackCollectionPrimaryAction.StartRoam -> {
                if (primaryActionRunning) return
                if (container.playbackController.state.value.queueKind == QueueKind.Roam) {
                    action.onStarted()
                    return
                }
                primaryActionRunning = true
                actionScope.launch {
                    if (container.playbackController.startRoam()) {
                        setError(null)
                        action.onStarted()
                    } else {
                        setError(container.playbackController.state.value.roamError ?: AppError.Unknown())
                    }
                    primaryActionRunning = false
                }
            }
        }
    }
    LaunchedEffect(stateKey, contentRevision) {
        if (loadedContentRevision != null && loadedContentRevision != contentRevision) {
            retained.snapshot = RetainedTrackCollectionSnapshot()
            initialFocusRequested = false
        }
        loadedContentRevision = contentRevision
        if (!retained.snapshot.initialLoadCompleted) {
            load(1)
        }
    }
    val playableTracks = tracks.filter(::isTrackPlayable)
    val primaryActionEnabled = when (primaryAction) {
        TrackCollectionPrimaryAction.PlayAll -> playableTracks.isNotEmpty()
        is TrackCollectionPrimaryAction.StartRoam -> true
    }
    val primaryActionLabel = when (primaryAction) {
        TrackCollectionPrimaryAction.PlayAll -> "播放全部"
        is TrackCollectionPrimaryAction.StartRoam -> "随机漫游"
    }
    LaunchedEffect(snapshot.initialLoadCompleted, tracks, focusedKey, initialFocusEnabled, showTrackList, primaryActionEnabled) {
        if (!initialFocusEnabled || !snapshot.initialLoadCompleted || initialFocusRequested) return@LaunchedEffect
        val availableKeys = buildList {
            if (primaryActionEnabled) add("primary-action")
            detailHeader.tabs.filter { it.selected }.forEach { add(it.key) }
            if (showTrackList) addAll(playableTracks.map { it.guid.value })
            add("detail-back")
        }
        // 进入/从播放页返回时，若当前正在播放的歌曲在本列表，优先选中它；
        // 用户手动移动焦点后（settleNowPlaying 已复位）不再抢焦点。
        val nowPlayingKey = settleNowPlaying.takeIf { it }?.let {
            currentGuid?.takeIf(availableKeys::contains)
        }
        val targetKey = nowPlayingKey
            ?: focusedKey?.takeIf(availableKeys::contains)
            ?: availableKeys.firstOrNull()
        settleNowPlaying = false
        if (focusedKey != targetKey) {
            focusedKey = targetKey
            return@LaunchedEffect
        }
        if (targetKey != null) {
            // 当前播放歌曲行可能位于视口外：先滚动到该行，再请求焦点（未组合的行无法聚焦）。
            if (targetKey == currentGuid) {
                val nowPlayingIndex = tracks.indexOfFirst { it.guid.value == targetKey }
                if (nowPlayingIndex >= 0) {
                    val lazyIndex = lazyIndexForTrackIndex(nowPlayingIndex, tracks, discGrouped)
                    runCatching { listState.scrollToItem(lazyIndex.coerceAtLeast(0)) }
                }
            }
            repeat(3) {
                withFrameNanos { }
                if (runCatching { restoredFocus.requestFocus() }.getOrDefault(false)) {
                    initialFocusRequested = true
                    return@LaunchedEffect
                }
            }
        }
    }
    DetailTrackCollection(
        container = container,
        header = detailHeader,
        title = title,
        subtitle = subtitle,
        coverId = coverId,
        trackCount = detailHeader.declaredTrackCount ?: expectedTotal?.takeIf { it > 0 },
        tracks = tracks,
        currentGuid = currentGuid,
        loading = loading,
        error = error,
        hasNext = hasNext,
        listState = listState,
        focusedKey = focusedKey,
        restoredFocus = restoredFocus,
        primaryActionLabel = primaryActionLabel,
        primaryActionEnabled = primaryActionEnabled,
        showTrackList = showTrackList,
        onFocusKey = {
            focusedKey = it
            onFocusOwnerChanged()
        },
        onPrimaryAction = ::runPrimaryAction,
        onTrackFocused = { index, key ->
            focusedKey = key
            onFocusOwnerChanged()
            if (hasNext && index >= tracks.size - 15) load(page + 1)
        },
        onTrack = ::play,
        onLoadMore = { load(page + 1) },
        alternateContent = alternateContent,
        emptyMessage = emptyMessage,
        discGrouped = discGrouped,
    )
}

@Composable
private fun DetailTrackCollection(
    container: AuthenticatedAppDependencies,
    header: TrackDetailHeader,
    title: String,
    subtitle: String,
    coverId: String?,
    trackCount: Int?,
    tracks: List<Track>,
    currentGuid: String?,
    loading: Boolean,
    error: AppError?,
    hasNext: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    focusedKey: String?,
    restoredFocus: FocusRequester,
    primaryActionLabel: String,
    primaryActionEnabled: Boolean,
    showTrackList: Boolean,
    onFocusKey: (String) -> Unit,
    onPrimaryAction: () -> Unit,
    onTrackFocused: (Int, String) -> Unit,
    onTrack: (Int) -> Unit,
    onLoadMore: () -> Unit,
    alternateContent: @Composable () -> Unit,
    emptyMessage: String,
    discGrouped: Boolean = false,
) {
    // 歌曲行锚定：上下换行时由我们自己滚一帧，避免"框先动、屏幕后动"
    val trackRowAnchor = remember { intArrayOf(-1) }
    val suppressTrackBringIntoView = remember { BooleanArray(1) }
    val trackBringIntoViewSpec = rememberSuppressedBringIntoViewSpec(suppressTrackBringIntoView)
    LaunchedEffect(tracks, focusedKey) {
        val trackFocused = focusedKey != null && tracks.any { it.guid.value == focusedKey }
        if (!trackFocused) {
            // 焦点不在歌曲行上（返回键 / 标签 / 播放全部 / 加载更多）：滚动交回框架
            suppressTrackBringIntoView[0] = false
            trackRowAnchor[0] = -1
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 42.dp, vertical = 24.dp)) {
        Row(Modifier.fillMaxWidth().height(184.dp), verticalAlignment = Alignment.Top) {
            DetailBackButton(
                modifier = Modifier
                    .then(if (focusedKey == "detail-back") Modifier.focusRequester(restoredFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) onFocusKey("detail-back") },
                onClick = header.onBack,
            )
            Spacer(Modifier.width(18.dp))
            val artworkShape = RoundedCornerShape(6.dp)
            CollectionArtwork(
                container = container,
                title = title,
                coverId = coverId,
                fallback = header.artworkFallback,
                modifier = Modifier.size(184.dp),
                shape = artworkShape,
            )
            Spacer(Modifier.width(24.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                if (header.kind.isNotBlank() && header.kind != title) {
                    Text(header.kind, color = FnColors.Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(7.dp))
                }
                Text(
                    title,
                    fontSize = 31.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val metadata = buildList {
                    if (subtitle.isNotBlank()) add(subtitle)
                    trackCount?.let { add("$it 首歌曲") }
                    header.extraMetadata?.takeIf(String::isNotBlank)?.let(::add)
                }.joinToString("  ·  ")
                if (metadata.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(metadata, color = FnColors.Muted, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    header.tabs.forEach { tab ->
                        DetailTabButton(
                            label = tab.label,
                            selected = tab.selected,
                            modifier = Modifier
                                .then(if (focusedKey == tab.key) Modifier.focusRequester(restoredFocus) else Modifier)
                                .onFocusChanged {
                                    if (it.isFocused) {
                                        onFocusKey(tab.key)
                                        tab.onFocus()
                                    }
                                },
                            onClick = tab.onSelect,
                        )
                    }
                    val primaryShape = RoundedCornerShape(6.dp)
                    Button(
                        enabled = primaryActionEnabled,
                        onClick = onPrimaryAction,
                        modifier = Modifier
                            .then(if (focusedKey == "primary-action") Modifier.focusRequester(restoredFocus) else Modifier)
                            .onFocusChanged { if (it.isFocused) onFocusKey("primary-action") }
                            .height(44.dp),
                        shape = ButtonDefaults.shape(
                            primaryShape,
                            primaryShape,
                            primaryShape,
                            primaryShape,
                            primaryShape,
                        ),
                        scale = ButtonDefaults.scale(focusedScale = 1.035f),
                        colors = ButtonDefaults.colors(
                            containerColor = FnColors.Surface,
                            contentColor = FnColors.Text,
                            focusedContainerColor = FnColors.FocusFill,
                            focusedContentColor = FnColors.Text,
                            pressedContainerColor = FnColors.FocusFill,
                            pressedContentColor = FnColors.Text,
                        ),
                        border = ButtonDefaults.border(
                            border = Border(BorderStroke(1.dp, FnColors.Coral.copy(alpha = 0.76f)), shape = primaryShape),
                            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                        ),
                        contentPadding = PaddingValues(horizontal = 19.dp, vertical = 0.dp),
                    ) {
                        Text("▶  $primaryActionLabel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.12f)))
        if (showTrackList) {
            DetailTrackColumnHeader()
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.09f)))
            CompositionLocalProvider(LocalBringIntoViewSpec provides trackBringIntoViewSpec) {
            LazyColumn(Modifier.weight(1f), state = listState) {
                if (error != null) {
                    item { InlineError(error) }
                }
                if (tracks.isEmpty() && loading) {
                    item {
                        Text("正在加载歌曲", color = FnColors.Muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 20.dp))
                    }
                }
                if (tracks.isEmpty() && !loading && error == null) {
                    item {
                        Text(
                            emptyMessage,
                            color = FnColors.Muted,
                            fontSize = 17.sp,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
                if (discGrouped) {
                    var previousDisc: Int? = null
                    var positionInDisc = 0
                    tracks.forEachIndexed { index, track ->
                        val disc = discGroupOf(track)
                        if (previousDisc == null || disc != previousDisc) {
                            positionInDisc = 0
                            item(key = "disc-header-$index") { DetailDiscHeader(disc) }
                            previousDisc = disc
                        }
                        positionInDisc += 1
                        item(key = track.guid.value) {
                            DetailTrackRow(
                                index = index,
                                track = track,
                                numberLabel = if (track.trackNo > 0) track.trackNo else positionInDisc,
                                enabled = isTrackPlayable(track),
                                nowPlaying = track.guid.value == currentGuid,
                                modifier = Modifier
                                    .then(if (focusedKey == track.guid.value) Modifier.focusRequester(restoredFocus) else Modifier)
                                    .onFocusChanged {
                                        if (it.isFocused) {
                                            // 能自己对齐就自己滚（同一帧完成）；行还没排进可视区时交回框架
                                            suppressTrackBringIntoView[0] =
                                                alignFocusedRowToAnchor(listState, track.guid.value, trackRowAnchor)
                                            onTrackFocused(index, track.guid.value)
                                        }
                                    },
                                onClick = { onTrack(index) },
                            )
                        }
                    }
                } else {
                    itemsIndexed(tracks, key = { _, track -> track.guid.value }) { index, track ->
                        DetailTrackRow(
                            index = index,
                            track = track,
                            enabled = isTrackPlayable(track),
                            nowPlaying = track.guid.value == currentGuid,
                            modifier = Modifier
                                .then(if (focusedKey == track.guid.value) Modifier.focusRequester(restoredFocus) else Modifier)
                                .onFocusChanged {
                                    if (it.isFocused) {
                                        suppressTrackBringIntoView[0] =
                                            alignFocusedRowToAnchor(listState, track.guid.value, trackRowAnchor)
                                        onTrackFocused(index, track.guid.value)
                                    }
                                },
                            onClick = { onTrack(index) },
                        )
                    }
                }
                if (hasNext) {
                    item {
                        Button(
                            enabled = !loading,
                            onClick = onLoadMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .padding(top = 5.dp)
                                .onFocusChanged {
                                    if (it.isFocused) {
                                        suppressTrackBringIntoView[0] = false
                                        trackRowAnchor[0] = -1
                                    }
                                },
                        ) {
                            Text(if (loading) "正在加载" else "加载更多")
                        }
                    }
                }
            }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) { alternateContent() }
        }
    }
}

@Composable
private fun CollectionArtwork(
    container: AuthenticatedAppDependencies,
    title: String,
    coverId: String?,
    fallback: CollectionArtworkFallback,
    modifier: Modifier,
    shape: Shape,
) {
    val resolvedShape = if (fallback == CollectionArtworkFallback.Artist) CircleShape else shape
    if (coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Grid,
            modifier = modifier,
            shape = resolvedShape,
            contentScale = ContentScale.Crop,
            placeholderContent = {
                CollectionArtworkFallbackContent(title, fallback, Modifier.fillMaxSize(), resolvedShape)
            },
        )
    } else {
        CollectionArtworkFallbackContent(title, fallback, modifier, resolvedShape)
    }
}

@Composable
private fun CollectionArtworkFallbackContent(
    title: String,
    fallback: CollectionArtworkFallback,
    modifier: Modifier,
    shape: Shape,
) {
    when (fallback) {
        CollectionArtworkFallback.Artist -> ArtistAvatarPlaceholder(
            title = title,
            modifier = modifier,
            fontSize = 58.sp,
        )
        CollectionArtworkFallback.Favorites -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.Favorites, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.Collection -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.Collection, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.Initial -> InitialArtworkPlaceholder(
            text = title,
            accent = FnColors.Coral,
            modifier = modifier,
            shape = shape,
        )
    }
}

@Composable
private fun DetailBackButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        modifier = modifier.size(46.dp).semantics { contentDescription = "返回" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.08f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Surface,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text("‹", fontSize = 36.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailTabButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Button(
        onClick = onClick,
        modifier = modifier.height(42.dp).semantics { this.selected = selected },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.04f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) FnColors.Coral.copy(alpha = 0.22f) else Color.Transparent,
            contentColor = if (selected) FnColors.Coral else FnColors.Muted,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(horizontal = 19.dp, vertical = 0.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Box(Modifier.width(5.dp).height(5.dp).background(FnGradients.Primary, CircleShape))
                Spacer(Modifier.width(7.dp))
            }
            Text(label, fontSize = 15.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

/** 碟号分组：0 表示没有碟号标签，统一进「＃」组。 */
private fun discGroupOf(track: Track): Int = if (track.discNo > 0) track.discNo else 0

/** 曲目下标 → LazyColumn 项下标（碟号分组时每组前置一个分组标题）。 */
internal fun lazyIndexForTrackIndex(index: Int, tracks: List<Track>, discGrouped: Boolean): Int {
    if (!discGrouped) return index
    if (index <= 0) return if (tracks.isEmpty()) 0 else 1
    var headers = 0
    var previous: Int? = null
    val last = index.coerceAtMost(tracks.lastIndex)
    for (i in 0..last) {
        val disc = discGroupOf(tracks[i])
        if (previous == null || disc != previous) headers += 1
        previous = disc
    }
    return index + headers
}

/** 碟号分组标题：CD1、CD2…；没有碟号的组显示「＃」。 */
@Composable
private fun DetailDiscHeader(disc: Int) {
    Box(
        Modifier.fillMaxWidth().height(36.dp).padding(horizontal = 15.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = if (disc > 0) "CD$disc" else "＃",
            color = FnColors.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DetailTrackColumnHeader() {
    Row(
        Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("#", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(54.dp))
        Text("歌曲", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text("歌手", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(220.dp))
        Text("时长", color = FnColors.Muted, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.width(70.dp))
    }
}

@Composable
private fun DetailTrackRow(
    index: Int,
    track: Track,
    enabled: Boolean,
    nowPlaying: Boolean = false,
    modifier: Modifier = Modifier,
    /** 碟内曲目号（专辑按碟分组时传入）；为空时退回列表序号。 */
    numberLabel: Int? = null,
    onClick: () -> Unit,
) {
    val displayNumber = numberLabel ?: (index + 1)
    val shape = RoundedCornerShape(10.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .semantics {
                contentDescription = "$displayNumber. ${track.title} ${track.artistName.orEmpty()}"
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        colors = ButtonDefaults.colors(
            containerColor = if (nowPlaying) Color.White.copy(alpha = 0.05f) else Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
            disabledContainerColor = if (nowPlaying) Color.White.copy(alpha = 0.05f) else Color.Transparent,
            disabledContentColor = FnColors.Muted.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 0.dp),
    ) {
        val contentColor = LocalContentColor.current
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (nowPlaying) "▶" else displayNumber.toString().padStart(2, '0'),
                color = if (nowPlaying) FnColors.Coral else contentColor.copy(alpha = 0.66f),
                fontSize = 13.sp,
                fontWeight = if (nowPlaying) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.width(54.dp),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(track.title, color = if (nowPlaying) FnColors.Coral else contentColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                track.albumName?.takeIf(String::isNotBlank)?.let {
                    Text(it, color = contentColor.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(
                track.artistName.orEmpty(),
                color = contentColor.copy(alpha = 0.72f),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(220.dp),
            )
            Text(
                if (track.isCue) "需兼容" else formatDuration(track.durationMs ?: 0),
                color = contentColor.copy(alpha = 0.72f),
                fontSize = 14.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.width(70.dp),
            )
        }
    }
}

internal data class ExactTrackQueueWindow(
    val items: List<Track>,
    val segments: List<QueuePageSegment>,
)

internal fun exactTrackQueueWindow(
    pages: List<Page<Track>>,
    selectedIndex: Int,
    maxSize: Int = MAX_ACTIVE_QUEUE_ITEMS,
): ExactTrackQueueWindow? {
    val first = pages.firstOrNull() ?: return null
    if (first.pageSize <= 0 || maxSize < first.pageSize) return null
    val rawWindowSize = maxSize / first.pageSize * first.pageSize
    if (pages.withIndex().any { (index, page) ->
            page.page != first.page + index ||
                page.pageSize != first.pageSize ||
                page.total != first.total ||
                page.sort != first.sort ||
                page.items.size > page.pageSize
        }
    ) return null

    val allItems = pages.flatMap(Page<Track>::items)
    val selected = allItems.getOrNull(selectedIndex)?.takeIf(::isTrackPlayable) ?: return null
    val bounded = boundedQueueWindow(
        items = allItems,
        selectedIndex = selectedIndex,
        maxSize = rawWindowSize,
        pageSize = first.pageSize,
    )
    val windowStart = bounded.startIndex
    val windowEnd = windowStart + bounded.items.size
    var loadedOffset = 0
    val retainedPages = buildList {
        pages.forEach { page ->
            val pageStart = loadedOffset
            val pageEnd = pageStart + page.items.size
            loadedOffset = pageEnd
            if (pageEnd <= windowStart || pageStart >= windowEnd) return@forEach
            if (pageStart < windowStart || pageEnd > windowEnd) return null
            add(page)
        }
    }
    if (retainedPages.flatMap(Page<Track>::items) != bounded.items) return null
    val playableIds = bounded.items.filter(::isTrackPlayable).map { it.guid.value }
    if (playableIds.distinct().size != playableIds.size) return null

    val segments = retainedPages.map { page ->
        val sourceStartIndex = (page.page - 1) * page.pageSize
        QueuePageSegment(
            page = page.page,
            rawRowCount = page.items.size,
            playableItems = page.items.mapIndexedNotNull { index, track ->
                track.takeIf(::isTrackPlayable)?.let {
                    QueuePageItem(it.guid.value, sourceStartIndex + index)
                }
            },
            sort = page.sort,
            knownTotal = page.total,
            pageSize = page.pageSize,
            sourceStartIndex = sourceStartIndex,
        )
    }
    if (segments.flatMap(QueuePageSegment::mediaIds) != playableIds) return null
    if (selected.guid.value !in playableIds) return null
    return ExactTrackQueueWindow(items = bounded.items, segments = segments)
}

private fun isTrackPlayable(track: Track): Boolean =
    !track.isCue && (track.accessStatus == null || track.accessStatus == 0)

@Composable
private fun PlaylistTile(
    title: String,
    subtitle: String,
    coverId: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    featureArtwork: HomeArtworkKind? = null,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(8.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 193.dp, height = 142.dp),
        shape = ButtonDefaults.shape(
            shape = cardShape,
            focusedShape = cardShape,
            pressedShape = cardShape,
            disabledShape = cardShape,
            focusedDisabledShape = cardShape,
        ),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = Color(0xFF1B201F),
            contentColor = FnColors.Text,
            focusedContainerColor = Color(0xFF303634),
            focusedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            PlaylistTileArtwork(
                title = title,
                coverId = coverId,
                accent = accent,
                modifier = Modifier.fillMaxWidth().height(108.dp),
                featureArtwork = featureArtwork,
            )
            Row(
                Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 9.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    maxLines = if (subtitle.isBlank()) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = FnColors.Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PlaylistTileArtwork(
    title: String,
    coverId: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    featureArtwork: HomeArtworkKind? = null,
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RectangleShape
    if (featureArtwork != null) {
        HomeFeatureArtwork(featureArtwork, modifier)
    } else if (coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Grid,
            modifier = modifier,
            shape = shape,
            contentScale = ContentScale.Crop,
            placeholderContent = {
                InitialArtworkPlaceholder(title, accent, Modifier.fillMaxSize(), shape)
            },
        )
    } else {
        InitialArtworkPlaceholder(title, accent, modifier, shape)
    }
}

private enum class HomeArtworkKind { Roam, Favorites, Collection, PlaylistGrid, Folders }

@Composable
private fun HomeFeatureArtwork(kind: HomeArtworkKind, modifier: Modifier) {
    Canvas(modifier) {
        val shortEdge = minOf(size.width, size.height)
        fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(size.width * x, size.height * y)
        fun drawVinyl(center: androidx.compose.ui.geometry.Offset, radius: Float, label: Color) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38393D),
                        Color(0xFF0B0C0E),
                        Color(0xFF27282C),
                        Color(0xFF08090A),
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
            listOf(0.58f, 0.72f, 0.86f).forEach { scale ->
                drawCircle(
                    Color.White.copy(alpha = 0.08f),
                    radius * scale,
                    center,
                    style = Stroke(shortEdge * 0.006f),
                )
            }
            drawCircle(label, radius * 0.24f, center)
            drawCircle(Color(0xFFF8F2E7), radius * 0.055f, center)
        }

        when (kind) {
            HomeArtworkKind.Roam -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFEAE6DF), Color(0xFFC5CDCB)),
                        start = point(0.08f, 0f),
                        end = point(0.94f, 1f),
                    ),
                )
                drawVinyl(point(0.69f, 0.51f), shortEdge * 0.43f, FnColors.Warning)

                val sleeveEdge = size.height * 0.84f
                val sleeveTopLeft = point(0.12f, 0.08f)
                val sleeveSize = androidx.compose.ui.geometry.Size(sleeveEdge, sleeveEdge)
                val sleeveCorner = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.065f)
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.20f),
                    topLeft = sleeveTopLeft + androidx.compose.ui.geometry.Offset(shortEdge * 0.035f, shortEdge * 0.045f),
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFF4938),
                            FnColors.Coral,
                            Color(0xFFEC477E),
                            Color(0xFF7569D8),
                        ),
                        start = sleeveTopLeft,
                        end = sleeveTopLeft + androidx.compose.ui.geometry.Offset(sleeveEdge, sleeveEdge),
                    ),
                    topLeft = sleeveTopLeft,
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
                val orangeWave = Path().apply {
                    moveTo(sleeveTopLeft.x, sleeveTopLeft.y + sleeveEdge * 0.68f)
                    cubicTo(
                        sleeveTopLeft.x + sleeveEdge * 0.18f, sleeveTopLeft.y + sleeveEdge * 0.48f,
                        sleeveTopLeft.x + sleeveEdge * 0.32f, sleeveTopLeft.y + sleeveEdge * 0.56f,
                        sleeveTopLeft.x + sleeveEdge * 0.48f, sleeveTopLeft.y + sleeveEdge * 0.42f,
                    )
                    cubicTo(
                        sleeveTopLeft.x + sleeveEdge * 0.66f, sleeveTopLeft.y + sleeveEdge * 0.24f,
                        sleeveTopLeft.x + sleeveEdge * 0.78f, sleeveTopLeft.y + sleeveEdge * 0.24f,
                        sleeveTopLeft.x + sleeveEdge, sleeveTopLeft.y + sleeveEdge * 0.05f,
                    )
                    lineTo(sleeveTopLeft.x + sleeveEdge, sleeveTopLeft.y + sleeveEdge)
                    lineTo(sleeveTopLeft.x, sleeveTopLeft.y + sleeveEdge)
                    close()
                }
                drawPath(orangeWave, Color(0xFFFFA538).copy(alpha = 0.84f))
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        start = sleeveTopLeft,
                        end = sleeveTopLeft + androidx.compose.ui.geometry.Offset(sleeveEdge * 0.72f, sleeveEdge),
                    ),
                    topLeft = sleeveTopLeft,
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
            }

            HomeArtworkKind.Favorites -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFF304D),
                            Color(0xFFFF563F),
                            Color(0xFFFF9D37),
                            Color(0xFFFFD45A),
                        ),
                        start = point(0.08f, 0.06f),
                        end = point(0.94f, 0.92f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD91442).copy(alpha = 0.72f), Color.Transparent),
                        center = point(0.20f, 0.20f),
                        radius = shortEdge * 0.78f,
                    ),
                    radius = shortEdge * 0.78f,
                    center = point(0.20f, 0.20f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFDA70).copy(alpha = 0.65f), Color.Transparent),
                        center = point(0.89f, 0.89f),
                        radius = shortEdge * 0.62f,
                    ),
                    radius = shortEdge * 0.62f,
                    center = point(0.89f, 0.89f),
                )
                val heartSize = androidx.compose.ui.geometry.Size(shortEdge * 0.56f, shortEdge * 0.56f)
                val heartOrigin = androidx.compose.ui.geometry.Offset(
                    (size.width - heartSize.width) / 2f,
                    (size.height - heartSize.height) / 2f - shortEdge * 0.015f,
                )
                withTransform({ translate(heartOrigin.x + shortEdge * 0.035f, heartOrigin.y + shortEdge * 0.055f) }) {
                    drawPath(heartPath(heartSize), Color(0xFF9E1731).copy(alpha = 0.18f))
                }
                withTransform({ translate(heartOrigin.x, heartOrigin.y) }) {
                    drawPath(heartPath(heartSize), Color(0xFFFFDDD8).copy(alpha = 0.78f))
                }
            }

            HomeArtworkKind.Collection -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF124A3A), Color(0xFF267A60), FnColors.Teal),
                        start = point(0f, 0.10f),
                        end = point(1f, 0.90f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFB4ECD7).copy(alpha = 0.30f), Color.Transparent),
                        center = point(0.88f, 0.12f),
                        radius = shortEdge * 0.72f,
                    ),
                    radius = shortEdge * 0.72f,
                    center = point(0.88f, 0.12f),
                )
                val discCenter = point(0.70f, 0.50f)
                drawCircle(Color.Black.copy(alpha = 0.18f), shortEdge * 0.36f, discCenter + point(0.015f, 0.035f))
                drawVinyl(discCenter, shortEdge * 0.35f, FnColors.Coral)

                val coverEdge = size.height * 0.70f
                val corner = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.045f)
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = point(0.16f, 0.20f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = Color(0xFFE7C95D),
                    topLeft = point(0.12f, 0.13f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFF4EFE5), Color(0xFFD5E0DB)),
                        start = point(0.19f, 0.17f),
                        end = point(0.53f, 0.84f),
                    ),
                    topLeft = point(0.19f, 0.17f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnColors.Coral,
                    topLeft = point(0.24f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.23f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = Color(0xFF202528),
                    topLeft = point(0.35f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.14f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnColors.Teal,
                    topLeft = point(0.43f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.09f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
            }

            HomeArtworkKind.PlaylistGrid -> {
                drawRect(Color(0xFF171C1F))
                val borderInset = shortEdge * 0.012f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.13f),
                    topLeft = androidx.compose.ui.geometry.Offset(borderInset, borderInset),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - borderInset * 2f,
                        size.height - borderInset * 2f,
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.07f),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                        ),
                    ),
                )
                val cellSize = shortEdge * 0.15f
                val gap = shortEdge * 0.055f
                val gridWidth = cellSize * 2f + gap
                val gridHeight = cellSize * 2f + gap
                val gridOrigin = androidx.compose.ui.geometry.Offset(
                    (size.width - gridWidth) / 2f,
                    (size.height - gridHeight) / 2f,
                )
                repeat(2) { row ->
                    repeat(2) { column ->
                        drawRoundRect(
                            color = Color(0xFF858B8E),
                            topLeft = androidx.compose.ui.geometry.Offset(
                                gridOrigin.x + column * (cellSize + gap),
                                gridOrigin.y + row * (cellSize + gap),
                            ),
                            size = androidx.compose.ui.geometry.Size(cellSize, cellSize),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.035f),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            HomeArtworkKind.Folders -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF16354E), Color(0xFF1D4A6E), Color(0xFF12405F)),
                        start = point(0f, 0.05f),
                        end = point(1f, 0.95f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8FD6FF).copy(alpha = 0.25f), Color.Transparent),
                        center = point(0.85f, 0.15f),
                        radius = shortEdge * 0.80f,
                    ),
                    radius = shortEdge * 0.80f,
                    center = point(0.85f, 0.15f),
                )
                val folderEdge = size.height * 0.66f
                val folderLeft = (size.width - folderEdge * 1.18f) / 2f
                val folderTop = size.height * 0.17f
                val folderBack = androidx.compose.ui.geometry.Rect(
                    folderLeft,
                    folderTop,
                    folderLeft + folderEdge * 1.18f,
                    folderTop + folderEdge,
                )
                val corner = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.055f)
                // 文件夹背面阴影
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.20f),
                    topLeft = androidx.compose.ui.geometry.Offset(folderLeft + shortEdge * 0.03f, folderTop + shortEdge * 0.05f),
                    size = androidx.compose.ui.geometry.Size(folderBack.width, folderBack.height),
                    cornerRadius = corner,
                )
                // 文件夹主卡
                drawRoundRect(
                    color = Color(0xFF2A5C82),
                    topLeft = androidx.compose.ui.geometry.Offset(folderLeft, folderTop),
                    size = androidx.compose.ui.geometry.Size(folderBack.width, folderBack.height),
                    cornerRadius = corner,
                )
                // 文件夹标签（背面凸出）
                drawRoundRect(
                    color = Color(0xFF1D4A6E),
                    topLeft = androidx.compose.ui.geometry.Offset(folderLeft + folderEdge * 0.20f, folderTop - shortEdge * 0.045f),
                    size = androidx.compose.ui.geometry.Size(folderEdge * 0.42f, shortEdge * 0.09f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.02f),
                )
                // 文件夹正面的唱片碟片
                val discCenter = androidx.compose.ui.geometry.Offset(
                    folderLeft + folderBack.width * 0.52f,
                    folderTop + folderBack.height * 0.52f,
                )
                drawCircle(Color.Black.copy(alpha = 0.18f), folderEdge * 0.26f, discCenter + point(0.01f, 0.02f))
                drawVinyl(discCenter, folderEdge * 0.25f, FnColors.Coral)
                // 文件夹高光
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                        start = androidx.compose.ui.geometry.Offset(folderLeft, folderTop),
                        end = androidx.compose.ui.geometry.Offset(folderLeft + folderBack.width * 0.55f, folderTop + folderBack.height),
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(folderLeft, folderTop),
                    size = androidx.compose.ui.geometry.Size(folderBack.width, folderBack.height),
                    cornerRadius = corner,
                )
            }
        }
    }
}

@Composable
private fun ArtistLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RoundedCornerShape(8.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(width = 170.dp, height = 95.dp)
            .onFocusChanged { state ->
                if (state.isFocused && coverId != null) {
                    container.artworkBitmapCache.prefetch(coverId, CoverVariant.Grid)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (coverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(61.dp),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = { ArtistAvatarPlaceholder(title, Modifier.size(61.dp)) },
                )
            } else {
                ArtistAvatarPlaceholder(title, Modifier.size(61.dp))
            }
            Spacer(Modifier.width(10.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ArtistAvatarPlaceholder(
    title: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 23.sp,
) {
    Box(
        modifier.background(Color(0xFF2D4A46), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title.trim().take(1).ifBlank { "音" }.uppercase(),
            color = FnColors.Teal,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AlbumLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RoundedCornerShape(8.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(width = 165.dp, height = 95.dp)
            .onFocusChanged { state ->
                if (state.isFocused && coverId != null) {
                    container.artworkBitmapCache.prefetch(coverId, CoverVariant.Grid)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (coverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(73.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.fillMaxSize(), artworkShape)
                    },
                )
            } else {
                InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(73.dp), artworkShape)
            }
            Spacer(Modifier.width(9.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LockupLabels(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.Center) {
        Text(title, fontSize = 12.sp, lineHeight = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = FnColors.Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun lockupButtonColors() = ButtonDefaults.colors(
    containerColor = Color.Transparent,
    contentColor = FnColors.Text,
    focusedContainerColor = Color(0xFF303634),
    focusedContentColor = FnColors.Text,
    pressedContainerColor = Color(0xFF303634),
    pressedContentColor = FnColors.Text,
    disabledContainerColor = Color.Transparent,
)

@Composable
private fun lockupButtonBorder(shape: Shape) = ButtonDefaults.border(
    border = Border(BorderStroke(1.5.dp, Color.Transparent), shape = shape),
    focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
    pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
)

@Composable
private fun CatalogPager(
    currentPage: Int,
    totalPages: Int,
    canPrevious: Boolean,
    canNext: Boolean,
    previousFocus: FocusRequester,
    nextFocus: FocusRequester,
    upFocus: FocusRequester,
    onPagerFocused: (CatalogPagerTarget?) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatalogPageArrowButton(
            direction = CatalogPagerTarget.Previous,
            enabled = canPrevious,
            modifier = Modifier
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = if (canNext) nextFocus else FocusRequester.Cancel
                    up = upFocus
                }
                .focusRequester(previousFocus)
                .onFocusChanged { if (it.isFocused) onPagerFocused(CatalogPagerTarget.Previous) },
            onClick = onPrevious,
        )
        Row(
            modifier = Modifier.width(82.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(currentPage.toString(), color = FnColors.Muted, fontSize = 13.sp)
            Spacer(Modifier.width(6.dp))
            Text("/", color = FnColors.Muted, fontSize = 13.sp)
            Spacer(Modifier.width(6.dp))
            Text(totalPages.toString(), color = FnColors.Muted, fontSize = 13.sp)
        }
        CatalogPageArrowButton(
            direction = CatalogPagerTarget.Next,
            enabled = canNext,
            modifier = Modifier
                .focusProperties {
                    left = if (canPrevious) previousFocus else FocusRequester.Cancel
                    right = FocusRequester.Cancel
                    up = upFocus
                }
                .focusRequester(nextFocus)
                .onFocusChanged { if (it.isFocused) onPagerFocused(CatalogPagerTarget.Next) },
            onClick = onNext,
        )
    }
}

@Composable
private fun CatalogPageArrowButton(
    direction: CatalogPagerTarget,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(42.dp)
            .semantics {
                contentDescription = if (direction == CatalogPagerTarget.Previous) "上一页" else "下一页"
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.05f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.SurfaceAlt,
            contentColor = FnColors.Muted,
            focusedContainerColor = FnColors.Coral.copy(alpha = 0.09f),
            focusedContentColor = FnColors.Coral,
            pressedContainerColor = FnColors.Coral.copy(alpha = 0.14f),
            pressedContentColor = FnColors.Coral,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color(0xFF50575A),
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(1.5.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        val contentColor = LocalContentColor.current
        Canvas(Modifier.size(15.dp)) {
            val left = if (direction == CatalogPagerTarget.Previous) size.width * 0.66f else size.width * 0.34f
            val right = if (direction == CatalogPagerTarget.Previous) size.width * 0.34f else size.width * 0.66f
            drawLine(
                color = contentColor,
                start = androidx.compose.ui.geometry.Offset(left, size.height * 0.18f),
                end = androidx.compose.ui.geometry.Offset(right, size.height * 0.50f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = contentColor,
                start = androidx.compose.ui.geometry.Offset(right, size.height * 0.50f),
                end = androidx.compose.ui.geometry.Offset(left, size.height * 0.82f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun CatalogRetryButton(
    loading: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Button(
        enabled = !loading,
        onClick = onClick,
        modifier = modifier.size(width = 170.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Text(if (loading) "正在加载" else "重试", fontSize = 12.sp)
            Text("重新加载列表", color = FnColors.Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun RemoteArtwork(
    container: AuthenticatedAppDependencies,
    coverId: String,
    variant: CoverVariant,
    modifier: Modifier = Modifier,
    fallbackVariant: CoverVariant? = null,
    shape: Shape = RoundedCornerShape(8.dp),
    contentScale: ContentScale = ContentScale.Fit,
    placeholderContent: (@Composable () -> Unit)? = null,
) {
    val bitmap = rememberRemoteArtworkBitmap(container, coverId, variant, fallbackVariant)
    if (bitmap != null) {
        Image(bitmap.asImageBitmap(), null, modifier.clip(shape), contentScale = contentScale)
    } else {
        Box(modifier.background(FnColors.Surface, shape), contentAlignment = Alignment.Center) {
            if (placeholderContent != null) {
                placeholderContent()
            } else {
                InitialArtworkPlaceholder(
                    text = "",
                    accent = FnColors.Teal,
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                )
            }
        }
    }
}

@Composable
private fun rememberRemoteArtworkBitmap(
    container: AuthenticatedAppDependencies,
    coverId: String?,
    variant: CoverVariant,
    fallbackVariant: CoverVariant? = null,
): Bitmap? {
    val initialBitmap = remember(container, coverId, variant, fallbackVariant) {
        coverId?.let { id ->
            container.artworkBitmapCache.peek(id, variant)
                ?: fallbackVariant?.let { container.artworkBitmapCache.peek(id, it) }
        }
    }
    val bitmap by produceState(initialBitmap, container, coverId, variant, fallbackVariant) {
        value = coverId?.let { id ->
            container.artworkBitmapCache.getProgressively(
                coverId = id,
                variant = variant,
                fallbackVariant = fallbackVariant,
                onIntermediate = { value = it },
            )
        }
    }
    return if (coverId == null) null else bitmap
}

@Composable
private fun InlineError(error: AppError) {
    Text(appErrorMessage(error), color = FnColors.Coral, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
}

internal fun appErrorMessage(error: AppError): String = when (error) {
    AppError.NetworkUnavailable -> "NAS 暂时不可用"
    AppError.Empty -> "暂无内容"
    AppError.UnavailableTrack -> "歌曲不可访问"
    AppError.TranscodeUnavailable -> "兼容播放参数尚未确认"
    AppError.CollectionChanged -> "列表已更新，请返回后重新载入"
    else -> "加载失败，请重试"
}

internal fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1_000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchScreen(
    container: AuthenticatedAppDependencies,
    onPlayTrack: (Track) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<SearchResults?>(null) }
    var searching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<AppError?>(null) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val inputFocus = remember { FocusRequester() }
    val nowPlayingTrackFocus = remember { FocusRequester() }
    val resultListState = rememberLazyListState()
    var settleNowPlaying by remember { mutableStateOf(true) }
    val playbackState by container.playbackController.state.collectAsStateWithLifecycle()
    val currentGuid = playbackState.queueItems.firstOrNull { it.isCurrent }?.mediaId

    // 点歌：以当前搜索结果的全部歌曲构建完整播放队列（从点击曲目开始），保证播放页“下一首/上一首”有后续歌曲。
    fun playSearchTracks(tracks: List<Track>, clickedIndex: Int, target: Track) {
        val playable = tracks.filter(::isTrackPlayable)
        if (playable.isEmpty()) return
        val window = boundedQueueWindow(playable, clickedIndex.coerceIn(playable.indices))
        val queue = container.musicRepository.prepareQueue(window.items)
        val queueIndex = queue.indexOfFirst { it.track.guid.value == target.guid.value }
        if (queue.isEmpty() || queueIndex < 0) return
        settleNowPlaying = true
        scope.launch {
            runCatching {
                container.playbackController.playQueue(tracks = queue, startIndex = queueIndex, autoPlay = true)
            }.onSuccess { onPlayTrack(target) }
        }
    }

    // 从播放页返回（且当前正在播放的歌曲在当前搜索结果中）→ 滚动到该行并落焦点；
    // 主动搜索/浏览后（settleNowPlaying=false）不再抢焦点。
    LaunchedEffect(results, currentGuid) {
        val content = results
        if (content == null) return@LaunchedEffect
        if (settleNowPlaying && currentGuid != null) {
            val index = content.tracks.indexOfFirst { it.guid.value == currentGuid }
            if (index in 0 until 30) {
                yield()
                runCatching { resultListState.scrollToItem((1 + index).coerceAtLeast(0)) }
                yield()
                runCatching { nowPlayingTrackFocus.requestFocus() }
                settleNowPlaying = false
                return@LaunchedEffect
            }
        }
        settleNowPlaying = false
    }

    fun runSearch(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return
        searchJob?.cancel()
        searching = true
        searchError = null
        searchJob = scope.launch {
            runCatching { container.musicRepository.search(trimmed) }
                .onSuccess {
                    results = it
                    searching = false
                    settleNowPlaying = false
                    // 每次搜索后把诊断信息写入日志文件，可在 设置→崩溃日志 中查看“为什么没搜到”
                    CrashLogStore.appendEntry(
                        context,
                        container.musicRepository.lastSearchDiagnostics().orEmpty(),
                    )
                }
                .onFailure {
                    searchError = (it as? AppException)?.error ?: AppError.Unknown()
                    searching = false
                }
        }
    }

    BackHandler { onBack() }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 64.dp, vertical = 24.dp),
    ) {
        Text("搜索", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        SearchField(
            value = query,
            onValueChange = { query = it },
            onSubmit = { runSearch(query) },
            focusRequester = inputFocus,
            onFocusStateChange = {},
        )
        Spacer(Modifier.height(16.dp))
        when {
            searching -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在搜索…", color = FnColors.Muted, fontSize = 19.sp)
            }
            searchError != null -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    InlineError(searchError!!)
                    Spacer(Modifier.height(10.dp))
                    TvMaterialButton(onClick = { runSearch(query) }) {
                        Text("重试", fontSize = 17.sp)
                    }
                }
            }
            results != null && results!!.isEmpty -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("没有找到与“${query.trim()}”相关的内容", color = FnColors.Muted, fontSize = 19.sp)
            }
            results != null -> SearchResultsContent(
                results = results!!,
                currentGuid = currentGuid,
                nowPlayingTrackFocus = nowPlayingTrackFocus,
                listState = resultListState,
                onPlayTrack = ::playSearchTracks,
                onOpenPlaylist = onOpenPlaylist,
                onOpenArtist = onOpenArtist,
                onOpenAlbum = onOpenAlbum,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            else -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("搜索歌曲、歌手、歌单、专辑", color = FnColors.Muted, fontSize = 19.sp)
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { inputFocus.requestFocus() }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    focusRequester: FocusRequester,
    onFocusStateChange: (Boolean) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.isImeVisible
    val shape = RoundedCornerShape(14.dp)

    // 进入搜索页即弹出键盘，焦点由 SearchScreen 的 LaunchedEffect 请求到输入框上，
    // 用户无需再按一次确定键即可直接输入。
    LaunchedEffect(Unit) {
        delay(120)
        runCatching { keyboard?.show() }
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                onFocusStateChange(it.isFocused)
            }
            .onPreviewKeyEvent { event ->
                val key = event.key
                if (key == Key.Enter || key == Key.DirectionCenter) {
                    if (event.type == KeyEventType.KeyUp) {
                        if (imeVisible) {
                            // 键盘可见：按确定/回车 = 提交搜索并收起键盘
                            keyboard?.hide()
                            onSubmit()
                        } else {
                            // 键盘已收起但输入框仍持有焦点：按确定 = 重新弹出键盘继续编辑
                            runCatching { keyboard?.show() }
                        }
                    }
                    return@onPreviewKeyEvent true
                }
                false
            }
            .background(if (focused) FnColors.FocusFill else FnColors.SurfaceAlt, shape)
            .border(if (focused) 1.5.dp else 1.dp, if (focused) FnColors.Amber else Color.White.copy(alpha = 0.14f), shape)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        textStyle = TextStyle(fontSize = 19.sp, color = FnColors.Text),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboard?.hide()
            onSubmit()
        }),
        cursorBrush = SolidColor(FnColors.Coral),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text("输入关键词，搜索歌曲、歌手、歌单、专辑", color = FnColors.Muted, fontSize = 17.sp)
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun SearchResultsContent(
    results: SearchResults,
    currentGuid: String?,
    nowPlayingTrackFocus: FocusRequester,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onPlayTrack: (List<Track>, Int, Track) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 32.dp),
        modifier = modifier,
    ) {
        if (results.tracks.isNotEmpty()) {
            item { SearchSectionTitle("歌曲") }
            itemsIndexed(results.tracks.take(30), key = { _, track -> track.guid.value }) { index, track ->
                DetailTrackRow(
                    index = index,
                    track = track,
                    enabled = isTrackPlayable(track),
                    nowPlaying = track.guid.value == currentGuid,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .then(
                            if (track.guid.value == currentGuid) {
                                Modifier.focusRequester(nowPlayingTrackFocus)
                            } else {
                                Modifier
                            },
                        ),
                    onClick = { onPlayTrack(results.tracks, index, track) },
                )
            }
        }
        if (results.artists.isNotEmpty()) {
            item {
                SearchSectionTitle("歌手")
                Spacer(Modifier.height(6.dp))
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(2.dp)) {
                    items(results.artists.take(20), key = { it.guid.value }) { artist ->
                        ArtistLockup(artist.name, "${artist.trackCount ?: 0} 首歌曲", artist.coverId) {
                            onOpenArtist(artist)
                        }
                    }
                }
            }
        }
        if (results.playlists.isNotEmpty()) {
            item {
                SearchSectionTitle("歌单")
                Spacer(Modifier.height(6.dp))
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(2.dp)) {
                    items(results.playlists.take(20), key = { it.guid.value }) { playlist ->
                        PlaylistBandLockup(playlist.name, "${playlist.trackCount ?: 0} 首歌曲", playlist.coverId) {
                            onOpenPlaylist(playlist)
                        }
                    }
                }
            }
        }
        if (results.albums.isNotEmpty()) {
            item {
                SearchSectionTitle("专辑")
                Spacer(Modifier.height(6.dp))
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(2.dp)) {
                    items(results.albums.take(20), key = { it.guid.value }) { album ->
                        AlbumLockup(album.name, album.artistName.orEmpty(), album.coverId) {
                            onOpenAlbum(album)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionTitle(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(5.dp).height(5.dp).background(FnGradients.Primary, CircleShape))
        Spacer(Modifier.width(9.dp))
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.height(1.dp).width(32.dp).background(FnColors.Muted.copy(alpha = 0.4f), CircleShape))
    }
}
