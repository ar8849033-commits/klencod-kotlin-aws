
package com.xom

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DragonEditorApp()
        }
    }
}

@Composable
fun DragonEditorApp() {
    val context = LocalContext.current

    val mediaFiles = remember { mutableStateListOf<Uri>() }
    var previewUri by remember { mutableStateOf<Uri?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            if (!mediaFiles.contains(uri)) {
                mediaFiles.add(uri)
            }

            val type = context.contentResolver.getType(uri)
            if (type?.startsWith("video/") == true &&
                previewUri == null
            ) {
                previewUri = uri
            }
        }
    }

    val background = Color(0xFF101116)
    val panel = Color(0xFF1C1D27)
    val purple = Color(0xFF9B5CFF)
    val white = Color(0xFFF4F2FA)

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = background,
            surface = panel,
            primary = purple
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(16.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "DRAGON EDITOR",
                        color = white,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "PRO VIDEO STUDIO",
                        color = purple,
                        fontSize = 10.sp
                    )
                }

                Text(
                    "1.0",
                    color = purple,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (previewUri != null) {
                    VideoPreview(previewUri!!)
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("DRAGON", color = purple, fontSize = 30.sp,
                                fontWeight = FontWeight.Black)
                            Text(
                                "استورد فيديو حتى تبدأ المونتاج",
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Import buttons
            Text(
                "أدوات المشروع",
                color = white,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolButton(
                    "＋ استيراد",
                    purple,
                    Modifier.weight(1f)
                ) {
                    mediaPicker.launch(arrayOf("*/*"))
                }

                ToolButton(
                    "مشروع جديد",
                    panel,
                    Modifier.weight(1f)
                ) {
                    mediaFiles.clear()
                    previewUri = null
                }
            }

            Spacer(Modifier.height(18.dp))

            // Timeline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "TIMELINE",
                    color = white,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${mediaFiles.size} مقطع",
                    color = purple
                )
            }

            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                colors = CardDefaults.cardColors(
                    containerColor = panel
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (mediaFiles.isEmpty()) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "استورد ملفاتك لتظهر هنا",
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(mediaFiles) { index, uri ->
                            val type = context.contentResolver.getType(uri)
                            val isVideo = type?.startsWith("video/") == true
                            val isAudio = type?.startsWith("audio/") == true

                            Card(
                                modifier = Modifier
                                    .width(125.dp)
                                    .fillMaxHeight()
                                    .clickable {
                                        if (isVideo) previewUri = uri
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF303143)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        when {
                                            isVideo -> "🎬 VIDEO"
                                            isAudio -> "♫ AUDIO"
                                            else -> "▧ MEDIA"
                                        },
                                        color = purple,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        getFileName(uri),
                                        color = white,
                                        fontSize = 11.sp,
                                        maxLines = 2
                                    )

                                    Text(
                                        "CLIP ${index + 1}",
                                        color = Color.LightGray,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "DRAGON EDITOR • BY DRAGON",
                color = Color.Gray,
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun ToolButton(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(title, fontSize = 12.sp)
    }
}

@Composable
fun VideoPreview(uri: Uri) {
    val context = LocalContext.current

    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = false
        }
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
            }
        },
        update = {
            it.player = player
        },
        modifier = Modifier.fillMaxSize()
    )
}

fun getFileName(uri: Uri): String {
    return try {
        var name = "Media file"
        val cursor = uri.let {
            // The display name is obtained from Android's file provider.
            it
        }

        cursor.let {
            // Fallback to the URI's final segment.
            name = it.lastPathSegment ?: name
        }
        name
    } catch (e: Exception) {
        "Media file"
    }
}
