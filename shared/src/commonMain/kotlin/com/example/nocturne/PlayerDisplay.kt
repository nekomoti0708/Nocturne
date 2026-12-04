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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.nocturne.icons.Back
import com.example.nocturne.icons.Eq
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


fun getNextSong(
    currentMusic: String,
    playlist: List<PlayListItem>,
    allFiles: List<MediaItem>
): String? {
    if (playlist.isEmpty()) return null
    val currentIndex = playlist.indexOfFirst { it.path == currentMusic }
    if (currentIndex != -1) {
        val nextIndex = (currentIndex + 1) % playlist.size
        return playlist[nextIndex].path
    }
    val originalIndex = allFiles.indexOfFirst { it.path == currentMusic }
    if (originalIndex != -1) {
        val nextItem = playlist.firstOrNull { it.index > originalIndex }
            ?: playlist.first()
        return nextItem.path
    }
    return playlist.first().path
}

fun getPrevSong(
    currentMusic: String,
    playlist: List<PlayListItem>,
    allFiles: List<MediaItem>
): String? {
    if (playlist.isEmpty()) return null
    val currentIndex = playlist.indexOfFirst { it.path == currentMusic }
    if (currentIndex > 0) {
        return playlist[currentIndex - 1].path
    } else if (currentIndex == 0) {
        return playlist.last().path
    }
    val originalIndex = allFiles.indexOfFirst { it.path == currentMusic }
    if (originalIndex != -1) {
        val prevItem = playlist.lastOrNull { it.index < originalIndex }
            ?: playlist.last()
        return prevItem.path
    }
    return playlist.last().path
}

