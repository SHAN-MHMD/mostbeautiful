package com.example.mostbeautiful

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mostbeautiful.ui.theme.MostbeautifulTheme
import kotlinx.coroutines.delay

// ---------------- MAIN ACTIVITY ----------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MostbeautifulTheme {

                var showCamera by remember { mutableStateOf(false) }

                AnimatedContent(
                    targetState = showCamera,
                    label = "screen"
                ) { isCamera ->
                    if (isCamera) {
                        CameraScreen(
                            onBack = { showCamera = false }
                        )
                    } else {
                        MainScreen(
                            onYesClick = { showCamera = true }
                        )
                    }
                }
            }
        }
    }
}

// ---------------- FIRST SCREEN ----------------

@Composable
fun MainScreen(onYesClick: () -> Unit) {

    val context = LocalContext.current
    val font = FontFamily(Font(R.font.quintessential))

    val lines = listOf(
        "DO U",
        "WANNA SEE",
        "THE MOST",
        "BEAUTIFUL",
        "PERSON",
        "IN THE",
        "WORLD?..."
    )

    val visible = remember {
        lines.map { mutableStateOf(false) }
    }

    LaunchedEffect(Unit) {
        lines.indices.forEach {
            delay(180)
            visible[it].value = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF6EC1FF))
            .padding(top = 60.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                lines.forEachIndexed { i, line ->
                    AnimatedVisibility(
                        visible = visible[i].value,
                        enter = fadeIn(tween(600)) +
                                slideInVertically(
                                    initialOffsetY = { 40 },
                                    animationSpec = tween(600)
                                )
                    ) {
                        Text(
                            text = line,
                            fontSize = 35.sp,
                            fontFamily = font,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 36.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onYesClick,
                modifier = Modifier
                    .width(220.dp)
                    .height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFEB3B)
                )
            ) {
                Text("YES", fontSize = 25.sp, fontFamily = font, color = Color.Black)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { (context as Activity).finish() },
                modifier = Modifier
                    .width(220.dp)
                    .height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFEB3B)
                )
            ) {
                Text("NO", fontSize = 25.sp, fontFamily = font, color = Color.Black)
            }
        }
    }
}

// ---------------- CAMERA SCREEN ----------------

@Composable
fun CameraScreen(onBack: () -> Unit) {

    val context = LocalContext.current
    val font = FontFamily(Font(R.font.quintessential))

    // Check camera permission
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Launcher to request permission
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    // Request permission if not granted
    LaunchedEffect(Unit) {
        if (!hasPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF6EC1FF))
    ) {

        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        // Camera preview or permission message
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .width(280.dp)
                    .height(380.dp)
                    .clip(
                        RoundedCornerShape(
                            topEnd = 120.dp,
                            bottomStart = 120.dp
                        )
                    )
                    .border(
                        3.dp,
                        Color(0xFF0D47A1),
                        RoundedCornerShape(
                            topEnd = 120.dp,
                            bottomStart = 120.dp
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (hasPermission) {
                    CameraPreview() // <-- Show live camera
                } else {
                    Text("Waiting for camera permission…", textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "IT'S YOUU..",
                fontSize = 35.sp,
                fontFamily = font,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "😌",
                fontSize = 80.sp
            )
        }
    }
}

@Composable
fun CameraPreview() {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = androidx.camera.view.PreviewView(ctx)

            val cameraProviderFuture =
                androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({

                val cameraProvider = cameraProviderFuture.get()

                val preview = androidx.camera.core.Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                val cameraSelector = androidx.camera.core.CameraSelector.Builder()
                    .requireLensFacing(
                        androidx.camera.core.CameraSelector.LENS_FACING_FRONT
                    )
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview
                )

            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}
