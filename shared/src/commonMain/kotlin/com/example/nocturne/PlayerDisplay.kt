package com.example.nocturne

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.font.FontWeight
import com.example.nocturne.icons.Back
import com.example.nocturne.icons.Folder
import com.example.nocturne.icons.Home
import com.example.nocturne.icons.Icons
import com.example.nocturne.icons.Loop
import com.example.nocturne.icons.MusicIcon
import com.example.nocturne.icons.Next
import com.example.nocturne.icons.Settings
import com.example.nocturne.icons.Start
import com.example.nocturne.icons.Stop
import com.materialkolor.material3.DynamicMaterialTheme
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class PlayListItem(
    val index: Int,
    val name: String,
    val path: String
)

@Composable
expect fun MediaPlayer(url: String, modifier: Modifier)

@Composable
expect fun VideoPlayer(url: String, modifier: Modifier)

expect object PlayerController {
    var currentPositionMs: Long
    var durationMs: Long
    var progress: Float
    var isPlaying: Boolean
    var isEnded: Boolean
    var volume: Float
    var playbackSpeed: Float

    fun play()
    fun pause()
    fun stop()
    fun togglePlayPause()
    fun seekTo(positionMs: Long)
    fun seekToFraction(fraction: Float)
    fun formatTime(millis: Long): String
}


