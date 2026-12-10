package com.example.studyplanner.ui.assignment

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.studyplanner.R

@Composable
fun AssignmentCamera(
    onPhotoCaptured: (Bitmap) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = LocalActivity.current as ComponentActivity
    val permissionDeniedText = stringResource(R.string.camera_permission_denied)
    val cameraUnavailableText = stringResource(R.string.camera_unavailable)
    val captureFailedText = stringResource(R.string.photo_capture_failed)

    // 1. Check camera permission
    var allowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var message by remember { mutableStateOf("") }

    // 2. Create CameraX controller
    val camera = remember { LifecycleCameraController(activity) }

    // 3. Request camera permission
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        allowed = granted
        if (!granted) {
            message = permissionDeniedText
        }
    }

    // 4. Connect CameraX to the Activity lifecycle
    LaunchedEffect(allowed) {
        if (allowed) {
            try {
                camera.bindToLifecycle(activity)
            } catch (e: Exception) {
                message = cameraUnavailableText
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!allowed) {
            // 5. Show permission button if needed
            Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) {
                Text(stringResource(R.string.allow_camera))
            }
        } else {
            // 6. Live CameraX preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds()
            ) {
                AndroidView(
                    factory = { context ->
                        PreviewView(context).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            controller = camera
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = {
                        message = ""
                        // 7. Capture photograph
                        camera.takePicture(
                            ContextCompat.getMainExecutor(activity),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    try {
                                        // 8. Convert to Bitmap and correct rotation
                                        val bitmap = image.toBitmap()
                                        val rotation = image.imageInfo.rotationDegrees
                                        val matrix = Matrix().apply {
                                            postRotate(rotation.toFloat())
                                        }
                                        onPhotoCaptured(
                                            Bitmap.createBitmap(
                                                bitmap,
                                                0,
                                                0,
                                                bitmap.width,
                                                bitmap.height,
                                                matrix,
                                                true
                                            )
                                        )
                                    } finally {
                                        // 9. Release image resources
                                        image.close()
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    message = captureFailedText
                                }
                            }
                        )
                    }
                ) {
                    Text(stringResource(R.string.take_photo))
                }
            }
        }

        if (message.isNotEmpty()) {
            Text(message)
        }
    }
}