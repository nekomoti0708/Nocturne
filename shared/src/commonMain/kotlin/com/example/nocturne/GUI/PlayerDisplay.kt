package com.example.nocturne.GUI

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.nocturne.GUI.components.CreateList
import com.example.nocturne.GUI.components.CustomSlider
import com.example.nocturne.GUI.components.DownloadingMediaButton
import com.example.nocturne.GUI.components.DownloadingMediaCard
import com.example.nocturne.GUI.components.SarchMediaFiles
import com.example.nocturne.GUI.components.SettingDivider
import com.example.nocturne.GUI.components.SettingRow
import com.example.nocturne.GUI.components.SettingSectionHeader
import com.example.nocturne.GUI.components.rememberDownloadState
import com.example.nocturne.GUI.icons.Back
import com.example.nocturne.GUI.icons.Eq
import com.example.nocturne.GUI.icons.Folder
import com.example.nocturne.GUI.icons.Home
import com.example.nocturne.GUI.icons.Icons
import com.example.nocturne.GUI.icons.Loop
import com.example.nocturne.GUI.icons.Moon
import com.example.nocturne.GUI.icons.Next
import com.example.nocturne.GUI.icons.Search
import com.example.nocturne.GUI.icons.Settings
import com.example.nocturne.GUI.icons.Start
import com.example.nocturne.GUI.icons.Stop
import com.example.nocturne.MediaItem
import com.example.nocturne.MediaPlayer
import com.example.nocturne.MusicMediaList
import com.example.nocturne.PlayerController
import com.example.nocturne.displayNameFromUri
import com.example.nocturne.mergeMediaList
import com.example.nocturne.models.PlayListItem
import com.example.nocturne.rememberDataStorage
import com.example.nocturne.rememberMusicMediaList
import com.example.nocturne.rememberSettingState
import com.example.nocturne.saveProfileToPath
import com.example.nocturne.scanDirectory
import com.materialkolor.material3.DynamicMaterialTheme
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private fun Color.toHex(): String {
    val a = (alpha * 255).roundToInt().coerceIn(0, 255)
    val r = (red * 255).roundToInt().coerceIn(0, 255)
    val g = (green * 255).roundToInt().coerceIn(0, 255)
    val b = (blue * 255).roundToInt().coerceIn(0, 255)

    fun Int.toTwoHexDigits(): String {
        val s = this.toString(16).uppercase()
        return if (s.length < 2) "0$s" else s
    }

    return if (a == 255) {
        "#${r.toTwoHexDigits()}${g.toTwoHexDigits()}${b.toTwoHexDigits()}"
    } else {
        "#${a.toTwoHexDigits()}${r.toTwoHexDigits()}${g.toTwoHexDigits()}${b.toTwoHexDigits()}"
    }
}

