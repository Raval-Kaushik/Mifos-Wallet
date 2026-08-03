package com.metagridrpt.savmoney.feature.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import io.github.vinceglb.filekit.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.core.PickerMode
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
@Composable
fun ProfileImage(
    modifier: Modifier = Modifier,
    bitmap: String? = null,
) {
    val context = LocalPlatformContext.current

    Box(
        modifier = modifier
            .size(150.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Process the Base64 image data
        val imageData = bitmap?.let {
            try {
                val base64String = if (it.contains("base64,")) {
                    it.substringAfter("base64,")
                } else {
                    it
                }

                // Clean up the Base64 string - remove whitespace and invalid characters
                val cleanBase64 = base64String.replace(Regex("[\\s\\r\\n]+"), "")
                    .replace(Regex("[^A-Za-z0-9+/=]"), "")

                // Check if the string has valid Base64 padding
                val paddedString = if (cleanBase64.length % 4 != 0) {
                    cleanBase64 + "=".repeat(4 - cleanBase64.length % 4)
                } else {
                    cleanBase64
                }

                Base64.decode(paddedString)
            } catch (e: Exception) {
                null
            }
        }

        // Show placeholder if no data available
        if (imageData == null) {
            ProfilePlaceholder()
        } else {
            // Load the image
            val imageLoader = ImageLoader(context)
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageData)
                    .crossfade(true)
                    .memoryCacheKey("profile_image")
                    .diskCacheKey("profile_image_disk")
                    .build(),
                contentDescription = "Profile Image",
                imageLoader = imageLoader,
                loading = {
                    ProfilePlaceholder()
                },
                error = {
                    ProfilePlaceholder()
                },
                success = {
                    SubcomposeAsyncImageContent(
                        contentScale = ContentScale.Crop,
                    )
                },
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}

@Composable
private fun ProfilePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MifosIcons.Person,
            contentDescription = "Profile Placeholder",
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalEncodingApi::class)
@Composable
fun EditableProfileImage(
    modifier: Modifier = Modifier,
    serverImage: String? = null,
    onChooseImage: (String) -> Unit,
) {
    val context = LocalPlatformContext.current
    val scope = rememberCoroutineScope()
    var bytes by remember { mutableStateOf<ByteArray?>(null) }

    // Process image data when serverImage changes
    LaunchedEffect(serverImage) {
        bytes = serverImage?.let {
            try {
                val base64String = if (it.contains("base64,")) {
                    it.substringAfter("base64,")
                } else {
                    it
                }

                // Clean up the Base64 string - remove whitespace and invalid characters
                val cleanBase64 = base64String.replace(Regex("[\\s\\r\\n]+"), "")
                    .replace(Regex("[^A-Za-z0-9+/=]"), "")

                // Check if the string has valid Base64 padding
                val paddedString = if (cleanBase64.length % 4 != 0) {
                    cleanBase64 + "=".repeat(4 - cleanBase64.length % 4)
                } else {
                    cleanBase64
                }

                Base64.decode(paddedString)
            } catch (e: Exception) {
                null
            }
        }
    }

    // Pick files from Compose
    val launcher = rememberFilePickerLauncher(mode = PickerMode.Single) { file ->
        scope.launch {
            if (file != null) {
                bytes = if (file.supportsStreams()) {
                    val size = file.getSize()
                    if (size != null && size > 0L) {
                        val buffer = ByteArray(size.toInt())
                        val tmpBuffer = ByteArray(1000)
                        var totalBytesRead = 0
                        file.getStream().use {
                            while (it.hasBytesAvailable()) {
                                val numRead = it.readInto(tmpBuffer, 1000)
                                tmpBuffer.copyInto(
                                    buffer,
                                    destinationOffset = totalBytesRead,
                                    endIndex = numRead,
                                )
                                totalBytesRead += numRead
                            }
                        }
                        buffer
                    } else {
                        file.readBytes()
                    }
                } else {
                    file.readBytes()
                }
                bytes?.let {
                    onChooseImage(Base64.encode(it))
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(150.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Show placeholder if no bytes available
        if (bytes == null || bytes?.isEmpty() == true) {
            ProfilePlaceholder()
        } else {
            // Load the image
            val imageLoader = ImageLoader(context)
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(bytes)
                    .crossfade(true)
                    .memoryCacheKey("editable_profile_image")
                    .diskCacheKey("editable_profile_image_disk")
                    .build(),
                contentDescription = "Profile Image",
                imageLoader = imageLoader,
                loading = {
                    ProfilePlaceholder()
                },
                error = {
                    ProfilePlaceholder()
                },
                success = {
                    SubcomposeAsyncImageContent(
                        contentScale = ContentScale.Crop,
                    )
                },
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )
        }

        IconButton(
            onClick = {
                launcher.launch()
            },
            modifier = Modifier
                .offset(y = 12.dp)
                .size(36.dp)
                .clip(CircleShape)
                .align(Alignment.BottomCenter),
            colors = IconButtonDefaults.iconButtonColors(Color.White),
        ) {
            Icon(
                imageVector = MifosIcons.Edit2,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
