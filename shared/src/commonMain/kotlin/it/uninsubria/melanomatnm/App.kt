package it.uninsubria.melanomatnm

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.uninsubria.melanomatnm.ui.components.BlobState
import it.uninsubria.melanomatnm.ui.components.ModernBottomBar
import it.uninsubria.melanomatnm.ui.components.rememberBlobState
import it.uninsubria.melanomatnm.ui.screens.CalculatorScreen
import it.uninsubria.melanomatnm.ui.screens.PatientHistoryScreen
import it.uninsubria.melanomatnm.ui.screens.PatientsListScreen
import it.uninsubria.melanomatnm.ui.theme.MelanomaTNMTheme
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import it.uninsubria.melanomatnm.viewmodel.Screen
import kotlin.math.hypot
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import melanomatnm.shared.generated.resources.Res
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import melanomatnm.shared.generated.resources.*

@Composable
fun App() {
    val viewModel = viewModel<MelanomaViewModel>()

    val systemDarkMode = isSystemInDarkTheme()
    LaunchedEffect(systemDarkMode) {
        viewModel.setDarkMode(systemDarkMode)
    }

    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val blobState = rememberBlobState()

    var themeState by remember { mutableStateOf(isDarkMode) }
    var previousThemeState by remember { mutableStateOf(isDarkMode) }
    var isAnimating by remember { mutableStateOf(false) }

    val revealProgress = animateFloatAsState(
        targetValue = if (isAnimating) 1f else 0f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        finishedListener = {
            if (it == 1f) {
                isAnimating = false
            }
        }, label = "liquidReveal"
    )

    LaunchedEffect(isDarkMode) {
        if (isDarkMode != themeState) {
            previousThemeState = themeState
            themeState = isDarkMode
            isAnimating = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        MelanomaTNMTheme(darkTheme = themeState) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                MainContent(viewModel, themeState, blobState)
            }
        }

        if (isAnimating) {
            MelanomaTNMTheme(darkTheme = previousThemeState) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            val center = Offset(size.width - 48.dp.toPx(), 48.dp.toPx())
                            val maxRadius = hypot(
                                max(center.x, size.width - center.x),
                                max(center.y, size.height - center.y)
                            )
                            clipPath(Path().apply {
                                addRect(Rect(0f, 0f, size.width, size.height))
                                addOval(Rect(center, maxRadius * revealProgress.value))
                                fillType = PathFillType.EvenOdd
                            }) {
                                this@drawWithContent.drawContent()
                            }
                        },
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainContent(viewModel, previousThemeState, blobState)
                }
            }
        }
    }
}

@Composable
fun MainContent(viewModel: MelanomaViewModel, isDark: Boolean, blobState: BlobState) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val errorResId by viewModel.errorMessageResId.collectAsState()
    val successResId by viewModel.successMessageResId.collectAsState()

    // Initialize the navigation event state
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

    // Modern back navigation handler
    NavigationBackHandler(
        state = navState,
        isBackEnabled = currentScreen !is Screen.Calculator,
        onBackCompleted = {
            if (currentScreen is Screen.PatientHistory) {
                viewModel.navigateTo(Screen.PatientsList)
            } else {
                viewModel.navigateTo(Screen.Calculator)
            }
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {}
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark)
                            listOf(Color(0xFF000000), Color(0xFF0A0A0A))
                        else
                            listOf(Color(0xFFFFFFFF), Color(0xFFF0F2F5))
                    )
                )
                .padding(top = padding.calculateTopPadding())
        ) {
            // Blob Background (Primary)
            Box(
                modifier = Modifier
                    .size(450.dp)
                    .offset(x = blobState.blob1X.dp - 100.dp, y = blobState.blob1Y.dp - 100.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f),
                        CircleShape
                    )
                    .blur(80.dp)
            )

            // Blob Background (Secondary)
            Box(
                modifier = Modifier
                    .size(400.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = blobState.blob2X.dp, y = blobState.blob2Y.dp)
                    .background(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.08f else 0.05f),
                        CircleShape
                    )
                    .blur(90.dp)
            )

            AnimatedContent(
                targetState = currentScreen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    val isGoingBack = (initialState is Screen.PatientHistory && targetState is Screen.PatientsList) ||
                            (initialState is Screen.PatientsList && targetState is Screen.Calculator) ||
                            (initialState is Screen.PatientHistory && targetState is Screen.Calculator)

                    if (isGoingBack) {
                        (slideInHorizontally(animationSpec = tween(500)) { -it } + fadeIn(
                            animationSpec = tween(500)
                        )) togetherWith
                                (slideOutHorizontally(animationSpec = tween(500)) { it } + fadeOut(
                                    animationSpec = tween(500)
                                ))
                    } else {
                        (slideInHorizontally(animationSpec = tween(500)) { it } + fadeIn(
                            animationSpec = tween(500)
                        )) togetherWith
                                (slideOutHorizontally(animationSpec = tween(500)) { -it } + fadeOut(
                                    animationSpec = tween(500)
                                ))
                    }.using(SizeTransform(clip = false))
                }, label = "screenTransition"
            ) { screen ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 100.dp)
                ) {
                    when (screen) {
                        is Screen.Calculator -> CalculatorScreen(viewModel)
                        is Screen.PatientsList -> PatientsListScreen(viewModel)
                        is Screen.PatientHistory -> PatientHistoryScreen(viewModel, screen.patient)
                    }
                }
            }

            // Transparent Header with back button and Logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.animateContentSize()
                ) {
                    AnimatedVisibility(
                        visible = currentScreen !is Screen.Calculator,
                        enter = fadeIn(tween(500)) + slideInHorizontally(tween(500)) { -it } + expandHorizontally(
                            tween(500)
                        ),
                        exit = fadeOut(tween(500)) + slideOutHorizontally(tween(500)) { -it } + shrinkHorizontally(
                            tween(500)
                        )
                    ) {
                        IconButton(
                            onClick = {
                                if (currentScreen is Screen.PatientHistory) {
                                    viewModel.navigateTo(Screen.PatientsList)
                                } else {
                                    viewModel.navigateTo(Screen.Calculator)
                                }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.btn_back),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Image(
                        painter = painterResource(resource = Res.drawable.ic_launcher_playstore),
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                            .padding(end = 12.dp)
                    )

                    Column {
                        Text(
                            text = stringResource(Res.string.label_insubria),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(Res.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Bottom gradient backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                (if (isDark) Color.Black else Color.White).copy(alpha = 0.4f),
                                (if (isDark) Color.Black else Color.White).copy(alpha = 0.7f)
                            )
                        )
                    )
                    .blur(20.dp)
            )

            // Navigation Bar
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ModernBottomBar(viewModel, isDark)
            }

            // Dialogs
            errorResId?.let {
                AlertDialog(
                    onDismissRequest = { viewModel.clearError() },
                    title = { Text(stringResource(Res.string.title_error)) },
                    text = { Text(stringResource(it)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearError() }) { Text(stringResource(Res.string.btn_ok)) }
                    }
                )
            }

            successResId?.let {
                AlertDialog(
                    onDismissRequest = { viewModel.clearSuccess() },
                    title = { Text(stringResource(Res.string.title_success)) },
                    text = { Text(stringResource(it)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearSuccess() }) { Text(stringResource(Res.string.btn_ok)) }
                    }
                )
            }
        }
    }
}