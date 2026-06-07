package com.cbsetoppers.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cbsetoppers.data.HistoryTracker
import com.cbsetoppers.ui.theme.*

@Composable
fun OnboardingScreen(navController: NavController) {
    var step by remember { mutableIntStateOf(1) } // 1: Class, 2: Target Exam
    var selectedClass by remember { mutableStateOf("") }
    var selectedStream by remember { mutableStateOf("") }
    var selectedExam by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val showStreamSelection = selectedClass == "XIIth" || selectedClass == "Dropper"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        // Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PrimaryContainer.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                
                // Icon Header
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(24.dp, CircleShape, spotColor = Primary.copy(alpha = 0.4f))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Primary, Secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Let's Customize Your Experience",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "We need a few details to fetch the right study materials and lectures for you.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Progress Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier
                        .height(6.dp)
                        .width(40.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (step >= 1) Primary else PrimaryContainer)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier
                        .height(6.dp)
                        .width(40.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (step >= 2) Primary else PrimaryContainer)
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally(animationSpec = tween(300)) { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally(animationSpec = tween(300)) { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally(animationSpec = tween(300)) { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally(animationSpec = tween(300)) { width -> width } + fadeOut()
                        }
                    },
                    label = "StepTransition"
                ) { currentStep ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (currentStep == 1) {
                            StepOneContent(
                                selectedClass = selectedClass,
                                onClassSelected = { 
                                    selectedClass = it
                                    if (it == "Xth") selectedStream = ""
                                },
                                showStream = showStreamSelection,
                                selectedStream = selectedStream,
                                onStreamSelected = { selectedStream = it }
                            )
                        } else {
                            StepTwoContent(
                                selectedExam = selectedExam,
                                onExamSelected = { selectedExam = it }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(48.dp))

                // Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step == 2) {
                        TextButton(
                            onClick = { step = 1 },
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text("Back", color = MaterialTheme.colorScheme.outline, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Button(
                        onClick = {
                            if (step == 1) {
                                if (selectedClass.isEmpty()) {
                                    Toast.makeText(context, "Please select a class", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (showStreamSelection && selectedStream.isEmpty()) {
                                    Toast.makeText(context, "Please select a stream", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                step = 2
                            } else {
                                if (selectedExam.isEmpty()) {
                                    Toast.makeText(context, "Please select a target exam", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                HistoryTracker.saveUserProfile(context, selectedClass, selectedStream, selectedExam)
                                HistoryTracker.setOnboardingComplete(context, true)
                                navController.navigate("home") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(if (step == 1) 1f else 0.6f)
                            .height(56.dp)
                            .shadow(16.dp, RoundedCornerShape(28.dp), spotColor = Primary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text(
                            text = if (step == 1) "Continue" else "Finish Setup", 
                            fontSize = 16.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepOneContent(
    selectedClass: String,
    onClassSelected: (String) -> Unit,
    showStream: Boolean,
    selectedStream: String,
    onStreamSelected: (String) -> Unit
) {
    Column {
        SectionTitle("Which class are you in?")
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listOf("Xth", "XIIth", "Dropper").forEach {
                OptionCard(
                    text = it,
                    selected = selectedClass == it,
                    onClick = { onClassSelected(it) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        AnimatedVisibility(
            visible = showStream,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(40.dp))
                SectionTitle("Select your stream")
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    listOf("PCM", "PCB").forEach {
                        OptionCard(
                            text = it,
                            selected = selectedStream == it,
                            onClick = { onStreamSelected(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepTwoContent(
    selectedExam: String,
    onExamSelected: (String) -> Unit
) {
    Column {
        SectionTitle("What's your target exam?")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select your primary goal so we can prioritize the best mock tests and material for you.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf("None", "NEET", "CUET").forEach { exam ->
                OptionCard(
                    text = exam,
                    selected = selectedExam == exam,
                    onClick = { onExamSelected(exam) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
fun OptionCard(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) Primary else Color.White
    val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onBackground
    val borderAlpha = if (selected) 0f else 0.15f

    Box(
        modifier = modifier
            .shadow(if (selected) 16.dp else 4.dp, RoundedCornerShape(20.dp), spotColor = if (selected) Primary.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.05f))
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 20.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}
