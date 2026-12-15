package com.example.nocturne.GUI.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nocturne.GUI.icons.Folder
import com.example.nocturne.GUI.icons.Icons
import com.example.nocturne.GUI.icons.MusicIcon
import com.example.nocturne.MediaItem
import com.example.nocturne.MusicMediaList

@Composable
fun CreateList(
    mediaList: MusicMediaList,
    nowMedia : String,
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
                val isCurrentPlaying = currentItem.path == nowMedia && nowMedia.isNotEmpty()

                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    var isHovered by remember { mutableStateOf(false) }
                    var itemTopY by remember { mutableFloatStateOf(0f) }
                    Box(
                        modifier = Modifier.fillMaxSize()                                .background(
                            if (isCurrentPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else Color.Transparent
                        )
                    )
                    {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .onGloballyPositioned { itemTopY = it.positionInWindow().y }
                                .indication(
                                    interactionSource,
                                    ripple(color = MaterialTheme.colorScheme.primary)
                                ).pointerInput(currentItem.path)
                                {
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
                        )
                        {
                            Icon(
                                imageVector = Icons.MusicIcon,
                                contentDescription = null,
                                modifier = Modifier.padding(3.dp).fillMaxHeight(),
                                tint = if (isCurrentPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentItem.name,
                                color = if (isCurrentPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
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


                        if (isCurrentPlaying) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(color = MaterialTheme.colorScheme.primary)
                                )
                            }
                        }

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
