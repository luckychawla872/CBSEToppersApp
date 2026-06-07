package com.cbsetoppers.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cbsetoppers.data.HistoryTracker
import com.cbsetoppers.data.SampleData
import com.cbsetoppers.data.StudyMaterial
import com.cbsetoppers.data.VideoLecture
import com.cbsetoppers.ui.theme.*
import kotlinx.coroutines.delay

// --- Custom Bouncy Click Modifier --- //
@Composable
fun Modifier.bouncyClick(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "bouncyClickScale"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    var currentTab by remember { mutableStateOf(0) }
    
    // Auto-hiding navbar state
    var isNavBarVisible by remember { mutableStateOf(true) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lastInteractionTime) {
        isNavBarVisible = true
        delay(3000)
        isNavBarVisible = false
    }

    Scaffold(
        modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.changes.any { it.pressed || it.positionChange() != androidx.compose.ui.geometry.Offset.Zero }) {
                        lastInteractionTime = System.currentTimeMillis()
                    }
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "CBSE T0PPERS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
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
                .padding(paddingValues)
        ) {
            // Main Content Area
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "TabTransition"
            ) { targetTab ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (targetTab) {
                        0 -> HomeTab(navController)
                        1 -> NotesTab(navController)
                        2 -> HelpTab()
                    }
                }
            }

            // Floating Pill Bottom Navigation Bar with Auto-Hide
            AnimatedVisibility(
                visible = isNavBarVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .padding(horizontal = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(32.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.95f))
                        .height(64.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FloatingNavItem(
                            icon = if (currentTab == 0) Icons.Default.Home else Icons.Outlined.Home,
                            label = "Home",
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 }
                        )
                        FloatingNavItem(
                            icon = if (currentTab == 1) Icons.Default.FolderOpen else Icons.Outlined.Folder,
                            label = "Notes",
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 }
                        )
                        FloatingNavItem(
                            icon = if (currentTab == 2) Icons.AutoMirrored.Filled.Help else Icons.AutoMirrored.Outlined.HelpOutline,
                            label = "Help",
                            selected = currentTab == 2,
                            onClick = { currentTab = 2 }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val indicatorWidth by animateDpAsState(if (selected) 48.dp else 0.dp, label = "indicator")
    
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .height(4.dp)
                .width(indicatorWidth)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
        )
    }
}

