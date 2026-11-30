package com.example.finalproject.component

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File

@Composable
fun CamImageSelector(
    selectImageUri: Uri?,
    defaultCategoryIcon: ImageVector,
    onImageSelected: (Uri?) -> Unit,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false
) {
    val context = LocalContext.current
    val authority = "${context.packageName}.fileprovider"
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val boxShape = RoundedCornerShape(22.dp)
    val imageBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xCC242E3F),
            Color(0xE6121824)
        )
    )
    val glassBorder = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.45f),
            Color.White.copy(alpha = 0.20f)
        )
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) onImageSelected(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            onImageSelected(tempCameraUri)
        }
    }

    Box(
        modifier = modifier.size(if (isReadOnly) 156.dp else 180.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(boxShape)
                .background(imageBg)
                .border(1.5.dp, glassBorder, boxShape)
                .clickable(enabled = !isReadOnly) { galleryLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (selectImageUri != null) {
                AsyncImage(
                    model = selectImageUri,
                    contentDescription = "IMAGEN DE PRODUCTO",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = defaultCategoryIcon,
                    contentDescription = "ICONO POR CATEGORIA",
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        if (!isReadOnly) {
            val badgeShape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-6).dp)
                    .size(38.dp)
                    .clip(badgeShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF3BF0E4), Color(0xFF0D9488))
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), badgeShape)
                    .clickable {
                        val uri = context.createTempPictureUri(authority)
                        tempCameraUri = uri
                        cameraLauncher.launch(uri)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "CAMARA",
                    tint = Color(0xFF0B1922),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun Context.createTempPictureUri(provider: String): Uri {
    val tempFile = File.createTempFile(
        "IMG_${System.currentTimeMillis()}",
        ".jpg",
        cacheDir
    ).apply {
        createNewFile()
        deleteOnExit()
    }
    return FileProvider.getUriForFile(this, provider, tempFile)
}