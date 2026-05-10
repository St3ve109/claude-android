package com.claude.android.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.claude.android.ui.theme.*

@Composable
fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    placeholder: String = "Reply to Claude…",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onImagePicked: ((Uri) -> Unit)? = null,
) {
    val c = LocalClaudeColors.current
    val focused = remember { mutableStateOf(false) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            onImagePicked?.invoke(uri)
        }
    }

    Column(modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        // Image preview strip
        pickedImageUri?.let { uri ->
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    IconButton(
                        onClick = { pickedImageUri = null },
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.TopEnd),
                    ) {
                        Icon(Icons.Outlined.Close, "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
        // Chip row
        ComposerChips()
        Spacer(Modifier.height(4.dp))
        // Input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(c.surface)
                .border(
                    1.dp,
                    if (focused.value) c.muted2 else c.bg2,
                    RoundedCornerShape(26.dp),
                )
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.ink),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(placeholder, color = c.muted, fontSize = 15.sp)
                    }
                    inner()
                },
                maxLines = 5,
                onTextLayout = {},
            )
            Row(verticalAlignment = Alignment.Bottom) {
                IconButton(
                    onClick = {
                        imagePicker.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(Icons.Outlined.Image, "Image", tint = c.ink2, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Mic, "Voice", tint = c.ink2, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (value.isNotEmpty()) c.accent else c.ink.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center,
                ) {
                    IconButton(
                        onClick = { if (value.isNotEmpty()) onSend() },
                        enabled = value.isNotEmpty(),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerChips() {
    val c = LocalClaudeColors.current
    val chips = listOf("Match my voice", "Use brand guide", "Attach")
    var activeChip by remember { mutableStateOf(chips[0]) }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        chips.forEach { chip ->
            val active = chip == activeChip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (active) c.accentSoft else c.surface)
                    .border(1.dp, if (active) Color.Transparent else c.bg2, RoundedCornerShape(100.dp))
                    .clickable { activeChip = chip }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text(
                    chip,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) c.accentInk else c.ink2,
                )
            }
        }
    }
}