@Suppress("UnusedBoxWithConstraintsScope")
@Composable
fun PlayerScene(musicsUrl: String, backHome: () -> Unit = {}) {

    val hazeState = remember { HazeState() }
    val mediaFiles = rememberMusicMediaList(musicsUrl)
    val folderStorage = rememberFolderStorage()
    val scope = rememberCoroutineScope()

    // 保存された音量を初期ロード
    LaunchedEffect(Unit) {
        PlayerController.volume = folderStorage.getVolume()
    }

    // musics
    var isOpenMusics by remember { mutableStateOf(false) }
    var onMusicListHandle by remember { mutableStateOf(false) }
    var nowMusic by remember { mutableStateOf("") }
    var isLoop by remember { mutableStateOf(false) }

    var isDrag by remember { mutableStateOf(false) }
    var dragItem by remember { mutableStateOf<MediaItem?>(null) }
    var currentTouchY by remember { mutableFloatStateOf(0f) }

    val lazyListState = rememberLazyListState()
    var lazyColumnTopY by remember { mutableFloatStateOf(0f) }
    var lazyColumnHeight by remember { mutableFloatStateOf(0f) }


    //settings
    var openSettings by remember { mutableStateOf(false) }

    // ドラッグ中にリスト端に近づいた時の自動スクロール処理
    LaunchedEffect(isDrag, currentTouchY) {
        if (isDrag && lazyColumnHeight > 0f) {
            val topThreshold = lazyColumnTopY + 120f
            val bottomThreshold = lazyColumnTopY + lazyColumnHeight - 120f

            while (isDrag) {
                if (currentTouchY < topThreshold) {
                    val speed = ((topThreshold - currentTouchY) * 0.3f).coerceAtLeast(10f)
                    lazyListState.scrollBy(-speed)
                } else if (currentTouchY > bottomThreshold) {
                    val speed = ((currentTouchY - bottomThreshold) * 0.3f).coerceAtLeast(10f)
                    lazyListState.scrollBy(speed)
                } else {
                    break
                }
                delay(16)
            }
        }
    }

    var musicPlayList by remember {
        mutableStateOf(listOf<PlayListItem>())
    }

    // mediaFilesが更新（マージ含む）された時にJSONを自動保存
    LaunchedEffect(mediaFiles) {
        mediaFiles?.let { profile ->
            saveProfileToPath(musicsUrl, profile)
        }
    }

    // 再生完了時の処理 (ループおよびプレイリストの次の曲へ送り)
    LaunchedEffect(PlayerController.isEnded) {
        if (PlayerController.isEnded) {
            if (isLoop) {
                PlayerController.seekTo(0L)
                PlayerController.play()
            } else {
                val currentList = musicPlayList.toList()
                val allFiles = mediaFiles?.allFiles ?: emptyList()

                if (currentList.isNotEmpty()) {
                    val currentIndex = currentList.indexOfFirst { it.path == nowMusic }
                    val nextItem = if (currentIndex != -1) {
                        // 現在再生中の曲がプレイリストに残っている場合：次の曲へ
                        val nextIndex = (currentIndex + 1) % currentList.size
                        currentList[nextIndex]
                    } else {
                        // 再生中の曲のチェックが外されていた場合：
                        // 全ファイルリスト内の元の絶対インデックス(位置)を調べる
                        val deletedOriginalIndex = allFiles.indexOfFirst { it.path == nowMusic }
                        if (deletedOriginalIndex != -1) {
                            // 元の位置よりも後ろにある最初のチェック済み曲を探す
                            currentList.firstOrNull { it.index > deletedOriginalIndex }
                                ?: currentList.first()
                        } else {
                            currentList.first()
                        }
                    }
                    nowMusic = nextItem.path
                }
            }
        }
    }

    // pointer
    var pointer: DpOffset by remember { mutableStateOf(DpOffset.Zero) }
    var tap by remember { mutableStateOf(false) }

    // テーマ
    DynamicMaterialTheme(
        seedColor = getSeedColor(), isDark = isSystemInDarkTheme(), animate = false
    ) {
        // メインの箱
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .pointerInput(
                    Unit
                ) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        tap = true

                        val startY = down.position.y
                        val startX = down.position.x

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.first()

                            pointer = DpOffset(
                                x = (change.position.x - startX).toDp(),
                                y = (change.position.y - startY).toDp()
                            )

                            if (!change.pressed) {
                                pointer = DpOffset(
                                    x = 0.dp, y = 0.dp
                                )
                                tap = false

                                val deltaY = (change.position.y - startY).toDp()
                                val deltaX = (change.position.x - startX).toDp()

                                if (deltaY > 50.dp) {
                                    isOpenMusics = true
                                }
                                if (deltaY < (-50).dp && onMusicListHandle) {
                                    isOpenMusics = false
                                }

                                if (deltaY < (-50).dp && onMusicListHandle) {
                                    openSettings = false
                                }

                                onMusicListHandle = false
                                break
                            }
                        }
                    }
                })
        {

            // 画面全体
            Column(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .hazeSource(state = hazeState)
            )
            {


                // メディア再生
                Box(
                    Modifier.fillMaxWidth().fillMaxHeight(0.67f)
                        .background(MaterialTheme.colorScheme.background)
                )
                {
                    val firstFile = remember(mediaFiles) {
                        mediaFiles?.allFiles?.firstOrNull()
                    }

                    MediaPlayer(
                        url = nowMusic, modifier = Modifier.fillMaxSize()
                    )

                }

                // 操作盤
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)
                )
                {
                    // シークバー
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp).fillMaxWidth()
                    ) {
                        Text(
                            text = PlayerController.formatTime(PlayerController.currentPositionMs),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(50.dp)
                        )

                        Slider(
                            modifier = Modifier.fillMaxWidth(0.85f).padding(5.dp, 0.dp),
                            value = PlayerController.progress,
                            onValueChange = { PlayerController.seekToFraction(it) },
                            thumb = {
                                Box(
                                    modifier = Modifier.offset(y = 1.dp).size(12.dp).background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    )
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    modifier = Modifier.height(5.dp),
                                    sliderState = sliderState,
                                    thumbTrackGapSize = 0.dp,
                                    trackInsideCornerSize = 0.dp,
                                    drawStopIndicator = null
                                )
                            })

                        Text(
                            text = PlayerController.formatTime(PlayerController.durationMs),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(50.dp)
                        )
                    }

                    // 音量
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp).fillMaxWidth()
                    ) {
                        Text(
                            text = "音量",
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(50.dp)
                        )

                        Slider(
                            modifier = Modifier.weight(1f).padding(horizontal = 5.dp),
                            value = (PlayerController.volume * 100).roundToInt().div(100f),
                            onValueChange = {
                                val newVol = (it * 100).roundToInt().div(100f)
                                PlayerController.volume = newVol
                                folderStorage.saveVolume(newVol)
                            },
                            thumb = {
                                Box(
                                    modifier = Modifier.offset(y = 1.dp).size(12.dp).background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    )
                                )
                            },
                            track = { sliderState ->
                                SliderDefaults.Track(
                                    modifier = Modifier.height(5.dp),
                                    sliderState = sliderState,
                                    thumbTrackGapSize = 0.dp,
                                    trackInsideCornerSize = 0.dp,
                                    drawStopIndicator = null
                                )
                            })

                        Text(
                            text = "${(PlayerController.volume * 100).toInt()}%",
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(50.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {


                        //前に戻る
                        Button(
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,

                                ),
                            modifier = Modifier.padding(23.dp).fillMaxHeight().aspectRatio(1f),
                            contentPadding = PaddingValues(0.dp),
                            onClick = {
                                if (musicPlayList.isNotEmpty()) {
                                    val currentIndex =
                                        musicPlayList.indexOfFirst { it.path == nowMusic }
                                    val prevIndex = if (currentIndex > 0) {
                                        currentIndex - 1
                                    } else {
                                        musicPlayList.size - 1
                                    }
                                    nowMusic = musicPlayList[prevIndex].path
                                }
                            }) {
                            Icon(
                                imageVector = Icons.Back,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface,

                                )
                        }

                        //start stop
                        Button(
                            onClick = {
                                if (PlayerController.isPlaying) {
                                    PlayerController.pause()
                                } else {
                                    PlayerController.play()
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.padding(23.dp).fillMaxHeight().aspectRatio(1f),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        ) {
                            Icon(
                                imageVector = if (PlayerController.isPlaying) Icons.Stop else Icons.Start,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        //次
                        Button(
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,

                                ),
                            modifier = Modifier.padding(23.dp).fillMaxHeight().aspectRatio(1f),
                            contentPadding = PaddingValues(0.dp),
                            onClick = {
                                if (musicPlayList.isNotEmpty()) {
                                    val currentIndex =
                                        musicPlayList.indexOfFirst { it.path == nowMusic }
                                    val nextIndex = if (currentIndex != -1) {
                                        (currentIndex + 1) % musicPlayList.size
                                    } else {
                                        0
                                    }
                                    nowMusic = musicPlayList[nextIndex].path
                                }
                            }) {
                            Icon(
                                imageVector = Icons.Next,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface,

                                )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {


                        //loop
                        Button(
                            onClick = {
                                if (isLoop) {
                                    isLoop = false
                                } else {
                                    isLoop = true
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(55.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLoop) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainer

                            )
                        ) {
                            Icon(
                                imageVector = Icons.Loop,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                tint = if (isLoop) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        //settings
                        Button(
                            onClick = {
                                openSettings = !openSettings
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(55.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Settings,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )

                        }

                        //home
                        Button(
                            onClick = {
                                scope.launch {
                                    mediaFiles?.let { profile ->
                                        saveProfileToPath(musicsUrl, profile)
                                    }
                                    PlayerController.stop()
                                    backHome()
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(55.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Home,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )

                        }
                    }
                }

            }

            // 音楽リスト
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            )
            {
                val targetY =
                    if (isOpenMusics) if (onMusicListHandle) pointer.y else 0.dp else -(maxHeight * 0.726f) + pointer.y
                val offsetY by animateDpAsState(
                    targetValue = targetY, animationSpec = if (tap) {
                        spring(stiffness = Spring.StiffnessHigh)
                    } else {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    }

                )

                var sheetTopY by remember { mutableFloatStateOf(0f) }

                Column(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(0.726f)
                        .offset(y = if (offsetY < 0.dp) offsetY else 0.dp)
                        .clip(RoundedCornerShape(bottomEnd = 26.dp, bottomStart = 26.dp))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeDefaults.style(
                                backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                                tint = HazeTint(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f)),
                                blurRadius = 8.dp
                            )
                        )
                        .background(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f))
                        .onGloballyPositioned { sheetTopY = it.positionInWindow().y }
                        .pointerInput(isDrag) {
                            if (isDrag) {
                                awaitPointerEventScope {
                                    while (isDrag) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull()
                                        if (change != null) {
                                            currentTouchY = sheetTopY + change.position.y
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .onGloballyPositioned { coordinates ->
                                lazyColumnTopY = coordinates.positionInWindow().y
                                lazyColumnHeight = coordinates.size.height.toFloat()
                            }
                            .border(
                                3.dp, MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f), RectangleShape
                            )
                    ) {

                        item {

                            mediaFiles?.let {
                                CreateList(
                                    it,
                                    onItemCheckedChange = { _, item, isChecked ->
                                        item.isCheck = isChecked
                                        val allFiles = mediaFiles.allFiles
                                        val absoluteIndex =
                                            allFiles.indexOfFirst { file -> file.path == item.path }

                                        if (isChecked) {
                                            val newItem = PlayListItem(
                                                index = if (absoluteIndex != -1) absoluteIndex else 0,
                                                name = item.name,
                                                path = item.path
                                            )
                                            if (musicPlayList.none { playItem -> playItem.path == item.path }) {
                                                musicPlayList =
                                                    (musicPlayList + newItem).sortedBy { playItem -> playItem.index }
                                            }
                                        } else {
                                            musicPlayList =
                                                musicPlayList.filterNot { playItem -> playItem.path == item.path }
                                        }

                                        println(musicPlayList)
                                    },
                                    ChengeMusic = { url -> nowMusic = url },
                                    MusicList = { it -> isOpenMusics = it },
                                    onItemTouchYChanged = { y ->
                                        currentTouchY = y
                                    },
                                    onFileLongClick = { item ->
                                        isDrag = true
                                        dragItem = item
                                        println(isDrag)
                                        println(dragItem?.name)
                                    },
                                    onFileLongClickEnd = { item ->
                                        isDrag = false
                                        println(isDrag)
                                        println(dragItem?.name)
                                        dragItem = null
                                    },
                                    onDirectoryLongClick = { item ->
                                        isDrag = true
                                        dragItem = item
                                        println(isDrag)
                                        println(dragItem?.name)
                                    },
                                    onDirectoryLongClickEnd = { item ->
                                        isDrag = false
                                        println(isDrag)
                                        println(dragItem?.name)
                                        dragItem = null
                                    }
                                )
                            }
                        }


                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                            .background(color = MaterialTheme.colorScheme.surfaceVariant)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown()
                                    onMusicListHandle = true
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val primaryColor = MaterialTheme.colorScheme.primary

                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            drawLine(
                                color = primaryColor,
                                start = Offset(size.width / 2 - 30.dp.toPx(), size.height / 2),
                                end = Offset(size.width / 2 + 30.dp.toPx(), size.height / 2),
                                strokeWidth = 8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            var settingPointerX by remember { mutableStateOf(0.dp) }
            var settingTap by remember { mutableStateOf(false) }

            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val targetX = if (openSettings) {
                    if (settingTap) settingPointerX.coerceAtLeast(0.dp) else 0.dp
                } else {
                    maxWidth
                }

                val offsetX by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = if (settingTap) {
                        spring(stiffness = Spring.StiffnessHigh)
                    } else {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    }
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = if (offsetX > 0.dp) offsetX else 0.dp)
                        .clip(RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeDefaults.style(
                                backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                tint = HazeTint(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)),
                                blurRadius = 18.dp
                            )
                        )
                        .background(color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                down.consume()
                                settingTap = true
                                val startX = down.position.x

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    change.consume()

                                    val deltaX = (change.position.x - startX).toDp()
                                    settingPointerX = deltaX

                                    if (!change.pressed) {
                                        settingPointerX = 0.dp
                                        settingTap = false

                                        // 右側へスワイプ（+50.dp）したら閉じる
                                        if (deltaX > 50.dp) {
                                            openSettings = false
                                        }
                                        break
                                    }
                                }
                            }
                        }

                ) {

                    Spacer(modifier = Modifier.height(50.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { openSettings = false },
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Folder,
                                contentDescription = "閉じる",
                                modifier = Modifier.size(22.dp).rotate(90f)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(top = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                }
            }


        }
    }
}

//音楽のリストの作成
@Composable
fun CreateList(
    mediaList: MusicMediaList,
    onItemCheckedChange: (currentIndex: Int, item: MediaItem, isChecked: Boolean) -> Unit,
    ChengeMusic: (String) -> Unit,
    MusicList: (Boolean) -> Unit,
    onItemTouchYChanged: ((Float) -> Unit)? = null,
    onFileClick: ((MediaItem) -> Unit)? = null,
    onFileLongClick: ((MediaItem) -> Unit)? = null,
    onFileLongClickEnd: ((MediaItem) -> Unit)? = null,
    onDirectoryClick: ((MediaItem) -> Unit)? = null,
    onDirectoryLongClick: ((MediaItem) -> Unit)? = null,
    onDirectoryLongClickEnd: ((MediaItem) -> Unit)? = null
) {
    val item = mediaList.items
    var fileCounter = 0

    @Composable
    fun read(itemList: List<MediaItem>) {
        itemList.forEach { itemNode ->
            val currentItem by rememberUpdatedState(itemNode)

            if (currentItem.isFile) {
                val currentIndex = fileCounter++
                var isLongPressingFile by remember { mutableStateOf(false) }
                val interactionSource = remember { MutableInteractionSource() }

                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    var isHovered by remember { mutableStateOf(false) }
                    var itemTopY by remember { mutableFloatStateOf(0f) }

                    Row(
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .onGloballyPositioned { itemTopY = it.positionInWindow().y }
                            .indication(
                                interactionSource,
                                ripple(color = MaterialTheme.colorScheme.primary)
                            ).pointerInput(currentItem.path) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        onItemTouchYChanged?.invoke(itemTopY + offset.y)
                                        val press = PressInteraction.Press(offset)
                                        interactionSource.emit(press)
                                        try {
                                            val released = tryAwaitRelease()
                                            if (released) {
                                                interactionSource.emit(
                                                    PressInteraction.Release(
                                                        press
                                                    )
                                                )
                                                if (isLongPressingFile) {
                                                    isLongPressingFile = false
                                                    onFileLongClickEnd?.invoke(currentItem)
                                                }
                                            } else {
                                                interactionSource.emit(
                                                    PressInteraction.Cancel(
                                                        press
                                                    )
                                                )
                                                isLongPressingFile = false
                                            }
                                        } catch (_: Exception) {
                                            interactionSource.emit(PressInteraction.Cancel(press))
                                            isLongPressingFile = false
                                        }
                                    },
                                    onTap = { _ ->
                                        ChengeMusic(currentItem.path)
                                        MusicList(false)
                                        onFileClick?.invoke(currentItem)
                                    },
                                    onLongPress = { _ ->
                                        isLongPressingFile = true
                                        onFileLongClick?.invoke(currentItem)
                                    },

                                    )
                            }
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()

                                        when (event.type) {
                                            PointerEventType.Enter -> isHovered = true
                                            PointerEventType.Exit -> isHovered = false
                                        }
                                    }
                                }
                            }.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Icon(
                            imageVector = Icons.MusicIcon,
                            contentDescription = null,
                            modifier = Modifier.padding(3.dp).fillMaxHeight(),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentItem.name,
                            color = MaterialTheme.colorScheme.onBackground,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        )
                        Checkbox(
                            checked = currentItem.isCheck,
                            onCheckedChange = { isChecked ->
                                onItemCheckedChange(currentIndex, currentItem, isChecked)
                            },
                            enabled = true
                        )

                    }
                }

            }

            if (currentItem.isDirectory) {
                var isLongPressingDirectory by remember { mutableStateOf(false) }
                val interactionSource = remember { MutableInteractionSource() }
                var dirItemTopY by remember { mutableFloatStateOf(0f) }

                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .onGloballyPositioned { dirItemTopY = it.positionInWindow().y }
                            .indication(
                                interactionSource,
                                ripple(color = MaterialTheme.colorScheme.primary)
                            )
                            .pointerInput(currentItem.path) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        onItemTouchYChanged?.invoke(dirItemTopY + offset.y)
                                        val press = PressInteraction.Press(offset)
                                        interactionSource.emit(press)
                                        try {
                                            val released = tryAwaitRelease()
                                            if (released) {
                                                interactionSource.emit(
                                                    PressInteraction.Release(
                                                        press
                                                    )
                                                )
                                                if (isLongPressingDirectory) {
                                                    isLongPressingDirectory = false
                                                    onDirectoryLongClickEnd?.invoke(currentItem)
                                                }
                                            } else {
                                                interactionSource.emit(
                                                    PressInteraction.Cancel(
                                                        press
                                                    )
                                                )
                                                isLongPressingDirectory = false
                                            }
                                        } catch (_: Exception) {
                                            interactionSource.emit(PressInteraction.Cancel(press))
                                            isLongPressingDirectory = false
                                        }
                                    },
                                    onTap = { _ ->
                                        currentItem.isOpen = !currentItem.isOpen
                                        onDirectoryClick?.invoke(currentItem)
                                    },
                                    onLongPress = { _ ->
                                        isLongPressingDirectory = true
                                        onDirectoryLongClick?.invoke(currentItem)
                                    }
                                )
                            }.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        val rotation by animateFloatAsState(
                            targetValue = if (currentItem.isOpen) 0f else -90f,
                            animationSpec = tween(
                                durationMillis = 300,
                                easing = FastOutSlowInEasing
                            ),
                            label = "iconRotation"
                        )

                        Icon(
                            imageVector = Icons.Folder,
                            contentDescription = null,
                            modifier = Modifier.rotate(rotation).padding(3.dp).fillMaxHeight(),
                            tint = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = currentItem.name,
                            color = MaterialTheme.colorScheme.onBackground,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }

                AnimatedVisibility(
                    visible = currentItem.isOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val lineColor = MaterialTheme.colorScheme.onPrimary

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val lineX = 14.dp.toPx()
                                drawLine(
                                    color = lineColor,
                                    start = Offset(lineX, 0f),
                                    end = Offset(lineX, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                            .padding(start = 28.dp)
                    ) {
                        read(currentItem.items)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        read(item)
    }


}
