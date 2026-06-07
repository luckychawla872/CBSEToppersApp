package com.cbsetoppers.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cbsetoppers.data.SampleData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(navController: NavController, materialId: String?) {
    val context = LocalContext.current
    val material = SampleData.studyMaterials.find { it.id == materialId }

    LaunchedEffect(materialId) {
        materialId?.let {
            com.cbsetoppers.data.HistoryTracker.saveLastPdf(context, it)
        }
    }

    if (material == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Material not found", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadStatus by remember { mutableStateOf("Initializing...") }
    var isDownloading by remember { mutableStateOf(false) }
    var pdfFile by remember { mutableStateOf<File?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Check cache and download if needed
    LaunchedEffect(materialId) {
        val cacheFile = File(context.cacheDir, "$materialId.pdf")
        if (cacheFile.exists() && cacheFile.length() > 0) {
            pdfFile = cacheFile
        } else {
            isDownloading = true
            withContext(Dispatchers.IO) {
                try {
                    val url = URL(material.fileUrl)
                    val connection = url.openConnection() as HttpURLConnection
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    connection.connect()

                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        throw Exception("Server returned HTTP ${connection.responseCode}")
                    }

                    val fileLength = connection.contentLength
                    val input = connection.inputStream
                    val output = FileOutputStream(cacheFile)

                    val data = ByteArray(4096)
                    var total: Long = 0
                    var count: Int
                    while (input.read(data).also { count = it } != -1) {
                        total += count
                        if (fileLength > 0) {
                            downloadProgress = total.toFloat() / fileLength.toFloat()
                            val percent = (downloadProgress * 100).toInt()
                            downloadStatus = "Downloading Study Notes... $percent%"
                        } else {
                            downloadStatus = "Downloading Study Notes..."
                        }
                        output.write(data, 0, count)
                    }

                    output.flush()
                    output.close()
                    input.close()
                    
                    pdfFile = cacheFile
                    isDownloading = false
                } catch (e: Exception) {
                    e.printStackTrace()
                    errorMessage = "Failed to download PDF: ${e.localizedMessage}"
                    isDownloading = false
                    if (cacheFile.exists()) {
                        cacheFile.delete()
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        material.title,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, material.title)
                            putExtra(android.content.Intent.EXTRA_TEXT, "Read study notes: ${material.title}\nLink: ${material.fileUrl}")
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, "Share notes"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Link")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                isDownloading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            progress = downloadProgress,
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            downloadStatus,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                errorMessage != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            errorMessage = null
                            pdfFile = null
                            // Trigger re-download by firing key event
                            val cacheFile = File(context.cacheDir, "$materialId.pdf")
                            if (cacheFile.exists()) cacheFile.delete()
                            // To restart, we let LaunchedEffect check again
                            navController.popBackStack()
                            navController.navigate("pdf_viewer/$materialId")
                        }) {
                            Text("Retry Download")
                        }
                    }
                }
                pdfFile != null -> {
                    PdfRendererContent(file = pdfFile!!)
                }
            }
        }
    }
}

@Composable
fun PdfRendererContent(file: File) {
    val renderer = remember(file) {
        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        PdfRenderer(descriptor)
    }

    DisposableEffect(renderer) {
        onDispose {
            try {
                renderer.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val pageCount = renderer.pageCount

    if (pageCount == 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("This PDF is empty or invalid.", color = MaterialTheme.colorScheme.outline)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0)), // slate grey workspace background
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(pageCount) { pageIndex ->
            PdfPageItem(renderer = renderer, pageIndex = pageIndex)
        }
    }
}

@Composable
fun PdfPageItem(renderer: PdfRenderer, pageIndex: Int) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf(false) }

    LaunchedEffect(pageIndex) {
        withContext(Dispatchers.IO) {
            try {
                val page = renderer.openPage(pageIndex)
                // Width = 1200 gives excellent text crispness while keeping memory usage bounded
                val destWidth = 1200
                val destHeight = (destWidth * page.height) / page.width
                
                val bmp = Bitmap.createBitmap(destWidth, destHeight, Bitmap.Config.ARGB_8888)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmap = bmp
            } catch (e: Exception) {
                e.printStackTrace()
                renderError = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .aspectRatio(bitmap?.let { it.width.toFloat() / it.height.toFloat() } ?: 0.707f),
        contentAlignment = Alignment.Center
    ) {
        when {
            renderError -> {
                Text(
                    "Error loading page ${pageIndex + 1}",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }
            bitmap != null -> {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Page ${pageIndex + 1}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Rendering page ${pageIndex + 1}...",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