private fun parseHexColor(hex: String): Color? {
    val clean = hex.removePrefix("#").trim()
    return try {
        when (clean.length) {
            6 -> {
                val rgb = clean.toLong(16)
                Color(0xFF000000 or rgb)
            }

            8 -> {
                val argb = clean.toLong(16)
                Color(argb)
            }

            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun PlayerScene(musicsUrl: String, backHome: () -> Unit = {}) {

    // --- 1. 共通・基盤 State ---
    val scope = rememberCoroutineScope()
    val hazeState = remember { HazeState() }
    val dataStorage = rememberDataStorage()
    val downloadState = rememberDownloadState()
    var refreshTrigger by remember { mutableIntStateOf(0) }
    val mediaFiles = rememberMusicMediaList(musicsUrl, refreshTrigger)

    // --- 2. 設定・テーマ State ---
    var seedColor by rememberSettingState("seed_color", Color(0xFF6750A4))
    var volume by rememberSettingState("saved_volume", 1.0f)
    var speed by rememberSettingState("saved_speed", 1.0f)
    var isLoop by rememberSettingState("saved_loop", false)
    var isDark by rememberSettingState("dark_theme", isSystemInDarkTheme())
    val colorText = rememberTextFieldState(initialText = seedColor.toHex())

    // EQ設定の自動保存・復元 State
    var savedEqEnabled by rememberSettingState("saved_eq_enabled", false)
    var savedEqPreset by rememberSettingState("saved_eq_preset", (-1).toShort())
    var savedEqBass by rememberSettingState("saved_eq_bass", 0f)
    var savedEqMid by rememberSettingState("saved_eq_mid", 0f)
    var savedEqTreble by rememberSettingState("saved_eq_treble", 0f)

    // --- 3. 音楽再生・プレイリスト State ---
    var nowMusic by remember { mutableStateOf("") }
    var isOpenMusics by remember { mutableStateOf(false) }
    var onMusicListHandle by remember { mutableStateOf(false) }
    var musicPlayList by remember { mutableStateOf(listOf<PlayListItem>()) }
    val allFiles = remember(mediaFiles) { mediaFiles?.allFiles ?: emptyList() }

    // 検索・リストスクロール・ドラッグ
    var isSarchMode by remember { mutableStateOf(false) }
    val SarchText = rememberTextFieldState()
    val lazyListState = rememberLazyListState()
    var lazyColumnTopY by remember { mutableFloatStateOf(0f) }
    var lazyColumnHeight by remember { mutableFloatStateOf(0f) }
    var isDrag by remember { mutableStateOf(false) }
    var dragItem by remember { mutableStateOf<MediaItem?>(null) }
    var currentTouchY by remember { mutableFloatStateOf(0f) }

    // --- 4. モード・オーバーレイ表示 State ---
    var isOpenSettings by remember { mutableStateOf(false) }
    var isShowSleepMode by remember { mutableStateOf(false) }
    var isShowDownloading by remember { mutableStateOf(false) }
    var isOpenEq by remember { mutableStateOf(false) }

    // スリープタイマー
    var sleepTimerText by remember { mutableStateOf("30") }
    var isSleepTimerRunning by remember { mutableStateOf(false) }
    var sleepTimerRemainingSeconds by remember { mutableIntStateOf(0) }

    // --- 5. ヘルパー関数 ---

    // 有効なプレイリスト（チェック項目がある場合はそれら、全解除されている場合は全ファイル）を取得
    fun getEffectiveList(): List<PlayListItem> {
        return if (musicPlayList.isNotEmpty()) {
            musicPlayList
        } else {
            allFiles.mapIndexed { index, file ->
                PlayListItem(index = index, name = file.name, path = file.path)
            }
        }
    }

    // 次の曲のパスを取得（途中でチェック解除された場合のリカバリー含む）
    fun getNextTrackPath(): String {
        val list = getEffectiveList()
        if (list.isEmpty()) return ""

        val currentIndex = list.indexOfFirst { it.path == nowMusic }
        return if (currentIndex != -1) {
            val nextIndex = (currentIndex + 1) % list.size
            list[nextIndex].path
        } else {
            val deletedOriginalIndex = allFiles.indexOfFirst { it.path == nowMusic }
            if (deletedOriginalIndex != -1) {
                val nextItem = list.firstOrNull { it.index > deletedOriginalIndex } ?: list.first()
                nextItem.path
            } else {
                list.first().path
            }
        }
    }

    // 前の曲のパスを取得（途中でチェック解除された場合のリカバリー含む）
    fun getPrevTrackPath(): String {
        val list = getEffectiveList()
        if (list.isEmpty()) return ""

        val currentIndex = list.indexOfFirst { it.path == nowMusic }
        return if (currentIndex > 0) {
            list[currentIndex - 1].path
        } else if (currentIndex == 0) {
            list.last().path
        } else {
            val deletedOriginalIndex = allFiles.indexOfFirst { it.path == nowMusic }
            if (deletedOriginalIndex != -1) {
                val prevItem = list.lastOrNull { it.index < deletedOriginalIndex } ?: list.last()
                prevItem.path
            } else {
                list.last().path
            }
        }
    }

    // --- 6. Side Effects (LaunchedEffect 処理群) ---

    // テーマ・シードカラー入力の同期
    LaunchedEffect(colorText.text) {
        val parsed = parseHexColor(colorText.text.toString())
        if (parsed != null && parsed != seedColor) {
            seedColor = parsed
        }
    }

    LaunchedEffect(seedColor) {
        val currentParsed = parseHexColor(colorText.text.toString())
        if (currentParsed != seedColor) {
            colorText.edit {
                replace(0, length, seedColor.toHex())
            }
        }
    }

    // 音量・再生速度の反映
    LaunchedEffect(volume, speed) {
        PlayerController.volume = volume
        PlayerController.playbackSpeed = speed
    }

    // EQ設定の自動復元
    LaunchedEffect(PlayerController.numberOfBands) {
        if (PlayerController.numberOfBands > 0) {
            PlayerController.setEqualizerEnabled(savedEqEnabled)
            if (savedEqPreset >= 0) {
                PlayerController.usePreset(savedEqPreset)
            } else {
                PlayerController.bassLevel = savedEqBass
                PlayerController.midLevel = savedEqMid
                PlayerController.trebleLevel = savedEqTreble
            }
        }
    }

    // スリープタイマーカウントダウン
    LaunchedEffect(isSleepTimerRunning, sleepTimerRemainingSeconds) {
        if (isSleepTimerRunning) {
            if (sleepTimerRemainingSeconds > 0) {
                delay(1000L)
                sleepTimerRemainingSeconds -= 1
            } else {
                PlayerController.pause()
                isSleepTimerRunning = false
            }
        }
    }

    // ドラッグ中の自動スクロール処理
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

    // mediaFilesが更新された時にJSONを自動保存および初期選択・プレイリストを同期
    LaunchedEffect(mediaFiles) {
        mediaFiles?.let { profile ->
            saveProfileToPath(musicsUrl, profile)

            val currentAllFiles = profile.allFiles
            if (currentAllFiles.isNotEmpty()) {
                val checkedItems = currentAllFiles.mapIndexedNotNull { index, item ->
                    if (item.isCheck) PlayListItem(
                        index = index,
                        name = item.name,
                        path = item.path
                    ) else null
                }
                musicPlayList = checkedItems
            }
        }
    }

    // 再生完了時の処理
    LaunchedEffect(PlayerController.isEnded) {
        if (PlayerController.isEnded) {
            if (isLoop) {
                PlayerController.seekTo(0L)
                PlayerController.play()
            } else {
                if (musicPlayList.isNotEmpty()) {
                    val nextPath = getNextTrackPath()
                    if (nextPath.isNotEmpty()) {
                        nowMusic = nextPath
                    } else {
                        PlayerController.pause()
                    }
                } else {
                    PlayerController.pause()
                }
            }
        }
    }

    // pointer
    var pointer: DpOffset by remember { mutableStateOf(DpOffset.Zero) }
    var tap by remember { mutableStateOf(false) }
    var eventLessTap by remember { mutableStateOf(false) }

    // テーマ
    DynamicMaterialTheme(
        seedColor = seedColor, isDark = isDark, animate = false
    ) {
        // メインの箱
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .pointerInput(
                    Unit
                ) {

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        eventLessTap = true


                        if(!down.isConsumed){
                            tap = true


                            isShowSleepMode = false
                            isShowDownloading = false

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
                                    val deltaY = (change.position.y - startY).toDp()
                                    val deltaX = (change.position.x - startX).toDp()

                                    if (deltaY > 50.dp) {
                                        isOpenMusics = true
                                    }
                                    if (deltaY < (-50).dp && onMusicListHandle) {
                                        isOpenMusics = false
                                    }

                                    if (isOpenSettings && deltaX > 50.dp) {
                                        isOpenSettings = false
                                    }

                                    if (isOpenEq && deltaX > 50.dp) {
                                        isOpenEq = false
                                    }

                                    pointer = DpOffset(
                                        x = 0.dp, y = 0.dp
                                    )
                                    tap = false
                                    onMusicListHandle = false
                                    break
                                }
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

                    // 再生中の曲名
                    Text(
                        text = displayNameFromUri(nowMusic).ifEmpty { "再生していません" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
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

                        CustomSlider(
                            value = PlayerController.progress,
                            onValueChange = { PlayerController.seekToFraction(it) },
                            modifier = Modifier.fillMaxWidth(0.85f).padding(horizontal = 5.dp)
                        )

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

                        CustomSlider(
                            value = (PlayerController.volume * 100).roundToInt().div(100f),
                            onValueChange = {
                                val newVol = (it * 100).roundToInt().div(100f)
                                PlayerController.volume = newVol
                                dataStorage.saveVolume(newVol)
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 5.dp)
                        )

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
                                val prevPath = getPrevTrackPath()
                                if (prevPath.isNotEmpty()) {
                                    nowMusic = prevPath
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
                                    if (PlayerController.isEnded || PlayerController.progress >= 0.99f || (PlayerController.durationMs > 0 && PlayerController.currentPositionMs >= PlayerController.durationMs - 500)) {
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
                                val nextPath = getNextTrackPath()
                                if (nextPath.isNotEmpty()) {
                                    nowMusic = nextPath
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
                                isOpenSettings = !isOpenSettings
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

                        //eq
                        Button(
                            onClick = {
                                isOpenEq = !isOpenEq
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

            //上部ボタン
            Box(modifier = Modifier.fillMaxSize())
            {

                //スリープモード
                Column(
                    horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxSize()
                )
                {
                    FilledTonalIconButton(
                        modifier = Modifier
                            .padding(12.dp)
                            .padding(top = 35.dp)
                            .size(40.dp),
                        onClick = {
                            isShowSleepMode = !isShowSleepMode
                            isShowDownloading = false
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Moon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (isShowSleepMode) {

                        Column(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .width(220.dp)
                                .clip(
                                    shape = RoundedCornerShape(16.dp))
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = 0.95f
                                    )
                                )
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(14.dp)

                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {},

                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "スリープタイマー",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (isSleepTimerRunning) {
                                val min = sleepTimerRemainingSeconds / 60
                                val sec = sleepTimerRemainingSeconds % 60
                                val formattedTime = "${min}:${sec.toString().padStart(2, '0')}"

                                Text(
                                    text = "残り $formattedTime",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Button(
                                    onClick = {
                                        isSleepTimerRunning = false
                                        sleepTimerRemainingSeconds = 0
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Stop")
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextField(
                                        value = sleepTimerText,
                                        onValueChange = { input ->
                                            sleepTimerText = input.filter { it.isDigit() }
                                        },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        suffix = { Text("分") }
                                    )

                                    Button(
                                        onClick = {
                                            val minutes = sleepTimerText.toIntOrNull() ?: 0
                                            if (minutes > 0) {
                                                sleepTimerRemainingSeconds = minutes * 60
                                                isSleepTimerRunning = true
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Start")
                                    }
                                }
                            }
                        }
                    }
                }

                //ダウンロード
                Column(
                    horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxSize()
                )
                {
                    DownloadingMediaButton(
                        onClick = {
                            isShowDownloading = !isShowDownloading
                            isShowSleepMode = false
                        }
                    )

                    if (isShowDownloading) {
                        DownloadingMediaCard(
                            path = musicsUrl,
                            mediaFiles = mediaFiles,
                            downloadState = downloadState,
                            onDownloadComplete = {
                                scope.launch(Dispatchers.IO) {
                                    try {
                                        val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                                        mediaFiles?.let { profile ->
                                            val mergedProfile =
                                                mergeMediaList(profile, scannedProfile)
                                            saveProfileToPath(musicsUrl, mergedProfile)
                                        }
                                    } catch (_: Exception) {
                                    }
                                    withContext(Dispatchers.Main) {
                                        refreshTrigger++
                                    }
                                }
                            }
                        )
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
                        .hazeEffect(
                            state = hazeState,
                            style = HazeDefaults.style(
                                backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                                tint = HazeTint(
                                    MaterialTheme.colorScheme.surfaceContainer.copy(
                                        alpha = 0.7f
                                    )
                                ),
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
                    Spacer(
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    )
                    if (isSarchMode) {
                        val focusRequester = remember { FocusRequester() }

                        //フォーカスを要求
                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }


                        TextField(
                            state = SarchText,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            placeholder = { Text(text = "検索...") },
                            suffix = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (SarchText.text.toString() == "") {
                                                isSarchMode = false
                                            } else {
                                                SarchText.clearText()
                                            }
                                        }
                                ) {
                                    Text(text = "✕")
                                }
                            }
                        )
                    }
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .onGloballyPositioned { coordinates ->
                                lazyColumnTopY = coordinates.positionInWindow().y
                                lazyColumnHeight = coordinates.size.height.toFloat()
                            }
                    ) {

                        item {

                            mediaFiles?.let {

                                var mediaList: MusicMediaList = it
                                if (isSarchMode) {


                                    mediaList =
                                        SarchMediaFiles(mediaFiles, SarchText.text.toString())

                                }

                                CreateList(
                                    mediaList,
                                    nowMusic,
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

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize().clip(
                                    shape = RoundedCornerShape(
                                        bottomStart = 20.dp,
                                        bottomEnd = 20.dp
                                    )
                                )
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
                                    start = Offset(
                                        size.width / 2 - 30.dp.toPx(),
                                        size.height / 2
                                    ),
                                    end = Offset(
                                        size.width / 2 + 30.dp.toPx(),
                                        size.height / 2
                                    ),
                                    strokeWidth = 8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // 検索
                        Row(
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(end = 8.dp)
                        ) {
                            FilledTonalIconButton(
                                modifier = Modifier.size(40.dp),
                                onClick = { isSarchMode = !isSarchMode },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }


            //setting
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            )
            {
                val targetX = if (isOpenSettings) {
                    if (tap) pointer.x.coerceAtLeast(0.dp) else 0.dp
                } else {
                    maxWidth
                }

                val offsetX by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = if (tap) {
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
                                tint = HazeTint(
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = 0.7f
                                    )
                                ),
                                blurRadius = 18.dp
                            )
                        )
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                alpha = 0.6f
                            )
                        )

                )
                {

                    Spacer(modifier = Modifier.height(50.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { isOpenSettings = false },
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


                    // 設定のUIたち
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 24.dp)
                    ) {
                        item {
                            SettingSectionHeader(title = "オーディオ & 再生")
                        }

                        item {
                            SettingRow(
                                title = "音量",
                                subtitle = "${(volume * 100).toInt()}%",
                                onReset = {
                                    volume = 1f
                                }
                            ) {
                                CustomSlider(
                                    value = (volume * 100).roundToInt().div(100f),
                                    onValueChange = {
                                        volume = (it * 100).roundToInt().div(100f)
                                    },
                                    modifier = Modifier.width(140.dp)
                                )
                            }
                        }

                        item { SettingDivider() }

                        item {
                            SettingRow(
                                title = "再生速度",
                                subtitle = "${(speed * 100).toInt() / 100f}x",
                                onReset = {
                                    speed = 1f
                                }
                            ) {
                                CustomSlider(
                                    value = speed,
                                    onValueChange = {
                                        speed = (it * 100).roundToInt().div(100f)
                                    },
                                    valueRange = 0.5f..2.0f,
                                    modifier = Modifier.width(140.dp)
                                )
                            }
                        }

                        item { SettingDivider() }

                        item {
                            SettingSectionHeader(title = "再生モード")
                        }

                        item {
                            SettingRow(
                                title = "1曲リピート",
                                subtitle = if (isLoop) "有効" else "無効"
                            ) {
                                Button(
                                    onClick = {
                                        isLoop = !isLoop
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isLoop) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (isLoop) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(if (isLoop) "ON" else "OFF")
                                }
                            }
                        }

                        item { SettingDivider() }

                        item { SettingSectionHeader(title = "UI") }

                        item {
                            SettingRow(
                                title = "色味",
                                subtitle = "シードカラー",
                                onReset = {
                                    seedColor = Color(0xFF6750A4)
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(seedColor)
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline,
                                                CircleShape
                                            )
                                    )

                                    TextField(
                                        state = colorText,
                                        modifier = Modifier.width(130.dp),
                                        lineLimits = TextFieldLineLimits.SingleLine
                                    )
                                }
                            }
                        }

                        item {
                            SettingRow(
                                title = "Dark",
                                subtitle = if (isDark) "Dark" else "Light"
                            ) {
                                Button(
                                    onClick = {
                                        isDark = !isDark
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (isDark) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(if (isDark) "Dark" else "Light")
                                }
                            }
                        }

                    }


                }
            }


            //audioEqualizer
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            )
            {
                val targetX = if (isOpenEq) {
                    if (tap) pointer.x.coerceAtLeast(0.dp) else 0.dp
                } else {
                    maxWidth
                }

                val offsetX by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = if (tap) {
                        spring(stiffness = Spring.StiffnessHigh)
                    } else {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    }
                )

                Surface(
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = if (offsetX > 0.dp) offsetX else 0.dp)
                        .clip(RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeDefaults.style(
                                backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                tint = HazeTint(
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                        alpha = 0.7f
                                    )
                                ),
                                blurRadius = 18.dp
                            )
                        )

                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                alpha = 0.6f
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 24.dp)
                    ) {
                        Spacer(modifier = Modifier.height(50.dp))

                        // ヘッダー (閉じるボタン, タイトル, ON/OFF切り替え)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { isOpenEq = false },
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
                                text = "Equalizer",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    val nextState = !PlayerController.isEqEnabled
                                    savedEqEnabled = nextState
                                    PlayerController.setEqualizerEnabled(nextState)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (PlayerController.isEqEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (PlayerController.isEqEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text(if (PlayerController.isEqEnabled) "ON" else "OFF")
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // 1. プリセット選択
                            if (PlayerController.presetNames.isNotEmpty()) {
                                item {
                                    SettingSectionHeader(title = "プリセット")
                                    var isPresetMenuExpanded by remember { mutableStateOf(false) }
                                    val currentPresetName = if (PlayerController.currentPreset in PlayerController.presetNames.indices) {
                                        PlayerController.presetNames[PlayerController.currentPreset.toInt()]
                                    } else "カスタム"

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                                .clickable { isPresetMenuExpanded = !isPresetMenuExpanded }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = currentPresetName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (isPresetMenuExpanded) "▲" else "▼",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = isPresetMenuExpanded,
                                            onDismissRequest = { isPresetMenuExpanded = false },
                                            modifier = Modifier.width(260.dp)
                                        ) {
                                            PlayerController.presetNames.forEachIndexed { idx, preset ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = preset,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = if (idx.toShort() == PlayerController.currentPreset) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    onClick = {
                                                        val presetIdx = idx.toShort()
                                                        savedEqPreset = presetIdx
                                                        PlayerController.usePreset(presetIdx)
                                                        savedEqBass = PlayerController.bassLevel
                                                        savedEqMid = PlayerController.midLevel
                                                        savedEqTreble = PlayerController.trebleLevel
                                                        isPresetMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    SettingDivider()
                                }
                            }

                            // 2. シンプル 3バンド音質調整 (低音, 中音, 高音)
                            item {
                                SettingSectionHeader(title = "イコライザー (音質)")
                            }

                            // 低音 (Bass)
                            item {
                                SettingRow(
                                    title = "低音 (Bass)",
                                    subtitle = "${if (PlayerController.bassLevel > 0) "+" else ""}${PlayerController.bassLevel.toInt()} dB",
                                    onReset = {
                                        PlayerController.bassLevel = 0f
                                        savedEqBass = 0f
                                        savedEqPreset = (-1).toShort()
                                    }
                                ) {
                                    CustomSlider(
                                        value = PlayerController.bassLevel,
                                        onValueChange = { newDb ->
                                            PlayerController.bassLevel = newDb
                                            savedEqBass = newDb
                                            savedEqPreset = (-1).toShort()
                                        },
                                        valueRange = -15f..15f,
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }

                            item { SettingDivider() }

                            // 中音 (Mid)
                            item {
                                SettingRow(
                                    title = "中音 (Mid)",
                                    subtitle = "${if (PlayerController.midLevel > 0) "+" else ""}${PlayerController.midLevel.toInt()} dB",
                                    onReset = {
                                        PlayerController.midLevel = 0f
                                        savedEqMid = 0f
                                        savedEqPreset = (-1).toShort()
                                    }
                                ) {
                                    CustomSlider(
                                        value = PlayerController.midLevel,
                                        onValueChange = { newDb ->
                                            PlayerController.midLevel = newDb
                                            savedEqMid = newDb
                                            savedEqPreset = (-1).toShort()
                                        },
                                        valueRange = -15f..15f,
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }

                            item { SettingDivider() }

                            // 高音 (Treble)
                            item {
                                SettingRow(
                                    title = "高音 (Treble)",
                                    subtitle = "${if (PlayerController.trebleLevel > 0) "+" else ""}${PlayerController.trebleLevel.toInt()} dB",
                                    onReset = {
                                        PlayerController.trebleLevel = 0f
                                        savedEqTreble = 0f
                                        savedEqPreset = (-1).toShort()
                                    }
                                ) {
                                    CustomSlider(
                                        value = PlayerController.trebleLevel,
                                        onValueChange = { newDb ->
                                            PlayerController.trebleLevel = newDb
                                            savedEqTreble = newDb
                                            savedEqPreset = (-1).toShort()
                                        },
                                        valueRange = -15f..15f,
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }

                            item { SettingDivider() }

                            // 3. サウンドエフェクト (バスブースト & サラウンド)
                            item {
                                SettingSectionHeader(title = "サウンドエフェクト")
                            }

                            item {
                                var bassVal by remember { mutableFloatStateOf(0f) }
                                SettingRow(
                                    title = "バスブースト",
                                    subtitle = "${(bassVal * 100).toInt()}%",
                                    onReset = {
                                        bassVal = 0f
                                        PlayerController.setBassBoostStrength(0)
                                    }
                                ) {
                                    CustomSlider(
                                        value = bassVal,
                                        onValueChange = {
                                            bassVal = it
                                            PlayerController.setBassBoostStrength((it * 1000).toInt().toShort())
                                        },
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }

                            item { SettingDivider() }

                            item {
                                var virtualVal by remember { mutableFloatStateOf(0f) }
                                SettingRow(
                                    title = "サラウンド (Virtualizer)",
                                    subtitle = "${(virtualVal * 100).toInt()}%",
                                    onReset = {
                                        virtualVal = 0f
                                        PlayerController.setVirtualizerStrength(0)
                                    }
                                ) {
                                    CustomSlider(
                                        value = virtualVal,
                                        onValueChange = {
                                            virtualVal = it
                                            PlayerController.setVirtualizerStrength((it * 1000).toInt().toShort())
                                        },
                                        modifier = Modifier.width(140.dp)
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


