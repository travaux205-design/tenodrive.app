package com.example.features.chat

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.l10n.strings
import com.example.core.model.ChatMessage
import com.example.core.model.ChatMessageType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.Za2zo2aTopBar
import com.example.ui.theme.Za2zo2aColors
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun ChatScreen(
    otherName: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val s = strings
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceSeconds by remember { mutableIntStateOf(0) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceFile by remember { mutableStateOf<File?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.sendImage(uri.toString())
        }
    }

    fun startVoiceRecording() {
        val out = File(context.cacheDir, "chat_voice_${System.currentTimeMillis()}.m4a")
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        runCatching {
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setOutputFile(out.absolutePath)
            mr.prepare()
            mr.start()
            activeRecorder = mr
            voiceFile = out
            voiceSeconds = 0
            isRecordingVoice = true
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecording()
    }

    LaunchedEffect(isRecordingVoice) {
        while (isRecordingVoice) {
            delay(1000)
            voiceSeconds++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecorder?.stop() }
            runCatching { activeRecorder?.release() }
        }
    }

    Scaffold(
        topBar = {
            Za2zo2aTopBar(
                title = otherName.ifBlank { s.chatTitle },
                onBack = onBack
            )
        },
        bottomBar = {
            if (state.isTripEnded) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                ) {
                    Text(
                        text = s.chatClosedTripEnded,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.testTag("chat_photo_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = s.chatPhoto, tint = MaterialTheme.colorScheme.primary)
                        }

                        if (isRecordingVoice) {
                            Text(
                                text = "${s.vrRecording} ${voiceSeconds}s",
                                color = Za2zo2aColors.Error,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = {
                                    runCatching { activeRecorder?.stop() }
                                    runCatching { activeRecorder?.release() }
                                    activeRecorder = null
                                    isRecordingVoice = false
                                    voiceFile?.let { f ->
                                        if (f.exists()) viewModel.sendVoice(f.absolutePath, voiceSeconds.coerceAtLeast(1))
                                    }
                                },
                                modifier = Modifier.testTag("chat_stop_voice")
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop voice", tint = Za2zo2aColors.Error)
                            }
                        } else {
                            OutlinedTextField(
                                value = state.inputText,
                                onValueChange = { viewModel.onInputChanged(it) },
                                placeholder = { Text(s.chatInputHint) },
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field")
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            if (state.inputText.isBlank()) {
                                IconButton(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) startVoiceRecording()
                                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    modifier = Modifier.testTag("chat_voice_button")
                                ) {
                                    Icon(Icons.Filled.Mic, contentDescription = s.chatVoiceMessage, tint = MaterialTheme.colorScheme.primary)
                                }
                            } else {
                                IconButton(
                                    onClick = { viewModel.sendText() },
                                    modifier = Modifier.testTag("chat_send_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (state.messages.isEmpty()) {
            EmptyStateView(
                icon = Icons.AutoMirrored.Filled.Chat,
                title = s.chatTitle,
                subtitle = s.chatEmpty,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == state.myUserId || msg.senderId == "me"
                    ChatBubbleRow(message = msg, isMine = isMine)
                }
                if (state.isOtherTyping) {
                    item {
                        Text(
                            text = s.chatTyping,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(message: ChatMessage, isMine: Boolean) {
    val s = strings
    val bubbleColor = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = bubbleColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                when (message.type) {
                    ChatMessageType.TEXT -> {
                        Text(
                            text = message.text.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                    ChatMessageType.IMAGE -> {
                        AsyncImage(
                            model = message.localPath ?: message.mediaUrl,
                            contentDescription = s.chatPhoto,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 210.dp, height = 160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    ChatMessageType.VOICE -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val src = message.localPath ?: message.mediaUrl
                                    if (!src.isNullOrBlank()) {
                                        runCatching {
                                            MediaPlayer().apply {
                                                setDataSource(src)
                                                prepare()
                                                start()
                                                setOnCompletionListener { release() }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(textColor.copy(alpha = 0.16f))
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = s.chatVoiceMessage, tint = textColor)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${s.chatVoiceMessage} · ${message.durationSeconds ?: 1}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