@Composable
fun HomeTab(navController: NavController) {
    val context = LocalContext.current
    val lastPdfId = remember { HistoryTracker.getLastPdf(context) }
    val lastVideoId = remember { HistoryTracker.getLastVideo(context) }

    val lastPdf = remember(lastPdfId) { SampleData.studyMaterials.find { it.id == lastPdfId } }
    val lastVideo = remember(lastVideoId) { SampleData.videoLectures.find { it.id == lastVideoId } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp) // extra padding for floating navbar
    ) {
        // Welcome Header (Clean Glassy)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .bouncyClick { /* Do nothing or route to profile */ }
                    .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Welcome back, Learner!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Ready to conquer your CBSE exams today? Let's pick up where you left off.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Stats Row (Clean Glassy)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    title = "Study Notes",
                    value = "${SampleData.studyMaterials.size}",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    tint = Primary,
                    containerColor = PrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Lectures",
                    value = "${SampleData.videoLectures.size}",
                    icon = Icons.Default.PlayCircle,
                    tint = Secondary,
                    containerColor = SecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Continue learning section
        if (lastPdf != null || lastVideo != null) {
            item {
                Text(
                    "Continue Learning",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (lastPdf != null) {
                item {
                    ResumeLearningCard(
                        title = lastPdf.title,
                        subtitle = "${lastPdf.classLevel} • ${lastPdf.subject} Notes",
                        icon = Icons.Default.Description,
                        tint = Primary,
                        containerColor = PrimaryContainer,
                        onClick = { navController.navigate("pdf_viewer/${lastPdf.id}") }
                    )
                }
            }

            if (lastVideo != null) {
                item {
                    ResumeLearningCard(
                        title = lastVideo.title,
                        subtitle = "${lastVideo.classLevel} • ${lastVideo.subject} Lecture",
                        icon = Icons.Default.PlayArrow,
                        tint = Secondary,
                        containerColor = SecondaryContainer,
                        onClick = { navController.navigate("video_player/${lastVideo.id}") }
                    )
                }
            }
        } else {
            // Default welcome learning card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Outline.copy(alpha = 0.1f))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                "Start Your Journey",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Navigate to the Notes tab to explore classes and chapters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }

        // Daily Motivation (Clean Glassy)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFFEAB308).copy(alpha = 0.1f))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).background(Color(0xFFFFF9E6), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFEAB308) // Nice Amber yellow
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Topper Tip of the Day",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF8B6C0B)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "\"Success isn't overnight. It's when every day you get a little better than the day before. It all adds up.\" Make short summary formulas for Mathematics and Physics chapters to revise instantly before exams!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, tint: Color, containerColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .bouncyClick { }
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = tint.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(containerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun ResumeLearningCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onClick)
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = tint.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(containerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Resume",
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun NotesTab(navController: NavController) {
    var selectedClassFolder by remember { mutableStateOf<String?>(null) }
    var selectedSubjectFolder by remember { mutableStateOf<String?>(null) }

    val onBackClick = {
        if (selectedSubjectFolder != null) {
            selectedSubjectFolder = null
        } else if (selectedClassFolder != null) {
            selectedClassFolder = null
        }
    }

    AnimatedContent(
        targetState = FolderState(selectedClassFolder, selectedSubjectFolder),
        transitionSpec = {
            if (targetState.depth > initialState.depth) {
                slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
            } else {
                slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
            }
        },
        label = "FolderNavigation"
    ) { state ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.classLevel != null) {
                    Box(
                        modifier = Modifier
                            .bouncyClick(onBackClick)
                            .size(48.dp)
                            .background(Color.White, CircleShape)
                            .shadow(8.dp, CircleShape, spotColor = Primary.copy(alpha=0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
                
                Column {
                    Text(
                        text = when {
                            state.subject != null -> state.subject
                            state.classLevel != null -> state.classLevel
                            else -> "Study Categories"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    
                    Text(
                        text = when {
                            state.subject != null -> "Notes > ${state.classLevel} > ${state.subject}"
                            state.classLevel != null -> "Notes > ${state.classLevel}"
                            else -> "Explore files organized by class and subject"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            when {
                state.classLevel == null -> {
                    val classList = listOf("Class 10", "Class 12")
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(classList) { className ->
                            val pdfCount = SampleData.studyMaterials.count { it.classLevel == className }
                            val videoCount = SampleData.videoLectures.count { it.classLevel == className }
                            FolderCard(
                                name = className,
                                details = "$pdfCount Study PDFs • $videoCount Video Lectures",
                                icon = Icons.Default.Folder,
                                tint = Primary,
                                containerColor = PrimaryContainer,
                                onClick = { selectedClassFolder = className }
                            )
                        }
                    }
                }
                
                state.subject == null -> {
                    val subjectsInClass = remember(state.classLevel) {
                        val pdfSubjects = SampleData.studyMaterials
                            .filter { it.classLevel == state.classLevel }
                            .map { it.subject }
                        val videoSubjects = SampleData.videoLectures
                            .filter { it.classLevel == state.classLevel }
                            .map { it.subject }
                        (pdfSubjects + videoSubjects).distinct().sorted()
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(subjectsInClass) { subjectName ->
                            val pdfCount = SampleData.studyMaterials.count { it.classLevel == state.classLevel && it.subject == subjectName }
                            val videoCount = SampleData.videoLectures.count { it.classLevel == state.classLevel && it.subject == subjectName }
                            
                            FolderCard(
                                name = subjectName,
                                details = "$pdfCount Notes • $videoCount Videos",
                                icon = Icons.Default.FolderOpen,
                                tint = Secondary,
                                containerColor = SecondaryContainer,
                                onClick = { selectedSubjectFolder = subjectName }
                            )
                        }
                    }
                }

                else -> {
                    val pdfList = remember(state.classLevel, state.subject) {
                        SampleData.studyMaterials.filter { it.classLevel == state.classLevel && it.subject == state.subject }
                    }
                    val videoList = remember(state.classLevel, state.subject) {
                        SampleData.videoLectures.filter { it.classLevel == state.classLevel && it.subject == state.subject }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        if (pdfList.isEmpty() && videoList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No items in this folder.", color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }

                        if (pdfList.isNotEmpty()) {
                            item {
                                Text(
                                    "Revision PDF Notes",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Primary,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                                )
                            }
                            items(pdfList) { pdf ->
                                StudyMaterialListItem(
                                    material = pdf,
                                    onClick = { navController.navigate("pdf_viewer/${pdf.id}") }
                                )
                            }
                        }

                        if (videoList.isNotEmpty()) {
                            item {
                                Text(
                                    "Video Lectures",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Secondary,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                                )
                            }
                            items(videoList) { video ->
                                VideoLectureListItem(
                                    lecture = video,
                                    onClick = { navController.navigate("video_player/${video.id}") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class FolderState(
    val classLevel: String?,
    val subject: String?
) {
    val depth: Int
        get() = when {
            subject != null -> 2
            classLevel != null -> 1
            else -> 0
        }
}

@Composable
fun FolderCard(
    name: String,
    details: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onClick)
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = tint.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(containerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open folder",
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun StudyMaterialListItem(material: StudyMaterial, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onClick)
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Primary.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Article,
                    contentDescription = "PDF Note",
                    tint = Primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = material.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Size: ${material.fileSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Read PDF",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun VideoLectureListItem(lecture: VideoLecture, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onClick)
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Secondary.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(SecondaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play Lecture",
                    tint = Secondary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lecture.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Duration: ${lecture.duration} • By ${lecture.instructor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Watch",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun HelpTab() {
    val scrollState = rememberScrollState()
    val faqList = listOf(
        FaqItem(
            "How do I view the study materials?",
            "Navigate to the Notes tab, select your Class, then select the Subject. Tap on any revision PDF notes item to open the built-in fast PDF viewer."
        ),
        FaqItem(
            "Can I watch video lectures inside the app?",
            "Yes! Tap on any video lecture item inside the subject folders. It will open our custom YouTube player. In landscape mode, it automatically rotates to full screen."
        ),
        FaqItem(
            "Do I need an active internet connection?",
            "Yes, viewing video lectures and opening new PDF notes for the first time requires an internet connection. Once downloaded, PDF notes are cached locally so you can open them instantly next time!"
        ),
        FaqItem(
            "Where does the content come from?",
            "The study materials and video lectures are curated from official educational sources and experienced educators to align with the CBSE syllabus."
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Help & Support",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Frequently Asked Questions & Contact options",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        // Contact Support Card (Clean Glassy)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Primary.copy(alpha = 0.1f))
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Need Direct Assistance?",
                    style = MaterialTheme.typography.titleLarge,
                    color = Primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "If you face any issues with materials or video playback, contact our dedicated support team.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { /* Email support */ },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer, contentColor = Primary),
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Email Us", fontWeight = FontWeight.Bold)
                    }
                    
                    OutlinedButton(
                        onClick = { /* Telegram/Chat support */ },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                        border = BorderStroke(1.dp, Primary.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Chat Support", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Frequently Asked Questions",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))

        faqList.forEach { faq ->
            FaqAccordion(faq = faq)
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}

data class FaqItem(val question: String, val answer: String)

@Composable
fun FaqAccordion(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick { expanded = !expanded }
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Outline.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = faq.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}