@Composable
fun PlayerScene(musicsUrl: String, backHome: () -> Unit = {}) {

    val mediaFiles = rememberMusicMediaList(musicsUrl)
    val folderStorage = rememberFolderStorage()
    val scope = rememberCoroutineScope()

    // 保存された音量を初期読み込み
    LaunchedEffect(Unit) {
        PlayerController.volume = folderStorage.getVolume()
    }

    // musics
    var isOpenMusics by remember { mutableStateOf(false) }
    var onMusicListHandle by remember { mutableStateOf(false) }
    var nowMusic by remember { mutableStateOf("") }
    var isLoop by remember { mutableStateOf(false) }

    var musicPlayList by remember {
        mutableStateOf(listOf<PlayListItem>())
    }

    // 初回（mediaFilesが取得できた時）のデータ反映および保存処理
    LaunchedEffect(mediaFiles) {
        mediaFiles?.let { profile ->
            saveProfileToPath(musicsUrl, profile)

            val allFiles = profile.allFiles
            val checkedFiles = allFiles.filter { it.isCheck }

            musicPlayList = checkedFiles.mapIndexed { idx, file ->
                val absIndex = allFiles.indexOfFirst { f -> f.path == file.path }
                PlayListItem(
                    index = if (absIndex != -1) absIndex else idx,
                    name = file.name,
                    path = file.path
                )
            }.sortedBy { it.index }
        }
    }

    // 再生完了時の処理 (ループおよびプレイリストの次の曲へ送り)
    LaunchedEffect(PlayerController.isEnded) {
        if (PlayerController.isEnded) {
            if (isLoop) {
                PlayerController.seekTo(0L)
                PlayerController.play()
            } else if (musicPlayList.isNotEmpty()) {
                val allFiles = mediaFiles?.allFiles ?: emptyList()
                val nextSong = getNextSong(nowMusic, musicPlayList, allFiles)
                if (nextSong != null) {
                    nowMusic = nextSong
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

                                if (deltaY > 50.dp) {
                                    isOpenMusics = true
                                }
                                if (deltaY < (-50).dp && onMusicListHandle) {
                                    isOpenMusics = false
                                }

                                onMusicListHandle = false
                                break
                            }
                        }
                    }
                }) {
            // 画面全体
            Column(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            ) {
                // メディア再生
                Box(
                    Modifier.fillMaxWidth().fillMaxHeight(0.67f)
                        .background(MaterialTheme.colorScheme.background)
                ) {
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
                ) {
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
                                val allFiles = mediaFiles?.allFiles ?: emptyList()
                                val prevSong = getPrevSong(nowMusic, musicPlayList, allFiles)
                                if (prevSong != null) {
                                    nowMusic = prevSong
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
                                if (nowMusic.isEmpty() && musicPlayList.isNotEmpty()) {
                                    nowMusic = musicPlayList.first().path
                                } else if (PlayerController.isPlaying) {
                                    PlayerController.pause()
                                } else {

                                    if(PlayerController.isEnded){
                                        PlayerController.seekTo(0L)
                                    }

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
                                val allFiles = mediaFiles?.allFiles ?: emptyList()
                                val nextSong = getNextSong(nowMusic, musicPlayList, allFiles)
                                if (nextSong != null) {
                                    nowMusic = nextSong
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

                        //Audio
                        Button(
                            onClick = {

                            },
                            shape = CircleShape,
                            modifier = Modifier.size(55.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Eq,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        //Settings
                        Button(
                            onClick = {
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
                                        println(profile)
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
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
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

                Column(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(0.726f)
                        .offset(y = if (offsetY < 0.dp) offsetY else 0.dp)
                        .clip(RoundedCornerShape(bottomEnd = 26.dp, bottomStart = 26.dp))
                        .background(color = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().weight(1f)
                            .background(color = MaterialTheme.colorScheme.background).border(
                                3.dp, MaterialTheme.colorScheme.surfaceContainer, RectangleShape
                            )
                    ) {

                        item {

                            mediaFiles?.let {
                                CreateList(
                                    it,
                                    onItemCheckedChange = { _, item, isChecked ->
                                        item.isCheck = isChecked
                                        val allFiles = mediaFiles.allFiles
                                        val checkedFiles = allFiles.filter { it.isCheck }

                                        musicPlayList = checkedFiles.mapIndexed { idx, file ->
                                            val absIndex = allFiles.indexOfFirst { f -> f.path == file.path }
                                            PlayListItem(
                                                index = if (absIndex != -1) absIndex else idx,
                                                name = file.name,
                                                path = file.path
                                            )
                                        }.sortedBy { it.index }
                                    },
                                    ChengeMusic = { url -> nowMusic = url },
                                    MusicList = { it -> isOpenMusics = it }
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
        }
    }
}


@Composable
fun CreateList(
    mediaList: MusicMediaList,
    onItemCheckedChange: (currentIndex: Int, item: MediaItem, isChecked: Boolean) -> Unit,
    ChengeMusic: (String) -> Unit,
    MusicList: (Boolean) -> Unit
) {
    val displayItems by produceState(initialValue = mediaList.items, key1 = mediaList) {
        value = withContext(Dispatchers.Default) {
            mediaList.items
        }
    }
    var fileCounter = 0

    @Composable
    fun read(itemList: List<MediaItem>) {
        itemList.forEach { it ->

            if (it.isFile) {
                val currentIndex = fileCounter++

                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp)

                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(3.dp).background(color = if (it.isCheck)  MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.background)
                            .clip(RoundedCornerShape(2.dp)).clickable(
                                interactionSource = remember { MutableInteractionSource() },

                                indication = ripple(color = MaterialTheme.colorScheme.primary)
                            ) {
                                ChengeMusic(it.path)
                                MusicList(false)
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
                            text = it.name,
                            color = MaterialTheme.colorScheme.onBackground,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        )
                        Checkbox(
                            checked = it.isCheck,
                            onCheckedChange = { isChecked ->
                                onItemCheckedChange(currentIndex, it, isChecked)
                            },
                            enabled = true
                        )

                    }
                }

            }

            if (it.isDirectory) {
                println(it.isOpen)
                Row(
                    modifier = Modifier.fillMaxWidth().height(50.dp)

                ) {

                    Row(
                        modifier = Modifier.fillMaxSize().padding(3.dp)
                            .clip(RoundedCornerShape(2.dp)).clickable(
                                interactionSource = remember { MutableInteractionSource() },

                                indication = ripple(color = MaterialTheme.colorScheme.primary)
                            ) {

                                it.isOpen = !it.isOpen

                            }.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        val rotation by animateFloatAsState(
                            targetValue = if (it.isOpen) 0f else -90f,
                            animationSpec = tween(
                                durationMillis = 300,
                                easing = FastOutSlowInEasing
                            ),
                            label = "iconRotation"
                        )

                        Icon(
                            imageVector = Icons.Folder,
                            contentDescription = null,
                            modifier = Modifier.rotate(rotation).padding(8.dp).fillMaxHeight(),
                            tint = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = it.name,
                            color = MaterialTheme.colorScheme.onBackground,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }

                }
                AnimatedVisibility(
                    visible = it.isOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val color = MaterialTheme.colorScheme.onPrimary

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val x = 20.dp.toPx()
                                val verticalInset = 0.dp.toPx()

                                drawLine(
                                    color = color,
                                    start = Offset(x, verticalInset),
                                    end = Offset(x, size.height - verticalInset),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                            .padding(start = 30.dp)
                    ) {
                        read(it.items)
                    }

                }
            }
        }


    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 55.dp)
    ) {
        read(displayItems)
    }
}


