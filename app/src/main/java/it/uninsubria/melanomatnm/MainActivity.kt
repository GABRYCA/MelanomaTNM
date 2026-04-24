package it.uninsubria.melanomatnm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.uninsubria.melanomatnm.model.*
import it.uninsubria.melanomatnm.ui.theme.MelanomaTNMTheme
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import it.uninsubria.melanomatnm.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.hypot
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Animazione di uscita dello Splash Screen (effetto shrink + fade)
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val zoomOutX = android.animation.ObjectAnimator.ofFloat(
                splashScreenView.iconView,
                android.view.View.SCALE_X,
                1f, 0.4f
            )
            val zoomOutY = android.animation.ObjectAnimator.ofFloat(
                splashScreenView.iconView,
                android.view.View.SCALE_Y,
                1f, 0.4f
            )
            val fadeOut = android.animation.ObjectAnimator.ofFloat(
                splashScreenView.view,
                android.view.View.ALPHA,
                1f, 0f
            )

            val animatorSet = android.animation.AnimatorSet()
            animatorSet.playTogether(zoomOutX, zoomOutY, fadeOut)
            animatorSet.duration = 600L
            animatorSet.interpolator = android.view.animation.AnticipateInterpolator()
            animatorSet.addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    splashScreenView.remove()
                }
            })
            animatorSet.start()
        }

        setContent {
            val viewModel: MelanomaViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            // Stati per la gestione della transizione "Liquid Reveal" (Circular Reveal)
            var themeState by remember { mutableStateOf(isDarkMode) }
            var previousThemeState by remember { mutableStateOf(isDarkMode) }
            var isAnimating by remember { mutableStateOf(false) }

            val revealProgress = animateFloatAsState(
                targetValue = if (isAnimating) 1f else 0f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing),
                finishedListener = {
                    if (it == 1f) {
                        previousThemeState = themeState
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
                // Livello Inferiore: Il tema precedente (o quello corrente se non stiamo animando)
                MelanomaTNMTheme(darkTheme = if (isAnimating) previousThemeState else isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MainContent(viewModel)
                    }
                }

                if (isAnimating) {
                    // Livello Superiore: Il nuovo tema che viene rivelato con un cerchio espandibile
                    MelanomaTNMTheme(darkTheme = themeState) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    // Punto di origine: l'angolo in alto a destra (dove c'è il pulsante del tema)
                                    val center = Offset(size.width - 48.dp.toPx(), 48.dp.toPx())
                                    val maxRadius = hypot(
                                        max(center.x, size.width - center.x),
                                        max(center.y, size.height - center.y)
                                    )
                                    clipPath(Path().apply {
                                        addOval(Rect(center, maxRadius * revealProgress.value))
                                    }) {
                                        this@drawWithContent.drawContent()
                                    }
                                },
                            color = MaterialTheme.colorScheme.background
                        ) {
                            MainContent(viewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(viewModel: MelanomaViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val errorResId by viewModel.errorMessageResId.collectAsState()
    val successResId by viewModel.successMessageResId.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    // ANIMAZIONI PER SFONDO VIVO (Mesh Gradient)
    val infiniteTransition = rememberInfiniteTransition(label = "blobs")
    
    // Animazione Blob 1 (Primario)
    val blob1OffsetX by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "blob1X"
    )
    val blob1OffsetY by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "blob1Y"
    )

    // Animazione Blob 2 (Secondario/Accento)
    val blob2OffsetX by infiniteTransition.animateFloat(
        initialValue = 200f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "blob2X"
    )
    val blob2OffsetY by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "blob2Y"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            // TopAppBar rimossa per un look più moderno e pulito. 
            // Il titolo e la navigazione sono gestiti internamente alle schermate o tramite la bottom bar.
        }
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
            // Primario (In alto a sinistra, movimento lento)
            Box(
                modifier = Modifier
                    .size(450.dp)
                    .offset(x = blob1OffsetX.dp - 100.dp, y = blob1OffsetY.dp - 100.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.08f), 
                        CircleShape
                    )
                    .blur(80.dp)
            )

            // Secondario (In basso a destra, movimento incrociato)
            Box(
                modifier = Modifier
                    .size(400.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = blob2OffsetX.dp, y = blob2OffsetY.dp)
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
                    if (targetState is Screen.Calculator) {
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
                Box(modifier = Modifier.fillMaxSize().padding(top = 100.dp)) { // Padding per il titolo fisso
                    when (screen) {
                        is Screen.Calculator -> CalculatorScreen(viewModel)
                        is Screen.PatientsList -> PatientsListScreen(viewModel)
                        is Screen.PatientHistory -> PatientHistoryScreen(viewModel, screen.patient)
                    }
                }
            }

            // Header Fisso trasparente con tasto indietro
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Tasto Indietro (appare solo se non siamo in Calculator)
                    AnimatedVisibility(
                        visible = currentScreen !is Screen.Calculator,
                        enter = fadeIn() + slideInHorizontally(),
                        exit = fadeOut() + slideOutHorizontally()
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
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Insubria P.D.D.M.",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "MelanomaTNM",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Fascia sfocata in fondo (effetto Glassmorphism esterno)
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

            // Barra di navigazione
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ModernBottomBar(viewModel)
            }

            // Dialoghi
            errorResId?.let {
                AlertDialog(
                    onDismissRequest = { viewModel.clearError() },
                    title = { Text(stringResource(R.string.title_error)) },
                    text = { Text(stringResource(it)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearError() }) { Text(stringResource(R.string.btn_ok)) }
                    }
                )
            }

            successResId?.let {
                AlertDialog(
                    onDismissRequest = { viewModel.clearSuccess() },
                    title = { Text(stringResource(R.string.title_success)) },
                    text = { Text(stringResource(it)) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearSuccess() }) { Text(stringResource(R.string.btn_ok)) }
                    }
                )
            }
        }
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    // Rileviamo se il tema è scuro controllando la luminosità del background attuale
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            // Nero trasparente bilanciato per effetto vetro scuro (non troppo coprente)
            .background(
                color = if (isDark) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 0.5.dp,
                // Bordo leggermente più vivo in Dark Mode per l'effetto riflesso del vetro
                color = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun CalculatorScreen(viewModel: MelanomaViewModel) {
    val name by viewModel.patientName.collectAsState()
    val surname by viewModel.patientSurname.collectAsState()
    val breslow by viewModel.breslowInput.collectAsState()
    val ulcerazione by viewModel.ulcerazioneInput.collectAsState()
    val linfonodi by viewModel.linfonodiInput.collectAsState()
    val rilevazione by viewModel.rilevazioneInput.collectAsState()
    val inTransit by viewModel.inTransitInput.collectAsState()
    val metastasiDistanza by viewModel.metastasiDistanzaInput.collectAsState()
    val sedeMetastasi by viewModel.sedeMetastasiInput.collectAsState()
    val ldhElevato by viewModel.ldhElevatoInput.collectAsState()
    val result by viewModel.stagingResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header paziente
        GlassCard {
            SectionHeader(Icons.Default.Person, stringResource(R.string.title_patient_info))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModernTextField(
                    value = name,
                    onValueChange = { viewModel.patientName.value = it },
                    label = stringResource(R.string.label_name),
                    modifier = Modifier.weight(1f)
                )
                ModernTextField(
                    value = surname,
                    onValueChange = { viewModel.patientSurname.value = it },
                    label = stringResource(R.string.label_surname),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sezione T
        GlassCard {
            SectionHeader(Icons.Default.Info, stringResource(R.string.title_primary_parameters))
            ModernTextField(
                value = breslow,
                onValueChange = { viewModel.breslowInput.value = it },
                label = stringResource(R.string.label_breslow),
                keyboardType = KeyboardType.Decimal
            )
            ModernSwitch(
                checked = ulcerazione,
                onCheckedChange = { viewModel.ulcerazioneInput.value = it },
                label = stringResource(R.string.label_ulceration)
            )
        }

        // Sezione N
        GlassCard {
            SectionHeader(
                Icons.AutoMirrored.Filled.List,
                stringResource(R.string.title_nodal_parameters)
            )
            ModernTextField(
                value = linfonodi,
                onValueChange = { viewModel.linfonodiInput.value = it },
                label = stringResource(R.string.label_nodes_count),
                keyboardType = KeyboardType.Number
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernChip(
                    selected = rilevazione == RilevazioneLinfonodi.PATOLOGICA,
                    onClick = {
                        viewModel.rilevazioneInput.value = RilevazioneLinfonodi.PATOLOGICA
                    },
                    label = stringResource(R.string.label_pathological),
                    modifier = Modifier.weight(1f)
                )
                ModernChip(
                    selected = rilevazione == RilevazioneLinfonodi.CLINICA,
                    onClick = { viewModel.rilevazioneInput.value = RilevazioneLinfonodi.CLINICA },
                    label = stringResource(R.string.label_clinical),
                    modifier = Modifier.weight(1f)
                )
            }
            ModernCheckbox(
                checked = inTransit,
                onCheckedChange = { viewModel.inTransitInput.value = it },
                label = stringResource(R.string.label_in_transit)
            )
        }

        // Sezione M
        GlassCard {
            SectionHeader(Icons.Default.Public, stringResource(R.string.title_distant_metastasis))
            ModernSwitch(
                checked = metastasiDistanza,
                onCheckedChange = { viewModel.metastasiDistanzaInput.value = it },
                label = stringResource(R.string.label_distant_metastasis_present)
            )

            if (metastasiDistanza) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SedeMetastasi.entries.forEach { sede ->
                        ModernChip(
                            selected = sedeMetastasi == sede,
                            onClick = { viewModel.sedeMetastasiInput.value = sede },
                            label = stringResource(sede.toResId())
                        )
                    }
                }
                ModernCheckbox(
                    checked = ldhElevato,
                    onCheckedChange = { viewModel.ldhElevatoInput.value = it },
                    label = stringResource(R.string.label_ldh_elevated)
                )
            }
        }

        // Pulsante (con action)
        Button(
            onClick = { viewModel.calcolaStadio() },
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(
                    12.dp,
                    RoundedCornerShape(35.dp),
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary
                ),
            shape = RoundedCornerShape(35.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                stringResource(R.string.btn_calculate),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
        }

        result?.let {
            ResultDisplay(it)
            Button(
                onClick = { viewModel.salvaPaziente() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Text(
                    stringResource(R.string.btn_save_patient),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        singleLine = true
    )
}

@Composable
fun ModernSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ModernCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                alpha = 0.2f
            )
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
fun ResultDisplay(res: StagingResult) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ),
                RoundedCornerShape(32.dp)
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                RoundedCornerShape(32.dp)
            )
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(R.string.label_staging_report),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                stringResource(
                    R.string.label_stage,
                    res.stadioComplessivoResId?.let { stringResource(it) } ?: res.stadioComplessivo
                    ?: ""),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                stringResource(R.string.label_tnm, res.categoriaT, res.categoriaN, res.categoriaM),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Sezione Spiegazione
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.title_explanation),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                val explanations = (res.explanationT + res.explanationN + res.explanationM)
                if (explanations.isNotEmpty()) {
                    explanations.forEach { msgId ->
                        Text(
                            stringResource(R.string.label_bullet_item, stringResource(msgId)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

            Text(
                stringResource(
                    R.string.label_follow_up,
                    res.followUpResId?.let { stringResource(it) } ?: ""),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PatientsListScreen(viewModel: MelanomaViewModel) {
    val patients by viewModel.patientsList.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(patients) { patient ->
            GlassCard(modifier = Modifier.clickable {
                viewModel.navigateTo(
                    Screen.PatientHistory(
                        patient
                    )
                )
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                CircleShape
                            ), contentAlignment = Alignment.Center
                    ) {
                        Text(
                            patient.surname.take(1),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${patient.surname} ${patient.name}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            stringResource(
                                R.string.label_stage,
                                patient.history.lastOrNull()?.result?.stadioComplessivo
                                    ?: stringResource(R.string.label_not_available)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PatientHistoryScreen(viewModel: MelanomaViewModel, patient: Patient) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                stringResource(R.string.label_clinical_history),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${patient.surname} ${patient.name}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        items(patient.history.sortedByDescending { it.timestamp }) { record ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        dateFormat.format(record.timestamp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    IconButton(
                        onClick = { viewModel.deleteRecord(patient, record) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    record.result.stadioComplessivo ?: stringResource(R.string.label_not_available),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    stringResource(
                        R.string.label_tnm,
                        record.result.categoriaT,
                        record.result.categoriaN,
                        record.result.categoriaM
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { viewModel.loadRecord(record, patient) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.1f
                        )
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                ) {
                    Text(
                        stringResource(R.string.btn_load),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

fun SedeMetastasi.toResId(): Int = when (this) {
    SedeMetastasi.CUTE_LONTANA -> R.string.site_skin
    SedeMetastasi.POLMONE -> R.string.site_lung
    SedeMetastasi.VISCERALE -> R.string.site_visceral
    SedeMetastasi.SNC -> R.string.site_snc
}

@Composable
fun ModernBottomBar(viewModel: MelanomaViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    val isHome = currentScreen is Screen.Calculator
    val isList = currentScreen !is Screen.Calculator

    // Animazione del colore di sfondo solido (come richiesto)
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isDark -> Color(0xFF1A1A1A) // Grigio scurissimo solido
            isHome -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = tween(500),
        label = "barBackground"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Struttura principale solida
        Surface(
            modifier = Modifier
                .width(210.dp) // Ridotta la larghezza da 260 a 210
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            color = backgroundColor,
            border = BorderStroke(
                0.5.dp,
                if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f)
            ),
            shadowElevation = 15.dp
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val maxWidth = maxWidth
                val itemWidth = maxWidth / 3

                // Pallino Liquido (Background animato)
                val targetTargetX = if (isHome) itemWidth else itemWidth * 2
                
                val animX by animateDpAsState(
                    targetValue = targetTargetX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "liquidX"
                )

                // L'indicatore "Liquido" che segue l'icona
                Box(
                    modifier = Modifier
                        .offset(x = animX)
                        .size(itemWidth, 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                (if (isDark) Color.White else MaterialTheme.colorScheme.surface).copy(alpha = 0.15f),
                                CircleShape
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. TEMA (Sinistra)
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { viewModel.toggleDarkMode() }) {
                            Icon(
                                if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null,
                                tint = if (isDark) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // 2. HOME (Centro)
                    val homeScale by animateFloatAsState(if (isHome) 1.2f else 1f, label = "homeScale")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.navigateTo(Screen.Calculator) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null,
                            tint = if (isHome) (if (isDark) Color.White else MaterialTheme.colorScheme.primary) else (if (isDark) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer(scaleX = homeScale, scaleY = homeScale)
                        )
                    }

                    // 3. STORICO (Destra)
                    val listScale by animateFloatAsState(if (isList) 1.2f else 1f, label = "listScale")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.navigateTo(Screen.PatientsList) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = null,
                            tint = if (isList) (if (isDark) Color.White else MaterialTheme.colorScheme.primary) else (if (isDark) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer(scaleX = listScale, scaleY = listScale)
                        )
                    }
                }
            }
        }
    }
}
