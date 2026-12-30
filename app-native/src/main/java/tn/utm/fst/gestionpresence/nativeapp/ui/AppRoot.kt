package tn.utm.fst.gestionpresence.nativeapp.ui

import kotlinx.coroutines.launch
import tn.utm.fst.gestionpresence.nativeapp.ui.components.showBiometricPrompt
import tn.utm.fst.gestionpresence.nativeapp.ui.components.biometricAvailable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.scaleIn
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale
import tn.utm.fst.gestionpresence.nativeapp.BuildConfig
import tn.utm.fst.gestionpresence.nativeapp.R
import tn.utm.fst.gestionpresence.nativeapp.core.model.AcademicClass
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceDraft
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceRecord
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceStatus
import tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.ReportSummary
import tn.utm.fst.gestionpresence.nativeapp.core.model.Student
import tn.utm.fst.gestionpresence.nativeapp.core.model.TeachingSession
import tn.utm.fst.gestionpresence.nativeapp.data.repository.RepositoryData
import tn.utm.fst.gestionpresence.nativeapp.data.repository.S2_DAYS
import tn.utm.fst.gestionpresence.nativeapp.feature.main.AppScreen
import tn.utm.fst.gestionpresence.nativeapp.feature.main.MainUiState
import tn.utm.fst.gestionpresence.nativeapp.feature.main.MainViewModel
import tn.utm.fst.gestionpresence.nativeapp.ui.components.AnimatedWaves
import tn.utm.fst.gestionpresence.nativeapp.ui.components.WaveLayer
import tn.utm.fst.gestionpresence.nativeapp.ui.components.WaveLine
import tn.utm.fst.gestionpresence.nativeapp.ui.theme.Uphf
import tn.utm.fst.gestionpresence.nativeapp.ui.theme.UphfTheme

/* ------------------------------------------------------------------ */
/*  Outils                                                              */
/* ------------------------------------------------------------------ */

/** Limite entre les deux semestres ; le début réel du S2 est réglable (Gestion du S2 → Générer & PDF). */
private const val S2_START = "2026-12-12"
/** LPC3 : dernière séance de TP le 26/11/2026, examen le 10/12/2026, pas de LPC3 au S2. */
private const val LPC3_EXAM = "2026-12-10"
private val FR = Locale.FRENCH

private fun classOf(groupName: String): String = groupName.replace(Regex("-G\\d+$"), "")
private fun groupOf(groupName: String): Int? = Regex("-G(\\d+)$").find(groupName)?.groupValues?.get(1)?.toIntOrNull()
private fun semesterOf(date: String): String = if (date >= S2_START) "S2" else "S1"
private fun fmt(date: String): String = runCatching { val d = LocalDate.parse(date.take(10)); "%02d/%02d/%04d".format(d.dayOfMonth, d.monthValue, d.year) }.getOrDefault(date)
private fun shortDate(date: String): String = fmt(date).take(5)
private fun dayName(date: String): String = runCatching { LocalDate.parse(date.take(10)).dayOfWeek.getDisplayName(TextStyle.FULL, FR).replaceFirstChar { it.uppercase() } }.getOrDefault("")
private fun shortName(name: String?): String = (name ?: "—").removePrefix("Dr. ").removePrefix("Dr ")
private val MONTHS_FR = listOf("Janvier","Février","Mars","Avril","Mai","Juin","Juillet","Août","Septembre","Octobre","Novembre","Décembre")
private fun monthName(ym: String): String = MONTHS_FR.getOrElse((ym.drop(5).take(2).toIntOrNull() ?: 1) - 1) { ym }
private fun today(): String = LocalDate.now().toString()
private fun currentSemester(): String = semesterOf(today())
private fun initials(name: String): String = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" }

private data class Tally(val total: Int, val present: Int, val absent: Int, val late: Int, val justified: Int, val makeup: Int) {
    val rate: Float get() = if (total == 0) 0f else 100f * (present + late) / total
}

private fun tally(records: List<AttendanceRecord>) = Tally(
    total = records.size,
    present = records.count { it.status == AttendanceStatus.PRESENT },
    absent = records.count { it.status == AttendanceStatus.ABSENT },
    late = records.count { it.status == AttendanceStatus.LATE },
    justified = records.count { it.status == AttendanceStatus.JUSTIFIED },
    makeup = records.count { it.makeupDate != null }
)

private fun statusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> Uphf.Good
    AttendanceStatus.ABSENT -> Uphf.Bad
    AttendanceStatus.LATE -> Uphf.Late
    AttendanceStatus.JUSTIFIED -> Uphf.Justified
}

private fun statusShort(status: AttendanceStatus): String = when (status) {
    AttendanceStatus.PRESENT -> "P"
    AttendanceStatus.ABSENT -> "A"
    AttendanceStatus.LATE -> "R"
    AttendanceStatus.JUSTIFIED -> "J"
}

private fun RepositoryData.className(classId: String): String = classById[classId]?.name ?: "Classe"
private fun RepositoryData.classNames(): List<String> = classes.map { classOf(it.name) }.distinct().sortedWith(compareBy({ !it.startsWith("MPI") }, { it }))
/** Vrai si la vue ne contient que la filière LPC3 (aucun S2 pour elle). */
private fun RepositoryData.onlyLpc3(): Boolean = classes.isNotEmpty() && classes.all { it.name.startsWith("LPC3") }
private fun RepositoryData.teacher(id: String?): String = id?.let { teacherNames[it] } ?: "—"

/* ------------------------------------------------------------------ */
/*  Racine                                                              */
/* ------------------------------------------------------------------ */

@Composable
fun AppRoot(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    UphfTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Uphf.Background) {
            Box(modifier = Modifier.fillMaxSize()) {
                val kind = when (state.screen) {
                    AppScreen.LOCKED -> 3
                    AppScreen.LOGIN -> 0
                    AppScreen.MFA_ENROLL, AppScreen.MFA_CHALLENGE -> 1
                    else -> 2
                }
                AnimatedContent(targetState = kind, transitionSpec = { (fadeIn(tween(240)) + scaleIn(tween(280), initialScale = 0.98f)) togetherWith fadeOut(tween(120)) }, label = "root") { k ->
                    when (k) {
                        // Écrans de connexion : à l'écart de la barre d'état et de la barre de navigation (bord à bord).
                        0 -> Box(Modifier.fillMaxSize().background(Uphf.Background).safeDrawingPadding()) { LoginScreen(state, viewModel) }
                        1 -> Box(Modifier.fillMaxSize().background(Uphf.Background).safeDrawingPadding()) { MfaScreen(state, viewModel) }
                        3 -> Box(Modifier.fillMaxSize().background(Uphf.Background).safeDrawingPadding()) { LockScreen(state, viewModel) }
                        else -> MainShell(state, viewModel)
                    }
                }
                if (state.loading) {
                    if (state.data == null) {
                        // Squelette animé (forme de l'accueil) au lieu d'un simple indicateur.
                        Surface(color = Uphf.Background, modifier = Modifier.fillMaxSize()) { LoadingSkeleton() }
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter), color = Uphf.Teal, trackColor = Uphf.TealSoft)
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Connexion                                                           */
/* ------------------------------------------------------------------ */

@Composable
private fun LoginScreen(state: MainUiState, viewModel: MainViewModel) {
    var role by rememberSaveable { mutableStateOf("teacher") }
    var identifier by rememberSaveable { mutableStateOf("") }
    var credential by rememberSaveable { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(Uphf.Background)) {
        AnimatedWaves(
            modifier = Modifier.align(Alignment.BottomCenter),
            height = 170.dp,
            layers = listOf(
                WaveLayer(Uphf.Ochre.copy(alpha = 0.30f), 0.10f, 520f, 1.0f, 0.42f),
                WaveLayer(Uphf.Teal.copy(alpha = 0.55f), 0.12f, 680f, -1.3f, 0.55f),
                WaveLayer(Uphf.Title, 0.09f, 820f, 0.8f, 0.72f)
            ),
            durationMillis = 11000
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                LogoTile(R.drawable.utm_logo, 76.dp)
                LogoTile(R.drawable.fst_logo, 128.dp)
            }
            Spacer(Modifier.height(22.dp))
            Text("Gestion de Présence des TP", style = MaterialTheme.typography.headlineMedium, color = Uphf.Title, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("Faculté des Sciences de Tunis", color = Uphf.Title, fontWeight = FontWeight.SemiBold)
            Text("Université de Tunis El Manar", color = Uphf.Text)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                WaveLine(Uphf.Teal, Modifier.width(36.dp))
                Text("  Année universitaire 2026/2027  ", color = Uphf.Ochre, fontWeight = FontWeight.Bold)
                WaveLine(Uphf.Teal, Modifier.width(36.dp))
            }
            Spacer(Modifier.height(22.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Uphf.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
            ) {
                Box(Modifier.fillMaxWidth().height(5.dp).background(Uphf.Teal))
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Uphf.Teal), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Connexion sécurisée", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                            Text("Mêmes identifiants que le site", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
                        }
                    }
                    Segmented(listOf("teacher" to "Enseignant", "admin" to "Administrateur"), role) { role = it }
                    OutlinedTextField(identifier, { identifier = it }, label = { Text("Identifiant") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        credential, { credential = it }, label = { Text("Mot de passe ou PIN") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Notice(state, padded = false)
                    Button(
                        onClick = { viewModel.login(identifier.trim(), credential, role) },
                        enabled = identifier.isNotBlank() && credential.isNotBlank() && state.online,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Default.Lock, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Se connecter", fontWeight = FontWeight.Bold)
                    }
                    if (!state.online) OfflineCard()
                }
            }
            Spacer(Modifier.height(150.dp))
        }
    }
}

@Composable
private fun LockScreen(state: MainUiState, viewModel: MainViewModel) {
    val context = LocalContext.current
    var failure by remember { mutableStateOf<String?>(null) }
    val ask = {
        showBiometricPrompt(context, "Présence FST", "Déverrouillez pour ouvrir l’application",
            onSuccess = { failure = null; viewModel.unlocked() },
            onFailure = { failure = it })
    }
    LaunchedEffect(Unit) { ask() }
    Box(Modifier.fillMaxSize().background(Uphf.Background)) {
        AnimatedWaves(
            modifier = Modifier.align(Alignment.BottomCenter), height = 170.dp,
            layers = listOf(
                WaveLayer(Uphf.Ochre.copy(alpha = 0.30f), 0.10f, 520f, 1.0f, 0.42f),
                WaveLayer(Uphf.Teal.copy(alpha = 0.55f), 0.12f, 680f, -1.3f, 0.55f),
                WaveLayer(Uphf.Title, 0.09f, 820f, 0.8f, 0.72f)
            )
        )
        Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            LogoTile(R.drawable.fst_logo, 128.dp)
            Spacer(Modifier.height(26.dp))
            Box(
                Modifier.size(96.dp).clip(CircleShape).background(Uphf.TealSoft).clickable { ask() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Fingerprint, contentDescription = "Déverrouiller", tint = Uphf.Teal, modifier = Modifier.size(56.dp)) }
            Spacer(Modifier.height(16.dp))
            Text("Touchez pour déverrouiller", style = MaterialTheme.typography.titleLarge, color = Uphf.Title)
            Text("Empreinte, visage ou code du téléphone", color = Uphf.Muted)
            failure?.let { Text(it, color = Uphf.Bad, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp)) }
            Notice(state, padded = false)
            Spacer(Modifier.height(18.dp))
            TextButton(onClick = viewModel::usePassword) { Text("Utiliser l’identifiant et le mot de passe", color = Uphf.Teal) }
            Spacer(Modifier.height(140.dp))
        }
    }
}

@Composable
private fun BiometricOffer(viewModel: MainViewModel) {
    val context = LocalContext.current
    if (!biometricAvailable(context)) { LaunchedEffect(Unit) { viewModel.dismissBiometricOffer() }; return }
    AlertDialog(
        onDismissRequest = viewModel::dismissBiometricOffer,
        icon = { Icon(Icons.Default.Fingerprint, null, tint = Uphf.Teal, modifier = Modifier.size(40.dp)) },
        title = { Text("Connexion par empreinte", color = Uphf.Title) },
        text = { Text("À la prochaine ouverture, votre empreinte (ou votre visage, ou le code du téléphone) suffira : plus besoin de saisir le mot de passe.", color = Uphf.Text) },
        confirmButton = {
            Button(onClick = {
                showBiometricPrompt(context, "Activer l’empreinte", "Confirmez avec votre empreinte",
                    onSuccess = { viewModel.setBiometric(true) }, onFailure = { if (it != null) viewModel.dismissBiometricOffer() })
            }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal)) { Text("Activer") }
        },
        dismissButton = { TextButton(onClick = viewModel::dismissBiometricOffer) { Text("Plus tard") } },
        containerColor = Uphf.Surface
    )
}

@Composable
private fun LogoTile(res: Int, width: androidx.compose.ui.unit.Dp) {
    Card(colors = CardDefaults.cardColors(containerColor = Uphf.Surface), elevation = CardDefaults.cardElevation(3.dp), shape = RoundedCornerShape(24.dp)) {
        Image(painterResource(res), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.padding(8.dp).width(width).height(76.dp))
    }
}

@Composable
private fun MfaScreen(state: MainUiState, viewModel: MainViewModel) {
    var code by rememberSaveable { mutableStateOf("") }
    val enrolling = state.screen == AppScreen.MFA_ENROLL
    Column(
        modifier = Modifier.fillMaxSize().background(Uphf.Background).verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Uphf.TealSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Security, null, tint = Uphf.Teal, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(if (enrolling) "Activer la double authentification" else "Double authentification", style = MaterialTheme.typography.headlineSmall, color = Uphf.Title, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        if (enrolling) {
            Text("Ajoutez un compte dans votre application d’authentification avec la clé ci-dessous, puis saisissez le code généré.", textAlign = TextAlign.Center, color = Uphf.Text)
            state.mfaEnrollment?.let { enrollment ->
                InfoCard(Modifier.padding(vertical = 14.dp)) {
                    Text("Clé secrète", fontWeight = FontWeight.Bold, color = Uphf.Title)
                    Text(enrollment.secret, color = Uphf.Teal)
                }
            }
        } else {
            Text("Saisissez le code à 6 chiffres de votre application d’authentification.", textAlign = TextAlign.Center, color = Uphf.Text)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            code, { if (it.length <= 6) code = it.filter(Char::isDigit) }, label = { Text("Code à 6 chiffres") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth()
        )
        Notice(state, padded = false)
        Button(onClick = { viewModel.verifyMfa(code) }, enabled = code.length == 6 && state.online, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(50.dp)) {
            Text(if (enrolling) "Activer" else "Vérifier", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = viewModel::cancelMfa, modifier = Modifier.padding(top = 6.dp)) { Text("Annuler et se déconnecter") }
    }
}

/* ------------------------------------------------------------------ */
/*  Coquille principale                                                 */
/* ------------------------------------------------------------------ */

private data class Tab(val screen: AppScreen, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab(AppScreen.HOME, "Accueil", Icons.Default.Home),
    Tab(AppScreen.SESSIONS, "Séances", Icons.Default.Event),
    Tab(AppScreen.PLANNING, "Planning", Icons.Default.CalendarMonth),
    Tab(AppScreen.STUDENTS, "Étudiants", Icons.Default.People),
    Tab(AppScreen.MORE, "Plus", Icons.Default.MoreHoriz)
)

private fun tabOf(screen: AppScreen): AppScreen = when (screen) {
    AppScreen.ATTENDANCE -> AppScreen.SESSIONS
    AppScreen.MAKEUP -> AppScreen.HOME
    AppScreen.STUDENT_DETAIL -> AppScreen.STUDENTS
    AppScreen.CLASSES, AppScreen.TIMETABLE, AppScreen.TEACHERS, AppScreen.REPORTS, AppScreen.ADMIN, AppScreen.ACCOUNT, AppScreen.STATS, AppScreen.S2_ADMIN, AppScreen.SWAP, AppScreen.EXPORT, AppScreen.ACCOUNTS, AppScreen.REPORT_PDF, AppScreen.S1_CONFIG, AppScreen.S2_TEACHERS, AppScreen.HELP, AppScreen.NOTICES -> AppScreen.MORE
    else -> screen
}

private fun backOf(screen: AppScreen): AppScreen? = when (screen) {
    AppScreen.ATTENDANCE -> AppScreen.SESSIONS
    AppScreen.MAKEUP -> AppScreen.HOME
    AppScreen.STUDENT_DETAIL -> AppScreen.STUDENTS
    AppScreen.CLASSES, AppScreen.TIMETABLE, AppScreen.TEACHERS, AppScreen.REPORTS, AppScreen.ADMIN, AppScreen.ACCOUNT, AppScreen.STATS, AppScreen.S2_ADMIN, AppScreen.SWAP, AppScreen.EXPORT, AppScreen.ACCOUNTS, AppScreen.REPORT_PDF, AppScreen.S1_CONFIG, AppScreen.S2_TEACHERS, AppScreen.HELP, AppScreen.NOTICES -> AppScreen.MORE
    else -> null
}

@Composable
private fun MainShell(fullState: MainUiState, viewModel: MainViewModel) {
    var module by rememberSaveable { mutableStateOf("PHY") }
    val full = fullState.data
    // Sections séparées : MPI1 · PC1, LPC3, et chaque autre espace (LPHE1, LPC1…).
    val modules = remember(full) { full?.modules().orEmpty() }
    if (full != null && modules.isNotEmpty() && modules.none { it.first == module }) module = modules.first().first
    val scoped = remember(full, module) { full?.forModule(module) }
    val state = remember(fullState, scoped) { fullState.copy(data = scoped) }
    val current = tabOf(state.screen)
    // Geste « retour » d'Android : revient à l'écran précédent de l'application au lieu de la fermer.
    BackHandler(enabled = state.screen != AppScreen.HOME) { viewModel.navigate(backOf(state.screen) ?: AppScreen.HOME) }
    Scaffold(
        containerColor = Uphf.Background,
        topBar = { TopBar(state, viewModel, module, modules.takeIf { it.size > 1 }.orEmpty()) { module = it } },
        bottomBar = { FloatingTabBar(current) { viewModel.navigate(it) } }
    ) { padding ->
        if (state.offerBiometric) BiometricOffer(viewModel)
        UpdateChecker()
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (!state.online) OfflineCard()
            Notice(state)
            // Chaque écran garde sa position de défilement quand on y revient (comme One UI).
            val saveable = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
            AnimatedContent(
                targetState = state.screen,
                transitionSpec = { Motion.screens(this) },
                label = "screen"
            ) { screen ->
                saveable.SaveableStateProvider(screen.name) {
                Box(Modifier.fillMaxSize()) {
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(state, viewModel)
                        AppScreen.SESSIONS -> SessionsScreen(state, viewModel)
                        AppScreen.ATTENDANCE -> AttendanceScreen(state, viewModel)
                        AppScreen.PLANNING -> PlanningScreen(state, viewModel)
                        AppScreen.STUDENTS -> StudentsScreen(state, viewModel)
                        AppScreen.STUDENT_DETAIL -> StudentDetailScreen(state, viewModel)
                        AppScreen.STATS -> StatsScreen(state)
                        AppScreen.MORE -> MoreScreen(state, viewModel)
                        AppScreen.CLASSES -> ClassesScreen(state, viewModel)
                        AppScreen.TIMETABLE -> TimetableScreen(state)
                        AppScreen.TEACHERS -> TeachersScreen(state)
                        AppScreen.REPORTS -> ReportsScreen(state)
                        AppScreen.ADMIN -> AdminScreen(state, viewModel)
                        AppScreen.ACCOUNT -> AccountScreen(state, viewModel)
                        AppScreen.S2_ADMIN -> S2AdminScreen(state, viewModel)
                        AppScreen.SWAP -> SwapScreen(state, viewModel)
                        AppScreen.EXPORT -> ExportScreen(state, viewModel)
                        AppScreen.ACCOUNTS -> AccountsScreen(state, viewModel)
                        AppScreen.REPORT_PDF -> ReportPdfScreen(state)
                        AppScreen.S1_CONFIG -> S1ConfigScreen(state, viewModel)
                        AppScreen.S2_TEACHERS -> S2TeachersScreen(state, viewModel)
                        AppScreen.HELP -> HelpScreen()
                        AppScreen.NOTICES -> NoticesEditorScreen(viewModel)
                        AppScreen.MAKEUP -> MakeupScreen(state, viewModel)
                        else -> Unit
                    }
                }
                }
            }
        }
    }
}

/** Barre d'onglets flottante (style One UI 9) : pilule blanche, onglet actif en bleu canard pâle. */
@Composable
private fun FloatingTabBar(current: AppScreen, onSelect: (AppScreen) -> Unit) {
    Box(Modifier.fillMaxWidth().background(Uphf.Background).navigationBarsPadding().padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .shadow(14.dp, RoundedCornerShape(50), ambientColor = Color(0x33192448), spotColor = Color(0x33192448))
                .clip(RoundedCornerShape(50)).background(Uphf.Surface).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            val haptic = LocalHapticFeedback.current
            TABS.forEach { tab ->
                val on = current == tab.screen
                val bg by animateColorAsState(if (on) Uphf.TealSoft else Color.Transparent, tween(220), label = "onglet")
                // Largeur de la pastille animée par un ressort (plus de saut), petite vibration au changement d'onglet.
                val padH by androidx.compose.animation.core.animateDpAsState(if (on) 14.dp else 8.dp,
                    androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow), label = "pastille")
                Column(
                    Modifier.clip(RoundedCornerShape(50)).background(bg)
                        .bounceClick { if (!on) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(tab.screen) }
                        .padding(horizontal = padH, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(tab.icon, contentDescription = null, tint = if (on) Uphf.Teal else Uphf.Muted, modifier = Modifier.size(22.dp))
                    Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.SemiBold, color = if (on) Uphf.Teal else Uphf.Muted)
                }
            }
        }
    }
}

@Composable
private fun TopBar(state: MainUiState, viewModel: MainViewModel, module: String?, modules: List<Pair<String, String>>, onModule: (String) -> Unit) {
    // Bandeau bleu nuit (palette du laboratoire) : icônes de la barre d'état en blanc tant qu'il est affiché.
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(Uphf.dark) {
        val window = (view.context as? android.app.Activity)?.window
        val ctl = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        ctl?.isAppearanceLightStatusBars = false
        onDispose { ctl?.isAppearanceLightStatusBars = !Uphf.dark }
    }
    Column(Modifier.fillMaxWidth().background(Uphf.Background)) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)).background(Uphf.Band).statusBarsPadding().padding(bottom = 6.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = if (backOf(state.screen) == null) 18.dp else 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            val back = backOf(state.screen)
            if (back != null) {
                IconButton(onClick = { viewModel.navigate(back) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Uphf.OnBand) }
            } else {
                Spacer(Modifier.width(10.dp))
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White).padding(horizontal = 6.dp, vertical = 3.dp)) {
                    Image(painterResource(R.drawable.fst_logo), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.height(26.dp).width(46.dp))
                }
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                // Grand titre (One UI) sur les écrans principaux, titre moyen sur les écrans de détail.
                Text(screenTitle(state.screen), style = if (back == null && state.screen != AppScreen.HOME) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge, color = Uphf.OnBand, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${shortName(state.profile?.fullName)} · ${currentSemester()} · ${modules.firstOrNull { it.first == module && it.first != "PHY" }?.second ?: "2026/2027"}", style = MaterialTheme.typography.bodySmall, color = Uphf.OnBandMuted, maxLines = 1)
            }
            IconButton(onClick = viewModel::refresh, enabled = state.online) { Icon(Icons.Default.Refresh, contentDescription = "Actualiser", tint = Uphf.OnBand) }
        }
    }
        if (module != null && modules.size > 1 && state.screen != AppScreen.ATTENDANCE && state.screen != AppScreen.STUDENT_DETAIL) {
            if (modules.size <= 3) Segmented(modules, module, Modifier.padding(horizontal = 14.dp, vertical = 4.dp), onModule)
            else Box(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) { ChipRow(modules, module, onModule) }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/* ------------------------------------------------------------------ */
/*  Éléments communs                                                    */
/* ------------------------------------------------------------------ */

@Composable
private fun Segmented(options: List<Pair<String, String>>, selected: String, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(if (Uphf.dark) Color(0xFF242B45) else Color(0xFFE6E7F2)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { (key, label) ->
            val on = key == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (on) Uphf.Surface else Color.Transparent).clickable { onSelect(key) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text(label, color = if (on) Uphf.Title else Uphf.Muted, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
        }
    }
}

@Composable
private fun ChipRow(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { (key, label) ->
            FilterChip(
                selected = key == selected,
                onClick = { onSelect(key) },
                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                shape = RoundedCornerShape(6.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Uphf.Teal, selectedLabelColor = Uphf.OnTeal, labelColor = Uphf.Title)
            )
        }
    }
}

@Composable
private fun InfoCard(modifier: Modifier = Modifier, accent: Color? = null, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val base = modifier.fillMaxWidth()
    Card(
        modifier = if (onClick != null) base.bounceClick(onClick = onClick) else base,
        colors = CardDefaults.cardColors(containerColor = Uphf.Surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        // Bloc One UI : blanc sur fond gris, sans contour ; la couleur d'accent devient une pastille.
        Row(Modifier.padding(start = if (accent != null) 16.dp else 0.dp)) {
            if (accent != null) Box(Modifier.padding(top = 22.dp).size(8.dp).clip(CircleShape).background(accent))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        }
    }
}

private val IntrinsicSizeFallback = 72.dp

@Composable
private fun SectionHeader(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Uphf.Title)
        WaveLine(Uphf.Teal, Modifier.width(84.dp).padding(top = 2.dp), height = 8.dp, animated = false)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Uphf.Muted, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun Tag(text: String, color: Color = Uphf.Teal) {
    Box(Modifier.background(color).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AnimatedBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 10.dp) {
    val animated by animateFloatAsState(targetValue = fraction.coerceIn(0f, 1f), animationSpec = tween(400), label = "bar")
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background((if (Uphf.dark) Color(0xFF26313A) else Color(0xFFE4E8EB)))) {
        Box(Modifier.fillMaxWidth(animated).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
private fun Kpi(value: String, label: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Uphf.Surface), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(14.dp)) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Uphf.Muted, maxLines = 2)
        }
    }
}

@Composable
private fun Notice(state: MainUiState, padded: Boolean = true) {
    val message = state.error ?: state.message ?: return
    val error = state.error != null
    Card(
        colors = CardDefaults.cardColors(containerColor = if (error) Uphf.BadSoft else Uphf.TealSoft),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = if (padded) 14.dp else 0.dp, vertical = 6.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (error) Icons.Default.Warning else Icons.Default.CheckCircle, null, tint = if (error) Uphf.Bad else Uphf.Teal)
            Spacer(Modifier.width(8.dp))
            Text(message, color = Uphf.Title)
        }
    }
}

@Composable
private fun OfflineCard() {
    Card(colors = CardDefaults.cardColors(containerColor = Uphf.BadSoft), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CloudOff, null, tint = Uphf.Bad)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Connexion Internet requise", fontWeight = FontWeight.Bold, color = Uphf.Title)
                Text("Reconnectez-vous au réseau pour consulter et enregistrer.", color = Uphf.Text)
            }
        }
    }
}

@Composable
private fun EmptyState(message: String, icon: ImageVector = Icons.Default.School) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(64.dp).clip(CircleShape).background(Uphf.TealSoft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Uphf.Teal, modifier = Modifier.size(32.dp)) }
            Spacer(Modifier.height(10.dp))
            Text(message, textAlign = TextAlign.Center, color = Uphf.Text)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Accueil                                                             */
/* ------------------------------------------------------------------ */

@Composable
private fun HomeScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Aucune donnée disponible.")
    val me = state.profile?.id
    val mine = remember(data, me) { data.sessions.filter { it.teacherId == me }.ifEmpty { if (state.isAdmin) data.sessions else emptyList() }.sortedByDescending { it.sessionDate } }
    val todays = remember(mine) { mine.filter { it.sessionDate == today() } }
    val mineIds = remember(mine) { mine.map { it.id }.toSet() }
    val t = remember(data, mineIds) { tally(mineIds.flatMap { id -> data.attendanceBySession[id].orEmpty() }.filter { semesterOf(data.sessionById[it.sessionId]?.sessionDate ?: today()) == currentSemester() }) }
    val upcoming = remember(data, me) { data.plan.filter { it.date >= today() }.flatMap { p -> p.slots.filter { it.teacherId == me }.map { p to it } }.take(3) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            // En-tête One UI : date, salutation en grand, puis la carte « Maintenant ».
            Column(Modifier.padding(start = 8.dp, top = 2.dp, bottom = 4.dp)) {
                Text("${dayName(today())} ${fmt(today())} · ${currentSemester()}", color = Uphf.Muted, fontWeight = FontWeight.Medium)
                Text("Bonjour, ${shortName(state.profile?.fullName)}", style = MaterialTheme.typography.headlineMedium, color = Uphf.Title)
            }
        }
        item { NowCard(data, me, todays, data.pendingS1(me, false) + data.pendingS2(me, false), viewModel) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kpi("${"%.0f".format(t.rate)} %", "présence (${currentSemester()})", Uphf.rateColor(t.rate), Icons.Default.HowToReg, Modifier.weight(1f))
                Box(Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).clickable { viewModel.navigate(AppScreen.MAKEUP) }) { Kpi("${t.absent}", "absences · à rattraper", Uphf.Bad, Icons.Default.Warning, Modifier.fillMaxWidth()) }
                Kpi("${mine.count { semesterOf(it.sessionDate) == currentSemester() }}", "séances", Uphf.Title, Icons.Default.Event, Modifier.weight(1f))
            }
        }
        item { NoticesCard(viewModel) }
        val todayPending = (data.pendingS1(me, false) + data.pendingS2(me, false)).filter { it.plan.date == today() }
        if (todays.isNotEmpty() || todayPending.isNotEmpty()) {
            item { SectionHeader("Aujourd’hui") }
            items(todayPending, key = { "plan-" + it.slot.id }) { x -> Box(Modifier.animateItem()) { PendingSlotCard(x, data, true, viewModel) } }
            val examToday = todays.filter { t -> data.lpc3ExamSessions().any { it.id == t.id } }
            if (examToday.isNotEmpty()) item { ExamCard(examToday, data, viewModel) }
            items(todays - examToday.toSet(), key = { it.id }) { s -> Box(Modifier.animateItem()) { SessionCard(s, data, viewModel) } }
        }
        if (upcoming.isNotEmpty()) {
            item { SectionHeader("Mes prochains TP (S2)") }
            items(upcoming, key = { (p, slot) -> "up-" + p.id + "-" + slot.groupNo }) { (p, slot) ->
                InfoCard(accent = Uphf.Ochre) {
                    Text("${dayName(p.date)} ${fmt(p.date)} · ${p.startTime}–${p.endTime}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                    Text("${p.className} · G${slot.groupNo}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                    Text("${slot.manipulation}${data.manipTitle(p.spaceId, slot.manipulation)?.let { " — $it" } ?: ""}${slot.room?.let { " · Salle $it" } ?: ""}", color = Uphf.Teal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item { SectionHeader("Dernières séances") }
        items(mine.filter { it.sessionDate <= today() }.take(6), key = { it.id }) { s -> SessionCard(s, data, viewModel) }
        if (mine.isEmpty()) item { EmptyState("Aucune séance à votre nom.", Icons.Default.Event) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun LoadingSkeleton() {
    val pulse = rememberInfiniteTransition(label = "squelette")
    val alpha by pulse.animateFloat(0.45f, 0.9f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha")
    val block = if (Uphf.dark) Color(0xFF242B45) else Color(0xFFE6E7F2)
    @Composable fun Bar(w: Float, h: Int, r: Int = 14) = Box(Modifier.fillMaxWidth(w).height(h.dp).clip(RoundedCornerShape(r.dp)).background(block.copy(alpha = alpha)))
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 22.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Bar(0.45f, 16); Bar(0.7f, 34)
        Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(28.dp)).background(Uphf.Teal.copy(alpha = alpha * 0.35f)))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { repeat(3) { Box(Modifier.weight(1f).height(84.dp).clip(RoundedCornerShape(24.dp)).background(block.copy(alpha = alpha))) } }
        Bar(1f, 76, 24); Bar(1f, 76, 24)
        Text("Connexion sécurisée…", color = Uphf.Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

/** « À rattraper » : étudiants avec 2 absences non rattrapées ou plus (semestre en cours), manipulations manquées
 *  et créneau proposé (même manipulation, autre groupe de la même classe, à partir d'aujourd'hui). */
@Composable
private fun MakeupScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Aucune donnée disponible.")
    val sem = currentSemester()
    data class Row2(val student: Student, val cls: String, val missed: List<Pair<String, String?>>, val suggestion: String?)
    val rows = remember(data, sem) {
        val abs = data.attendance.filter { it.status == AttendanceStatus.ABSENT && it.makeupDate == null }
            .mapNotNull { a -> data.sessionById[a.sessionId]?.let { s -> Triple(a, s, data.className(s.classId)) } }
            .filter { semesterOf(it.second.sessionDate) == sem }
        abs.groupBy { it.first.studentId }.filterValues { it.size >= 2 }.mapNotNull { (sid, list) ->
            val st = data.students.firstOrNull { it.id == sid } ?: return@mapNotNull null
            val missed = list.sortedBy { it.second.sessionDate }.map { (_, s, cn) ->
                val base = cn.substringBeforeLast("-G"); val g = cn.substringAfterLast("-G", "").toIntOrNull()
                val m = data.plan.firstOrNull { it.className == base && it.date == s.sessionDate }?.slots?.firstOrNull { it.groupNo == g }?.manipulation
                s.sessionDate to m
            }
            val cls = list.first().third
            val base = cls.substringBeforeLast("-G"); val g = cls.substringAfterLast("-G", "").toIntOrNull()
            val sug = missed.firstNotNullOfOrNull { (_, m) -> m?.let { mm ->
                data.plan.filter { it.className == base && it.date >= today() }.sortedBy { it.date }
                    .firstNotNullOfOrNull { p -> p.slots.firstOrNull { it.manipulation == mm && it.groupNo != g }?.let { sl ->
                        "${dayName(p.date).take(3)}. ${shortDate(p.date)} · ${p.startTime.take(5)} · G${sl.groupNo} — $mm${sl.room?.let { " · Salle $it" } ?: ""}" } }
            } }
            Row2(st, cls, missed, sug)
        }.sortedByDescending { it.missed.size }
    }
    var cls by rememberSaveable { mutableStateOf("Toutes") }
    val classes = listOf("Toutes") + rows.map { it.cls.substringBeforeLast("-G") }.distinct().sorted()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("2 absences non rattrapées ou plus · $sem", color = Uphf.Muted, modifier = Modifier.padding(start = 8.dp)) }
        if (classes.size > 2) item { ChipRow(classes.map { it to it }, cls) { cls = it } }
        val shown = rows.filter { cls == "Toutes" || it.cls.startsWith(cls) }
        if (shown.isEmpty()) item { EmptyState("Aucun étudiant à rattraper pour l’instant.", Icons.Default.HowToReg) }
        items(shown, key = { it.student.id }) { r ->
            InfoCard(onClick = { viewModel.openStudent(r.student.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(r.student.displayName, style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                        Text(r.cls, color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${r.missed.size} absences", color = Uphf.OnTeal, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Uphf.Bad).padding(horizontal = 10.dp, vertical = 5.dp))
                }
                Text("Manquées : " + r.missed.joinToString(", ") { (d, m) -> "${shortDate(d)}${m?.let { " ($it)" } ?: ""}" }, color = Uphf.Text, style = MaterialTheme.typography.bodySmall)
                r.suggestion?.let { sug ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Uphf.TealSoft).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Replay, null, tint = Uphf.Teal, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                        Text("Proposé : $sug", color = Uphf.Title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                }
                Text("Ouvrir la fiche pour marquer « Rattrapé » →", color = Uphf.Teal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

/** Carte « Maintenant » (comme la Now Bar de One UI) : la séance en cours ou la prochaine du jour, avec « Faire l'appel ». */
@Composable
private fun NowCard(data: RepositoryData, me: String?, todays: List<TeachingSession>, pending: List<PendingSlot>, viewModel: MainViewModel) {
    data class Next(val title: String, val detail: String, val start: String, val end: String, val done: Boolean, val open: () -> Unit, val needGrades: Boolean = false)
    val now = java.time.LocalTime.now().toString().take(5)
    val list = buildList {
        pending.filter { it.plan.date == today() }.forEach { x ->
            add(Next(x.groupName, listOfNotNull(x.slot.manipulation + (data.manipTitle(x.plan.spaceId, x.slot.manipulation)?.let { " — $it" } ?: ""), x.slot.room?.let { "Salle $it" }).joinToString(" · "),
                x.plan.startTime.take(5), x.plan.endTime.take(5), false, open = { viewModel.openPlannedSession(x.slot.id, x.s2) }))
        }
        todays.filter { it.teacherId == me || me == null }.forEach { s ->
            val recs = data.attendanceBySession[s.id].orEmpty(); val done = recs.isNotEmpty()
            val needGrades = recs.any { (it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE) && it.grade == null }
            add(Next(data.className(s.classId), if (done) "Appel déjà saisi" else "Appel non saisi", s.startTime.take(5), s.endTime.take(5), done, { viewModel.selectAttendanceSession(s.id) }, needGrades))
        }
    }.sortedBy { it.start }
    // Carte contextuelle : avant/pendant la séance → « Faire l'appel » ; après → appel oublié, ou notes à saisir.
    val upcoming = list.filter { it.end >= now }
    val ended = list.filter { it.end < now }
    val next = upcoming.firstOrNull { !it.done } ?: upcoming.firstOrNull { !it.needGrades || now < it.end }
        ?: ended.lastOrNull { !it.done } ?: ended.lastOrNull { it.needGrades } ?: upcoming.firstOrNull() ?: return
    val finished = next.end < now
    val running = !finished && now >= next.start
    val mins = runCatching { java.time.Duration.between(java.time.LocalTime.parse(now), java.time.LocalTime.parse(next.start)).toMinutes() }.getOrDefault(0)
    val whenLabel = when { finished -> "terminée"; running -> "en cours"; mins < 120 -> "dans $mins min"; else -> "à ${next.start.replace(':', 'h')}" }
    val action = when { !next.done -> "Faire l’appel"; finished && next.needGrades -> "Saisir les notes"; else -> "Voir l’appel" }
    // Apparition douce (ressort) de la carte.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(if (shown) 1f else 0.94f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow), label = "maintenant")
    Card(colors = CardDefaults.cardColors(containerColor = if (finished && !next.done) Uphf.Bad else Uphf.Teal), shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale; alpha = scale.coerceIn(0f, 1f) }) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("MAINTENANT · ${next.start} – ${next.end}", color = Uphf.OnTeal, style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Uphf.OnTeal.copy(alpha = 0.16f)).padding(horizontal = 12.dp, vertical = 6.dp))
                Spacer(Modifier.weight(1f))
                Text(whenLabel, color = Uphf.OnTeal.copy(alpha = 0.9f), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
            }
            Column {
                Text(next.title, color = Uphf.OnTeal, style = MaterialTheme.typography.headlineSmall)
                Text(next.detail, color = Uphf.OnTeal.copy(alpha = 0.92f))
            }
            Button(onClick = next.open, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.OnTeal, contentColor = Uphf.Teal),
                modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.Default.HowToReg, null); Spacer(Modifier.width(8.dp)); Text(action, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Séances                                                             */
/* ------------------------------------------------------------------ */

/** Séances de l'examen LPC3 (tous les groupes le même jour) : un seul appel commun. */
private fun RepositoryData.lpc3ExamSessions(): List<TeachingSession> =
    sessions.filter { it.sessionDate == LPC3_EXAM && className(it.classId).startsWith("LPC3") }

@Composable
private fun ExamCard(exam: List<TeachingSession>, data: RepositoryData, viewModel: MainViewModel) {
    val recs = exam.flatMap { data.attendanceBySession[it.id].orEmpty() }
    val nb = exam.sumOf { data.studentsByClass[it.classId].orEmpty().size }
    val t = remember(recs) { tally(recs) }
    val first = exam.first()
    InfoCard(accent = Uphf.Ochre, onClick = { viewModel.selectExamSessions(exam.map { it.id }) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Examen LPC3 — tous les groupes", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text("${dayName(first.sessionDate)} ${fmt(first.sessionDate)} · ${first.startTime}–${first.endTime} · $nb étudiants", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Uphf.Muted)
        }
        if (recs.isEmpty()) Text("Appel non saisi — une seule feuille pour toute la classe", color = Uphf.Ochre, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
        else Text("${t.present + t.late}/${t.total} présents", color = Uphf.Title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SessionCard(s: TeachingSession, data: RepositoryData, viewModel: MainViewModel) {
    val recs = data.attendanceBySession[s.id].orEmpty()
    val t = remember(recs) { tally(recs) }
    val name = data.className(s.classId)
    InfoCard(accent = if (recs.isEmpty()) Uphf.Ochre else Uphf.Teal, onClick = { viewModel.selectAttendanceSession(s.id) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text("${dayName(s.sessionDate)} ${fmt(s.sessionDate)} · ${s.startTime}–${s.endTime}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                Text(shortName(data.teacher(s.teacherId)), color = Uphf.Text, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Uphf.Muted)
        }
        if (recs.isEmpty()) {
            Text("Appel non saisi", color = Uphf.Ochre, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedBar(t.rate / 100f, Uphf.rateColor(t.rate), Modifier.weight(1f), 8.dp)
                Text("  ${t.present + t.late}/${t.total}", color = Uphf.Title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
            }
            val missing = remember(recs) { recs.count { it.status != AttendanceStatus.ABSENT && it.grade == null } }
            if (missing > 0) Text("$missing note(s) à saisir", color = Uphf.Ochre, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Groupes du planning S1 qui n'ont pas encore de séance réelle (appel pas encore ouvert). */
private data class PendingSlot(val plan: PlanSession, val slot: tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSlot, val groupName: String, val s2: Boolean = false)

/** Cases du planning S2 (tous les espaces lisibles) dont l'appel n'est pas encore ouvert. */
private fun RepositoryData.pendingS2(me: String?, all: Boolean, fromDate: String = ""): List<PendingSlot> {
    val existing = sessions.map { "${className(it.classId)}|${it.sessionDate}" }.toSet()
    return plan.flatMap { p -> p.slots.map { PendingSlot(p, it, "${p.className}-G${it.groupNo}", s2 = true) } }
        .filter { it.slot.id.isNotBlank() && "${it.groupName}|${it.plan.date}" !in existing }
        .filter { if (all) it.plan.spaceId in mySpaces else it.slot.teacherId == me }
        .filter { it.plan.date >= fromDate }
        .sortedWith(compareBy({ it.plan.date }, { it.groupName }))
}

private fun RepositoryData.pendingS1(me: String?, all: Boolean, fromDate: String = ""): List<PendingSlot> {
    val existing = sessions.map { "${className(it.classId)}|${it.sessionDate}" }.toSet()
    return s1Plan.flatMap { p -> p.slots.map { PendingSlot(p, it, "${p.className}-G${it.groupNo}") } }
        .filter { it.slot.id.isNotBlank() && "${it.groupName}|${it.plan.date}" !in existing }
        .filter { all || it.slot.teacherId == me }
        .filter { it.plan.date >= fromDate }
        .sortedWith(compareBy({ it.plan.date }, { it.groupName }))
}

@Composable
private fun PendingSlotCard(x: PendingSlot, data: RepositoryData, canOpen: Boolean, viewModel: MainViewModel) {
    InfoCard(accent = Uphf.Ochre) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(x.groupName, style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text("${dayName(x.plan.date)} ${fmt(x.plan.date)} · ${x.plan.startTime}–${x.plan.endTime}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                Text("${x.slot.manipulation}${x.slot.room?.let { " · Salle $it" } ?: ""} · ${shortName(data.teacher(x.slot.teacherId))}", color = Uphf.Teal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
            }
            if (canOpen) Button(onClick = { viewModel.openPlannedSession(x.slot.id, x.s2) }, colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal)) { Text("Faire l’appel") }
            else Text("Prévue", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SessionsScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val me = state.profile?.id
    var scope by rememberSaveable { mutableStateOf(if (state.isAdmin) "all" else "mine") }
    var sem by rememberSaveable { mutableStateOf(if (state.data?.s1Hidden == true) "S2" else currentSemester()) }
    if (state.data?.s1Hidden == true && sem == "S1") sem = "S2"
    var query by rememberSaveable { mutableStateOf("") }
    var noGrade by rememberSaveable { mutableStateOf(false) }
    // Séances dont l'appel est fait mais où un étudiant présent (ou en retard / justifié) n'a pas encore de note.
    val missingBySession = remember(data) { data.attendance.filter { it.status != AttendanceStatus.ABSENT && it.grade == null }.groupingBy { it.sessionId }.eachCount() }
    val list = remember(data, scope, sem, query, me, noGrade) { data.sessions
        .filter { scope == "all" || it.teacherId == me }
        .filter { !noGrade || (missingBySession[it.id] ?: 0) > 0 }
        .filter { semesterOf(it.sessionDate) == sem }
        .filter { query.isBlank() || data.className(it.classId).contains(query.trim(), ignoreCase = true) }
        .sortedWith(compareByDescending<TeachingSession> { it.sessionDate }.thenBy { data.className(it.classId) }) }
    val byDate = remember(list) { list.groupBy { it.sessionDate } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Segmented(listOf("mine" to "Mes séances", "all" to "Toutes"), scope) { scope = it }
                if (!data.onlyLpc3() && !data.s1Hidden) Segmented(listOf("S1" to "Semestre 1", "S2" to "Semestre 2"), sem) { sem = it }
                OutlinedTextField(query, { query = it }, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Classe ou groupe (ex. MPI1-B)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                val nNoGrade = remember(data, scope, sem, me) { data.sessions.count { (scope == "all" || it.teacherId == me) && semesterOf(it.sessionDate) == sem && (missingBySession[it.id] ?: 0) > 0 } }
                FilterChip(
                    selected = noGrade, onClick = { noGrade = !noGrade },
                    label = { Text(if (nNoGrade == 0) "Sans note — tout est saisi" else "Sans note ($nNoGrade séance${if (nNoGrade > 1) "s" else ""})") },
                    leadingIcon = { Icon(if (noGrade) Icons.Default.Check else Icons.Default.EditNote, null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Uphf.Ochre, selectedLabelColor = Color(0xFF1D1A14), selectedLeadingIconColor = Color(0xFF1D1A14))
                )
                if (!noGrade) NewSessionForm(state, viewModel)
            }
        }
        if (!noGrade) {
            val pending = (if (sem == "S1") data.pendingS1(me, scope == "all", if (state.isAdmin) "" else today()) else data.pendingS2(me, scope == "all", if (state.isAdmin) "" else today())).filter { query.isBlank() || it.groupName.contains(query.trim(), ignoreCase = true) }
            if (pending.isNotEmpty()) {
                item { SectionHeader("Séances du planning à ouvrir", "Touchez « Faire l’appel » le jour de la séance pour saisir présences et notes.") }
                items(pending, key = { "plan-" + it.slot.id }) { x -> Box(Modifier.animateItem()) { PendingSlotCard(x, data, state.isAdmin || x.plan.date <= today(), viewModel) } }
                item { SectionHeader("Séances ouvertes") }
            }
        }
        val examIds = data.lpc3ExamSessions().map { it.id }.toSet()
        byDate.forEach { (date, sessions) ->
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Text("${dayName(date)} ${fmt(date)}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                    Spacer(Modifier.width(8.dp))
                    Text("${sessions.size} groupe(s)", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            val (examHere, others) = sessions.partition { it.id in examIds }
            if (examHere.isNotEmpty()) item(key = "exam-$date") { ExamCard(examHere, data, viewModel) }
            items(others, key = { it.id }) { s -> Box(Modifier.animateItem()) { SessionCard(s, data, viewModel) } }
        }
        if (list.isEmpty()) item { EmptyState(if (noGrade) "Toutes les notes sont saisies." else if (sem == "S2") "Aucune séance S2 enregistrée pour l’instant." else "Aucune séance.", Icons.Default.Event) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun NewSessionForm(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return
    var open by rememberSaveable { mutableStateOf(false) }
    if (!open) {
        OutlinedButton(onClick = { open = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Event, null); Spacer(Modifier.width(8.dp)); Text("Nouvelle séance") }
        return
    }
    var classId by rememberSaveable { mutableStateOf(data.classes.firstOrNull()?.id.orEmpty()) }
    var date by rememberSaveable { mutableStateOf(today()) }
    var start by rememberSaveable { mutableStateOf("14:00") }
    var end by rememberSaveable { mutableStateOf("17:00") }
    FormCard("Nouvelle séance") {
        ChipRow(data.classes.sortedBy { it.name }.map { it.id to it.name }, classId) { classId = it }
        OutlinedTextField(date, { date = it.trim() }, label = { Text("Date (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeField("Début", start, { start = it }, Modifier.weight(1f))
            TimeField("Fin", end, { end = it }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open = false }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Fermer") }
            Button(onClick = { viewModel.addSession(classId, date, start, end); open = false }, enabled = state.online && classId.isNotBlank(),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Créer") }
        }
    }
}

@Composable
private fun NewStudentForm(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return
    var open by rememberSaveable { mutableStateOf(false) }
    if (!open) {
        OutlinedButton(onClick = { open = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.People, null); Spacer(Modifier.width(8.dp)); Text("Ajouter un étudiant") }
        return
    }
    var classId by rememberSaveable { mutableStateOf(data.classes.firstOrNull()?.id.orEmpty()) }
    var last by rememberSaveable { mutableStateOf("") }
    var first by rememberSaveable { mutableStateOf("") }
    FormCard("Nouvel étudiant") {
        ChipRow(data.classes.sortedBy { it.name }.map { it.id to it.name }, classId) { classId = it }
        OutlinedTextField(last, { last = it }, label = { Text("Nom") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(first, { first = it }, label = { Text("Prénom") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open = false }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Fermer") }
            Button(onClick = { viewModel.addStudent(classId, last, first, null); last = ""; first = "" }, enabled = state.online && last.isNotBlank() && first.isNotBlank(),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Ajouter") }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Appel                                                               */
/* ------------------------------------------------------------------ */

/** Couleurs de l'écran d'appel, identiques au site (vert / rouge / orange / bleu). */
private fun appelColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> if (Uphf.dark) Color(0xFF3CC57A) else Color(0xFF1F9A55)
    AttendanceStatus.ABSENT -> if (Uphf.dark) Color(0xFFF0716B) else Color(0xFFD64541)
    AttendanceStatus.LATE -> if (Uphf.dark) Color(0xFFF2A93B) else Color(0xFFE08A00)
    AttendanceStatus.JUSTIFIED -> if (Uphf.dark) Color(0xFF6DB3E6) else Color(0xFF2F7FB8)
}

private fun noAccent(s: String): String = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase().trim()

/** Un brouillon diffère-t-il de ce qui est enregistré ? */
private fun AttendanceDraft.differsFrom(r: AttendanceRecord): Boolean =
    r.status != status || r.comment != comment || (if (status == AttendanceStatus.ABSENT) false else r.grade != grade)

private data class Undo(val studentId: String, val name: String, val before: AttendanceStatus, val after: AttendanceStatus, val stamp: Long)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendanceScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val selected = data.sessions.firstOrNull { it.id == state.selectedSessionId }
        ?: return EmptyState("Choisissez une séance dans « Séances » pour faire l’appel.", Icons.Default.HowToReg)
    val exam = state.examSessions.keys.mapNotNull { id -> data.sessions.firstOrNull { it.id == id } }
    val students = remember(data, selected.id, exam) {
        (if (exam.isNotEmpty()) exam.flatMap { data.studentsByClass[it.classId].orEmpty() } else data.studentsByClass[selected.classId].orEmpty())
            .sortedBy { it.displayName.lowercase() } }
    val saved = remember(data, selected.id, exam) {
        (if (exam.isNotEmpty()) exam.flatMap { data.attendanceBySession[it.id].orEmpty() } else data.attendanceBySession[selected.id].orEmpty())
            .associateBy { it.studentId } }
    val drafts = students.map { state.attendanceDrafts[it.id] ?: AttendanceDraft(it.id) }
    val counts = AttendanceStatus.entries.associateWith { st -> drafts.count { it.status == st } }
    // État de l'enregistrement : jamais enregistré, modifications en attente, ou à jour.
    val neverSaved = saved.isEmpty()
    val changed = if (neverSaved) 0 else drafts.count { d -> saved[d.studentId]?.let { d.differsFrom(it) } ?: true }
    var filter by rememberSaveable(selected.id) { mutableStateOf("all") }
    var query by rememberSaveable(selected.id) { mutableStateOf("") }
    var undo by remember { mutableStateOf<Undo?>(null) }
    var makeupFor by remember { mutableStateOf<AttendanceRecord?>(null) }
    LaunchedEffect(undo?.stamp) { if (undo != null) { kotlinx.coroutines.delay(4500); undo = null } }
    val visible = students.filter { s ->
        val d = state.attendanceDrafts[s.id] ?: AttendanceDraft(s.id)
        (query.isBlank() || noAccent(s.displayName).contains(noAccent(query))) && when (filter) {
            "absent" -> d.status == AttendanceStatus.ABSENT
            "late" -> d.status == AttendanceStatus.LATE
            "nograde" -> (d.status == AttendanceStatus.PRESENT || d.status == AttendanceStatus.LATE) && d.grade == null
            else -> true
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 120.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(Modifier.padding(horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Tag(semesterOf(selected.sessionDate))
                    Text(if (exam.isNotEmpty()) "Examen LPC3 — tous les groupes" else "Appel · ${data.className(selected.classId)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Uphf.Title)
                    Text("${dayName(selected.sessionDate)} ${fmt(selected.sessionDate)} · ${selected.startTime}–${selected.endTime} · ${shortName(data.teacher(selected.teacherId))}", color = Uphf.Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                // Compteur en direct.
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Uphf.Surface).padding(vertical = 12.dp)) {
                    val cells = AttendanceStatus.entries.map { Triple("${counts[it] ?: 0}", when (it) { AttendanceStatus.PRESENT -> "Présents"; AttendanceStatus.ABSENT -> "Absents"; AttendanceStatus.LATE -> "Retards"; AttendanceStatus.JUSTIFIED -> "Justifiés" }, appelColor(it)) } +
                        Triple("${students.size}", "Total", Uphf.Title)
                    cells.forEachIndexed { i, (n, l, c) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            val anim by animateIntAsState(n.toInt(), label = "compteur")
                            Text("$anim", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = c)
                            Text(l, style = MaterialTheme.typography.labelSmall, color = Uphf.Muted, maxLines = 1)
                        }
                        if (i < cells.lastIndex) Box(Modifier.width(1.dp).height(36.dp).background(Uphf.Line).align(Alignment.CenterVertically))
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("all" to "Tous", "absent" to "Absents", "late" to "Retards", "nograde" to "Sans note")) { (k, l) ->
                            val on = filter == k
                            Box(Modifier.clip(RoundedCornerShape(50)).background(if (on) Uphf.Teal else Uphf.Surface).clickable { filter = k }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Text(l, color = if (on) Uphf.OnTeal else Uphf.Text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        item {
                            Box(Modifier.clip(RoundedCornerShape(50)).border(1.dp, Uphf.Line, RoundedCornerShape(50)).clickable { viewModel.markAllPresent() }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Text("✓ Tous présents", color = Uphf.Teal, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    OutlinedTextField(query, { query = it }, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Rechercher un étudiant") }, singleLine = true, shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Uphf.Surface, focusedContainerColor = Uphf.Surface, unfocusedBorderColor = Color.Transparent), modifier = Modifier.fillMaxWidth())
                    Text("Tout le monde est présent par défaut · touchez A, R ou J pour les autres.", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 6.dp))
                }
            }
            items(visible, key = { it.id }) { student ->
                val draft = state.attendanceDrafts[student.id] ?: AttendanceDraft(student.id)
                Box(Modifier.animateItem()) {
                    AttendanceRow(student, draft, saved[student.id], viewModel, onStatus = { before, after ->
                        undo = Undo(student.id, student.displayName, before, after, System.nanoTime())
                    }) { makeupFor = it }
                }
            }
            if (students.isEmpty()) item { EmptyState("Aucun étudiant dans ce groupe.") }
            else if (visible.isEmpty()) item { Text("Aucun étudiant pour ce filtre.", color = Uphf.Muted, modifier = Modifier.fillMaxWidth().padding(20.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // « Annuler » quelques secondes après un changement de statut.
            AnimatedVisibility(undo != null, enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut()) {
                val u = undo
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF22313A)).padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (u == null) "" else "${u.name} → ${u.after.label}", color = Color.White, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    TextButton(onClick = { u?.let { viewModel.updateAttendanceStatus(it.studentId, it.before) }; undo = null }) { Text("ANNULER", color = Color(0xFF7FD3EA), fontWeight = FontWeight.ExtraBold) }
                }
            }
            val hapticSave = LocalHapticFeedback.current
            val dirty = neverSaved || changed > 0
            Row(Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp)).background(Uphf.Surface).padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(if (dirty) appelColor(AttendanceStatus.LATE) else appelColor(AttendanceStatus.PRESENT)))
                        Spacer(Modifier.width(8.dp))
                        Text(when { neverSaved -> "Pas encore enregistré"; changed > 0 -> "Non enregistré"; else -> "Enregistré" }, fontWeight = FontWeight.Bold, color = Uphf.Title)
                    }
                    Text(when { neverSaved -> "Touchez « Enregistrer » à la fin"; changed > 0 -> if (changed == 1) "1 changement" else "$changed changements"; else -> "Appel à jour" }, color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = { hapticSave.performHapticFeedback(HapticFeedbackType.LongPress); viewModel.saveAttendance() }, enabled = !state.loading, shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal, contentColor = Uphf.OnTeal), modifier = Modifier.height(50.dp)) {
                    Text(if (state.loading) "Enregistrement…" else "Enregistrer", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
    makeupFor?.let { rec -> MakeupDialog(onDismiss = { makeupFor = null }) { date -> makeupFor = null; viewModel.setMakeup(rec.id, date) } }
}

@Composable
private fun AttendanceRow(student: Student, draft: AttendanceDraft, saved: AttendanceRecord?, viewModel: MainViewModel, onStatus: (AttendanceStatus, AttendanceStatus) -> Unit, onMakeup: (AttendanceRecord) -> Unit) {
    var expanded by rememberSaveable(student.id) { mutableStateOf(draft.comment.isNotBlank()) }
    val band by animateColorAsState(appelColor(draft.status), tween(220), label = "bande")
    val haptic = LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Uphf.Surface).height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
        Box(Modifier.width(5.dp).fillMaxHeight().background(band))
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(student.lastName.uppercase(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Uphf.Title)
                    Text(student.firstName, style = MaterialTheme.typography.bodyMedium, color = Uphf.Text)
                    saved?.makeupDate?.let { Text("Rattrapé le ${fmt(it)}", color = Uphf.Ochre, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold) }
                }
                // P / A / R / J : ronds de 42 dp, petite vibration au choix.
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    AttendanceStatus.entries.forEach { st ->
                        val on = draft.status == st
                        val bg by animateColorAsState(if (on) appelColor(st) else Uphf.Background, tween(180), label = "fond")
                        val ink by animateColorAsState(if (on) Color.White else Uphf.Muted, tween(180), label = "texte")
                        Box(
                            Modifier.size(42.dp).clip(CircleShape).background(bg)
                                .semantics { contentDescription = "${st.label} — ${student.displayName}" }
                                .bounceClick {
                                    if (draft.status != st) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val before = draft.status
                                        viewModel.updateAttendanceStatus(student.id, st)
                                        onStatus(before, st)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(statusShort(st), color = ink, fontWeight = FontWeight.ExtraBold) }
                    }
                }
            }
            if (saved != null && saved.status == AttendanceStatus.ABSENT && saved.makeupDate == null) {
                TextButton(onClick = { onMakeup(saved) }, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Replay, null, tint = Uphf.Ochre, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Marquer « Rattrapé »…", color = Uphf.Ochre)
                }
            }
            // Note de la séance (sauf absent). Le texte tapé est gardé tel quel (« 12,5 »).
            if (draft.status != AttendanceStatus.ABSENT) {
                var gradeText by rememberSaveable(student.id) { mutableStateOf(draft.grade?.let(::gradeLabel).orEmpty()) }
                LaunchedEffect(draft.grade) { val g = draft.grade?.let(::gradeLabel).orEmpty(); if (gradeText.replace(',', '.').toDoubleOrNull() != draft.grade) gradeText = g }
                val parsed = gradeText.replace(',', '.').trim().let { t -> if (t.isEmpty()) null else t.toDoubleOrNull() }
                val invalid = gradeText.isNotBlank() && (parsed == null || parsed !in 0.0..20.0)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = gradeText,
                        onValueChange = { v ->
                            val clean = v.filter { it.isDigit() || it == ',' || it == '.' }.take(5)
                            gradeText = clean
                            val g = clean.replace(',', '.').trim()
                            val d = g.toDoubleOrNull()
                            if (g.isEmpty() || (d != null && d in 0.0..20.0)) viewModel.updateAttendanceGrade(student.id, g)
                        },
                        placeholder = { Text("Note /20") },
                        singleLine = true,
                        isError = invalid,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.width(130.dp)
                    )
                    Text(if (invalid) "Entre 0 et 20" else if (expanded) "Masquer" else "+ Commentaire", color = if (invalid) Uphf.Bad else Uphf.Teal, style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { expanded = !expanded }.padding(horizontal = 8.dp, vertical = 10.dp))
                }
            } else if (!expanded) {
                Text("+ Commentaire", color = Uphf.Teal, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { expanded = true }.padding(horizontal = 8.dp, vertical = 6.dp))
            }
            if (expanded) {
                OutlinedTextField(draft.comment, { viewModel.updateAttendanceComment(student.id, it) }, placeholder = { Text("Commentaire") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** 12.0 → « 12 », 12.5 → « 12,5 ». */
private fun gradeLabel(g: Double): String = if (g % 1.0 == 0.0) g.toInt().toString() else g.toString().replace('.', ',')

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MakeupDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val picker = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = picker.selectedDateMillis ?: System.currentTimeMillis()
                onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString())
            }) { Text("Enregistrer le rattrapage") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    ) { DatePicker(state = picker, title = { Text("Date du rattrapage", modifier = Modifier.padding(start = 24.dp, top = 16.dp)) }) }
}

/* ------------------------------------------------------------------ */
/*  Planning S1 / S2                                                    */
/* ------------------------------------------------------------------ */

private val CLASS_ORDER = listOf("MPI1-A", "MPI1-B", "MPI1-C", "MPI1-D", "MPI1-E", "PC1-A")

@Composable
private fun PlanningScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val me = state.profile?.id
    var sem by rememberSaveable { mutableStateOf(if (state.data?.s1Hidden == true) "S2" else currentSemester()) }
    if (state.data?.s1Hidden == true && sem == "S1") sem = "S2"
    var mode by rememberSaveable { mutableStateOf("class") }
    var cls by rememberSaveable(data.classes.size) { mutableStateOf(data.classNames().firstOrNull() ?: "MPI1-A") }
    var month by rememberSaveable(sem) { mutableStateOf("all") }
    val inMonth: (String) -> Boolean = { d -> month == "all" || d.startsWith(month) }
    // S2 : mes espaces par défaut ; « Autres espaces » montre le planning des autres (lecture seule).
    var others by rememberSaveable { mutableStateOf(false) }
    val shownSpaces = data.spaces.filter { others || it.first in data.mySpaces }.ifEmpty { listOf("00000000-0000-4000-8000-000000000001" to "MPI1 · PC1") }
    var space by rememberSaveable { mutableStateOf(data.mySpaces.firstOrNull { id -> data.spaces.any { it.first == id } } ?: "00000000-0000-4000-8000-000000000001") }
    if (shownSpaces.none { it.first == space }) space = shownSpaces.first().first
    val spacePlan = data.plan.filter { it.spaceId == space }
    val s2Classes = spacePlan.map { it.className }.distinct().sortedWith(compareBy({ CLASS_ORDER.indexOf(it).let { i -> if (i < 0) 99 else i } }, { it }))
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!data.s1Hidden && (data.plan.isNotEmpty() || data.classes.any { classOf(it.name) in CLASS_ORDER })) Segmented(listOf("S1" to "Semestre 1", "S2" to "Semestre 2"), sem) { sem = it }
                Segmented(listOf("class" to "Par classe", "mine" to "Mes créneaux"), mode) { mode = it }
                if (sem == "S2" && mode == "class" && (data.spaces.size > 1)) {
                    if (shownSpaces.size > 1) ChipRow(shownSpaces.map { (id, n) -> id to (if (id in data.mySpaces) n else "$n · lecture") }, space) { space = it }
                    if (data.spaces.any { it.first !in data.mySpaces }) TextButton(onClick = { others = !others }) { Text(if (others) "Mes espaces seulement" else "Autres espaces") }
                }
                val names = if (sem == "S2") s2Classes.ifEmpty { if (space == "00000000-0000-4000-8000-000000000001") CLASS_ORDER else emptyList() } else data.classNames()
                if (sem == "S2" && mode == "class" && names.isNotEmpty() && cls !in names) cls = names.first()
                if (mode == "class") ChipRow(names.map { it to it }, cls) { cls = it }
                val months = (if (sem == "S2") (if (mode == "class") spacePlan else data.plan).map { it.date } else data.sessions.filter { semesterOf(it.sessionDate) == "S1" }.map { it.sessionDate }).map { it.take(7) }.distinct().sorted()
                if (months.size > 1) ChipRow(listOf("all" to "Tout") + months.map { it to monthName(it) }, month) { month = it }
            }
        }
        if (sem == "S2") {
            if (data.plan.isEmpty() || (mode == "class" && spacePlan.isEmpty())) {
                item { EmptyState("Le planning du S2 de cet espace n’est pas encore généré.\nIl se prépare dans « Gestion du S2 ».", Icons.Default.CalendarMonth) }
            } else if (mode == "class") {
                val list = spacePlan.filter { it.className == cls && inMonth(it.date) }
                items(list, key = { it.id }) { p -> PlanCard(p, data, me, if (state.isAdmin && p.spaceId == "00000000-0000-4000-8000-000000000001") viewModel else null) }
                if (list.isEmpty()) item { EmptyState("Aucune séance S2 pour $cls.") }
            } else {
                val mine = data.plan.filter { inMonth(it.date) }.flatMap { p -> p.slots.filter { it.teacherId == me }.map { p to it } }
                items(mine, key = { (p, slot) -> "m-" + p.id + "-" + slot.groupNo }) { (p, slot) ->
                    InfoCard(accent = Uphf.Teal) {
                        Text("${dayName(p.date)} ${fmt(p.date)} · ${p.startTime}–${p.endTime}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                        Text("${p.className} · G${slot.groupNo}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                        Text("${slot.manipulation}${data.manipTitle(p.spaceId, slot.manipulation)?.let { " — $it" } ?: ""}${slot.room?.let { " · Salle $it" } ?: ""}", color = Uphf.Teal, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (mine.isEmpty()) item { EmptyState("Aucun créneau S2 à votre nom.") }
            }
        } else {
            val s1 = data.sessions.filter { semesterOf(it.sessionDate) == "S1" && inMonth(it.sessionDate) }
            val s1Cycle = data.s1Plan.filter { it.className == cls && inMonth(it.date) }
            if (mode == "class" && s1Cycle.isNotEmpty()) {
                items(s1Cycle, key = { it.id }) { p -> S1PlanCard(p, data, me, if (state.isAdmin) viewModel else null) }
            } else if (mode == "class") {
                val byDate = s1.filter { classOf(data.className(it.classId)) == cls }.groupBy { it.sessionDate }.toSortedMap()
                byDate.forEach { (date, sessions) ->
                    item {
                        InfoCard(accent = Uphf.Teal) {
                            Text("${dayName(date)} ${fmt(date)}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                            sessions.sortedBy { groupOf(data.className(it.classId)) ?: 0 }.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { s ->
                                        Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(Uphf.TealSoft).padding(8.dp)) {
                                            Text("G${groupOf(data.className(s.classId)) ?: "?"}", fontWeight = FontWeight.Bold, color = Uphf.Teal)
                                            Text(shortName(data.teacher(s.teacherId)), style = MaterialTheme.typography.bodySmall, color = Uphf.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                if (byDate.isEmpty()) item { EmptyState("Aucune séance S1 pour $cls.") }
                if (cls.startsWith("LPC3") && inMonth(LPC3_EXAM)) item {
                    InfoCard(accent = Uphf.Ochre) {
                        Text("${dayName(LPC3_EXAM)} ${fmt(LPC3_EXAM)}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                        Text("Examen de TP LPC3 (Ondes et Vibrations)", color = Uphf.Ochre, fontWeight = FontWeight.SemiBold)
                        Text("Dernière séance de TP : jeudi 26/11/2026. Pas de LPC3 au semestre 2.", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                val mine = s1.filter { it.teacherId == me }.sortedByDescending { it.sessionDate }
                items(mine, key = { it.id }) { s ->
                    InfoCard(accent = Uphf.Teal) {
                        Text("${dayName(s.sessionDate)} ${fmt(s.sessionDate)} · ${s.startTime}–${s.endTime}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                        Text(data.className(s.classId), style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                    }
                }
                if (mine.isEmpty()) item { EmptyState("Aucune séance S1 à votre nom.") }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun PlanCard(p: PlanSession, data: RepositoryData, me: String?, admin: MainViewModel?) {
    var editSlot by remember { mutableStateOf<tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSlot?>(null) }
    var moving by remember { mutableStateOf(false) }
    InfoCard(accent = if (p.locked) Uphf.Ochre else Uphf.Teal) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${dayName(p.date)} ${fmt(p.date)}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text("${p.startTime}–${p.endTime} · passage ${p.occurrence}${if (p.locked) " · verrouillée" else ""}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (admin != null) {
                IconButton(onClick = { moving = true }) { Icon(Icons.Default.CalendarMonth, "Déplacer", tint = Uphf.Teal) }
                IconButton(onClick = { admin.s2Action(if (p.locked) "Séance déverrouillée." else "Séance verrouillée.") { admin.s2.setSessionLocked(p.id, !p.locked) } }) {
                    Icon(if (p.locked) Icons.Default.Lock else Icons.Default.LockOpen, if (p.locked) "Déverrouiller" else "Verrouiller", tint = if (p.locked) Uphf.Ochre else Uphf.Muted)
                }
            } else if (p.locked) Icon(Icons.Default.Lock, null, tint = Uphf.Ochre, modifier = Modifier.size(18.dp))
        }
        p.slots.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { slot ->
                    val mine = slot.teacherId != null && slot.teacherId == me
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (mine) Uphf.OchreSoft else Uphf.TealSoft)
                        .then(if (admin != null) Modifier.clickable { editSlot = slot } else Modifier).padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("G${slot.groupNo}", fontWeight = FontWeight.Bold, color = Uphf.Title)
                            Spacer(Modifier.width(6.dp))
                            Text(slot.manipulation, fontWeight = FontWeight.ExtraBold, color = Uphf.Teal)
                            slot.room?.takeIf { it.isNotBlank() }?.let { Text(" · $it", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall) }
                        }
                        Text(shortName(data.teacher(slot.teacherId)), style = MaterialTheme.typography.bodySmall, color = Uphf.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    if (admin != null) {
        editSlot?.let { slot -> SlotDialog(p, slot, data, onDismiss = { editSlot = null }) { code, teacher, room ->
            editSlot = null; admin.s2Action("Case modifiée (séance verrouillée).") { admin.s2.editSlot(p.id, slot.id, code, teacher, room) } } }
        if (moving) {
            var date by remember { mutableStateOf(p.date) }
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { moving = false },
                title = { Text("Déplacer ${p.className} du ${fmt(p.date)}") },
                text = { Column { OutlinedTextField(date, { date = it.trim() }, label = { Text("Nouvelle date (AAAA-MM-JJ)") }, singleLine = true); Text("La séance sera verrouillée.", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall) } },
                confirmButton = { TextButton(enabled = runCatching { LocalDate.parse(date); date >= S2_START }.getOrDefault(false), onClick = { moving = false
                    admin.s2Action("Séance déplacée et verrouillée.") { admin.s2.moveSession(p.id, p.date, date) } }) { Text("Déplacer") } },
                dismissButton = { TextButton(onClick = { moving = false }) { Text("Annuler") } }, containerColor = Uphf.Surface)
        }
    }
}

@Composable
private fun S1PlanCard(p: PlanSession, data: RepositoryData, me: String?, admin: MainViewModel?) {
    var edit by remember { mutableStateOf<tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSlot?>(null) }
    val started = runCatching { java.time.LocalDateTime.parse("${p.date}T${p.startTime}") <= java.time.LocalDateTime.now() }.getOrDefault(true)
    InfoCard(accent = if (started) Uphf.Muted else Uphf.Teal) {
        Text("${dayName(p.date)} ${fmt(p.date)}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
        Text("${p.startTime}–${p.endTime} · passage ${p.occurrence}${if (started) " · passée" else ""}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
        p.slots.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { slot ->
                    val mine = slot.teacherId != null && slot.teacherId == me
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (mine) Uphf.OchreSoft else Uphf.TealSoft)
                        .then(if (admin != null && !started) Modifier.clickable { edit = slot } else Modifier).padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("G${slot.groupNo}", fontWeight = FontWeight.Bold, color = Uphf.Title); Spacer(Modifier.width(6.dp))
                            Text(slot.manipulation, fontWeight = FontWeight.ExtraBold, color = Uphf.Teal)
                            slot.room?.let { Text(" · $it", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall) }
                        }
                        Text(shortName(data.teacher(slot.teacherId)), style = MaterialTheme.typography.bodySmall, color = Uphf.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    val slot = edit
    if (admin != null && slot != null) {
        val weekday = LocalDate.parse(p.date).dayOfWeek.value
        val pool = data.s1Pool[weekday].orEmpty().ifEmpty { data.teacherNames.keys.toList() }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { edit = null },
            title = { Text("${p.className} · ${fmt(p.date)} · G${slot.groupNo} (${slot.manipulation})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Enseignants disponibles le ${dayName(p.date).lowercase()} :", color = Uphf.Muted)
                    pool.sortedBy { data.teacherNames[it] ?: it }.forEach { id ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                            edit = null; admin.assignS1Teacher(slot.id, slot.groupNo, slot.manipulation, id, slot.room ?: "")
                        }.padding(10.dp)) { Text(data.teacherNames[id] ?: id, fontWeight = if (id == slot.teacherId) FontWeight.Bold else FontWeight.Normal, color = Uphf.Title) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { edit = null }) { Text("Fermer") } }, containerColor = Uphf.Surface)
    }
}

@Composable
private fun SlotDialog(p: PlanSession, slot: tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSlot, data: RepositoryData, onDismiss: () -> Unit, onSave: (String, String?, String?) -> Unit) {
    var code by remember { mutableStateOf(slot.manipulation) }
    var teacher by remember { mutableStateOf(slot.teacherId) }
    var room by remember { mutableStateOf(slot.room.orEmpty()) }
    var open by remember { mutableStateOf(false) }
    val codes = (data.manipulationTitles.keys.filter { it.startsWith(p.spaceId + "|") }.map { it.substringAfter('|') } + p.slots.map { it.manipulation }).distinct().sorted()
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${p.className} · ${fmt(p.date)} · G${slot.groupNo}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipRow(codes.map { it to it }, code) { code = it }
                Box {
                    OutlinedButton(onClick = { open = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) { Text(teacher?.let { data.teacherNames[it] } ?: "Choisir l’enseignant") }
                    androidx.compose.material3.DropdownMenu(open, { open = false }) {
                        androidx.compose.material3.DropdownMenuItem(text = { Text("— Aucun —") }, onClick = { teacher = null; open = false })
                        data.teacherNames.entries.sortedBy { it.value }.forEach { (id, n) -> androidx.compose.material3.DropdownMenuItem(text = { Text(n) }, onClick = { teacher = id; open = false }) }
                    }
                }
                OutlinedTextField(room, { room = it.take(40) }, label = { Text("Salle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("La case sera verrouillée : les recalculs ne la changeront plus.", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(code, teacher, room.ifBlank { null }) }) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }, containerColor = Uphf.Surface)
}

/* ------------------------------------------------------------------ */
/*  Étudiants                                                           */
/* ------------------------------------------------------------------ */

@Composable
private fun StudentsScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    var query by rememberSaveable { mutableStateOf("") }
    var cls by rememberSaveable { mutableStateOf("all") }
    val byStudent = data.attendanceByStudent
    val list = remember(data, cls, query) { data.students
        .filter { cls == "all" || classOf(data.className(it.classId)) == cls }
        .filter { s -> query.isBlank() || query.trim().split(' ').all { w -> s.displayName.contains(w, ignoreCase = true) } }
        .sortedBy { it.displayName.lowercase() } }
    val tallies = remember(data) { data.attendanceByStudent.mapValues { tally(it.value) } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(query, { query = it }, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Rechercher un étudiant…") }, singleLine = true, shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Uphf.Surface, focusedContainerColor = Uphf.Surface, unfocusedBorderColor = Color.Transparent), modifier = Modifier.fillMaxWidth())
                ChipRow(listOf("all" to "Toutes") + data.classNames().map { it to it }, cls) { cls = it }
                Text("${list.size} étudiant(s)", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                if (state.isAdmin) NewStudentForm(state, viewModel)
                if (state.isAdmin) ImportStudentsButton(state, viewModel)
            }
        }
        items(list.take(300), key = { it.id }) { s ->
            val t = tallies[s.id] ?: tally(emptyList())
            Card(colors = CardDefaults.cardColors(containerColor = Uphf.Surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().animateItem().bounceClick { viewModel.openStudent(s.id) }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Uphf.TealSoft), contentAlignment = Alignment.Center) { Text(initials(s.displayName), color = Uphf.Teal, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.displayName, fontWeight = FontWeight.SemiBold, color = Uphf.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(data.className(s.classId), style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
                        if (t.total > 0) AnimatedBar(t.rate / 100f, Uphf.rateColor(t.rate), Modifier.padding(top = 4.dp), 6.dp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (t.total > 0) "${"%.0f".format(t.rate)} %" else "—", color = Uphf.rateColor(t.rate), fontWeight = FontWeight.Bold)
                        if (t.absent > 0) Text("${t.absent} abs.", color = Uphf.Bad, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (list.isEmpty()) item { EmptyState("Aucun étudiant trouvé.", Icons.Default.Search) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun StudentDetailScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val student = data.students.firstOrNull { it.id == state.selectedStudentId } ?: return EmptyState("Étudiant introuvable.")
    val sessionsById = data.sessionById
    val history = data.attendanceByStudent[student.id].orEmpty().sortedByDescending { sessionsById[it.sessionId]?.sessionDate ?: "" }
    val t = tally(history)
    var makeupFor by remember { mutableStateOf<AttendanceRecord?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            InfoCard(accent = Uphf.Teal) {
                Text(student.displayName, style = MaterialTheme.typography.headlineSmall, color = Uphf.Title)
                Text(data.className(student.classId), color = Uphf.Text)
                AnimatedBar(t.rate / 100f, Uphf.rateColor(t.rate), Modifier.padding(top = 6.dp))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kpi("${"%.0f".format(t.rate)} %", "présence", Uphf.rateColor(t.rate), Icons.Default.HowToReg, Modifier.weight(1f))
                Kpi("${t.absent}", "absences", Uphf.Bad, Icons.Default.Warning, Modifier.weight(1f))
                Kpi("${t.makeup}", "rattrapages", Uphf.Ochre, Icons.Default.Replay, Modifier.weight(1f))
            }
        }
        if (state.isAdmin) item { StudentAdminActions(student, viewModel) { viewModel.navigate(AppScreen.STUDENTS) } }
        if (state.isAdmin) item { ChangeGroupCard(student, data, viewModel) }
        item { SectionHeader("Historique") }
        items(history, key = { it.id }) { rec ->
            val s = sessionsById[rec.sessionId]
            InfoCard(accent = statusColor(rec.status)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s?.let { "${dayName(it.sessionDate)} ${fmt(it.sessionDate)}" } ?: "Séance", fontWeight = FontWeight.SemiBold, color = Uphf.Title)
                        Text(s?.let { "${data.className(it.classId)} · ${shortName(data.teacher(it.teacherId))}" } ?: "", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
                    }
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(statusColor(rec.status)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(if (rec.makeupDate != null) "Rattrapé" else rec.status.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (rec.makeupDate != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rattrapé le ${fmt(rec.makeupDate)}", color = Uphf.Ochre, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.setMakeup(rec.id, null) }) { Text("Annuler", color = Uphf.Bad) }
                    }
                } else if (rec.status == AttendanceStatus.ABSENT) {
                    TextButton(onClick = { makeupFor = rec }, contentPadding = PaddingValues(0.dp)) {
                        Icon(Icons.Default.Replay, null, tint = Uphf.Ochre, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Marquer « Rattrapé »…", color = Uphf.Ochre)
                    }
                }
            }
        }
        if (history.isEmpty()) item { EmptyState("Aucune présence enregistrée.") }
        item { Spacer(Modifier.height(24.dp)) }
    }
    makeupFor?.let { rec -> MakeupDialog(onDismiss = { makeupFor = null }) { date -> makeupFor = null; viewModel.setMakeup(rec.id, date) } }
}

@Composable
private fun ChangeGroupCard(student: Student, data: RepositoryData, viewModel: MainViewModel) {
    var open by rememberSaveable(student.id) { mutableStateOf(false) }
    if (!open) {
        OutlinedButton(onClick = { open = true }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Groups, null); Spacer(Modifier.width(8.dp)); Text("Changer de groupe") }
        return
    }
    val prefix = classOf(data.className(student.classId))
    val targets = data.classes.filter { classOf(it.name) == prefix && it.id != student.classId }.sortedBy { it.name }
    var target by rememberSaveable { mutableStateOf(targets.firstOrNull()?.id.orEmpty()) }
    var from by rememberSaveable { mutableStateOf(today()) }
    FormCard("Changer de groupe") {
        Text("Actuellement : ${data.className(student.classId)}", color = Uphf.Muted)
        ChipRow(targets.map { it.id to it.name }, target) { target = it }
        OutlinedTextField(from, { from = it.trim() }, label = { Text("À partir du (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Les présences déjà enregistrées restent dans l’ancien groupe.", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open = false }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Fermer") }
            Button(onClick = { viewModel.assignStudent(student.id, target, from); open = false }, enabled = target.isNotBlank() && runCatching { LocalDate.parse(from); true }.getOrDefault(false),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("Changer") }
        }
    }
}

@Composable
private fun SwapScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val teachers = data.teacherNames.entries.sortedBy { it.value }
    val days = listOf(1 to "Lundi", 4 to "Jeudi", 5 to "Vendredi")
    var a by rememberSaveable { mutableStateOf("") }; var b by rememberSaveable { mutableStateOf("") }
    var dayA by rememberSaveable { mutableStateOf(1) }; var dayB by rememberSaveable { mutableStateOf(4) }
    var scope by rememberSaveable { mutableStateOf("week") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var ask by remember { mutableStateOf(false) }
    val blockers = buildList {
        if (a.isBlank() || b.isBlank()) add("Choisissez les deux enseignants.")
        if (a.isNotBlank() && a == b) add("Les enseignants doivent être différents.")
        if (dayA == dayB) add("Les jours doivent être différents.")
        if (runCatching { LocalDate.parse(date) }.isFailure) add("Date d’effet invalide (AAAA-MM-JJ).")
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Permuter deux enseignants", "Règle : 4 enseignants par jour, 2 jours par semaine et par enseignant.") }
        item {
            FormCard("Enseignant A") {
                TeacherPicker(teachers, a) { a = it }
                ChipRow(days.map { it.first.toString() to it.second }, dayA.toString()) { dayA = it.toInt() }
            }
        }
        item {
            FormCard("Enseignant B") {
                TeacherPicker(teachers, b) { b = it }
                ChipRow(days.map { it.first.toString() to it.second }, dayB.toString()) { dayB = it.toInt() }
            }
        }
        item {
            FormCard("Portée") {
                Segmented(listOf("week" to "Cette semaine", "future" to "Semaines futures"), scope) { scope = it }
                OutlinedTextField(date, { date = it.trim() }, label = { Text("Date d’effet (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                blockers.forEach { Text(it, color = Uphf.Bad, style = MaterialTheme.typography.bodySmall) }
                Button(onClick = { ask = true }, enabled = blockers.isEmpty() && state.online, shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Uphf.Ochre), modifier = Modifier.fillMaxWidth()) { Text("Permuter") }
            }
        }
    }
    if (ask) androidx.compose.material3.AlertDialog(
        onDismissRequest = { ask = false },
        title = { Text("Confirmer la permutation") },
        text = { Text("${data.teacherNames[a]} (${days.first { it.first == dayA }.second}) ⇄ ${data.teacherNames[b]} (${days.first { it.first == dayB }.second}), ${if (scope == "week") "semaine du ${fmt(date)}" else "à partir du ${fmt(date)}"}. Le serveur vérifie la règle avant d’appliquer.") },
        confirmButton = { TextButton(onClick = { ask = false; viewModel.swapTeachers(a, dayA, b, dayB, date, scope) }) { Text("Permuter") } },
        dismissButton = { TextButton(onClick = { ask = false }) { Text("Annuler") } }, containerColor = Uphf.Surface)
}

@Composable
private fun TeacherPicker(teachers: List<Map.Entry<String, String>>, selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Text(teachers.firstOrNull { it.key == selected }?.value ?: "Choisir l’enseignant", color = if (selected.isBlank()) Uphf.Muted else Uphf.Title)
        }
        androidx.compose.material3.DropdownMenu(open, { open = false }) {
            teachers.forEach { (id, n) -> androidx.compose.material3.DropdownMenuItem(text = { Text(n) }, onClick = { onSelect(id); open = false }) }
        }
    }
}

@Composable
private fun ExportScreen(state: MainUiState, viewModel: MainViewModel) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    val context = LocalContext.current
    var msg by remember { mutableStateOf<String?>(null) }
    val families = data.classNames()
    fun export(list: List<String>, label: String) {
        val file = runCatching { tn.utm.fst.gestionpresence.nativeapp.feature.export.TrackingXlsx.build(context, data, list, label) }.getOrElse { msg = "Échec de l’export : ${it.message}"; return }
        if (file == null) msg = "Aucune donnée à exporter." else tn.utm.fst.gestionpresence.nativeapp.feature.export.TrackingXlsx.share(context, file)
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!data.s1Hidden && families.any { it.startsWith("MPI1") || it.startsWith("PC1") }) {
            item { SectionHeader("Bilan S1 (absences en couleur)", "Comme sur le site : une feuille par classe, note de chaque manipulation, absences en rouge, justifiées en orange, rattrapées en vert ; synthèse et légende.") }
            item {
                Button(onClick = {
                    val file = runCatching { tn.utm.fst.gestionpresence.nativeapp.feature.export.BilanS1Xlsx.build(context, data) }.getOrElse { msg = "Échec du bilan : ${it.message}"; null }
                    if (file != null) tn.utm.fst.gestionpresence.nativeapp.feature.export.TrackingXlsx.share(context, file) else if (msg == null) msg = "Aucune donnée du S1."
                }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.Bad), modifier = Modifier.fillMaxWidth()) { Text("Bilan S1 (absences en couleur)") }
            }
        }
        if (families.any { it.startsWith("MPI1") || it.startsWith("PC1") }) {
            item { SectionHeader("Bilan S2 (absences en couleur)", "Même modèle que le bilan S1, pour les séances du S2.") }
            item {
                Button(onClick = {
                    val file = runCatching { tn.utm.fst.gestionpresence.nativeapp.feature.export.BilanS1Xlsx.build(context, data, "S2") }.getOrElse { msg = "Échec du bilan : ${it.message}"; null }
                    if (file != null) tn.utm.fst.gestionpresence.nativeapp.feature.export.TrackingXlsx.share(context, file) else if (msg == null) msg = "Aucune donnée du S2 pour l’instant."
                }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.Bad), modifier = Modifier.fillMaxWidth()) { Text("Bilan S2 (absences en couleur)") }
            }
        }
        item { SectionHeader("Export Excel du suivi des TP", "Une feuille par classe : statut et note de chaque manipulation, présences, absences et pourcentages.") }
        item {
            Button(onClick = { export(families, if (families.any { it.startsWith("LPC") }) "LPC3" else "MPI1_PC1") }, shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal), modifier = Modifier.fillMaxWidth()) { Text("Toutes les classes (un fichier)") }
        }
        items(families) { f ->
            OutlinedButton(onClick = { export(listOf(f), f) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("Classe $f") }
        }
        msg?.let { item { Text(it, color = Uphf.Bad) } }
        if (state.isAdmin) item { AdminExportsPanel(viewModel) }
        item { Text("Le PDF du planning S2 se trouve dans Plus → Gestion du S2 → Générer & PDF.", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall) }
    }
}

/** Vérifie s'il existe une version plus récente de l'application et propose de l'installer. */
@Composable
private fun UpdateChecker(manual: Boolean = false) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var release by remember { mutableStateOf<tn.utm.fst.gestionpresence.nativeapp.feature.update.AppRelease?>(null) }
    var dismissed by rememberSaveable { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<Float?>(null) }
    val U = tn.utm.fst.gestionpresence.nativeapp.feature.update.AppUpdater
    fun check() { scope.launch { checking = true; info = null; release = U.latest(); checking = false; if (release == null && manual) info = "L’application est à jour (version ${BuildConfig.VERSION_NAME})." } }
    if (!manual) LaunchedEffect(Unit) { check() }
    if (manual) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { dismissed = false; check() }, enabled = !checking, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text(if (checking) "Recherche…" else "Rechercher une mise à jour")
            }
            info?.let { Text(it, color = Uphf.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
        }
    }
    val r = release ?: return
    if (dismissed) return
    androidx.compose.material3.AlertDialog(
        onDismissRequest = { if (progress == null) dismissed = true },
        icon = { Icon(Icons.Default.CheckCircle, null, tint = Uphf.Teal) },
        title = { Text("Nouvelle version ${r.version}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Version installée : ${BuildConfig.VERSION_NAME}.", color = Uphf.Muted)
                if (r.notes.isNotBlank()) Text(r.notes.take(600), color = Uphf.Text, style = MaterialTheme.typography.bodySmall)
                progress?.let { LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth(), color = Uphf.Teal, trackColor = Uphf.TealSoft); Text("Téléchargement… ${(it * 100).toInt()} %", style = MaterialTheme.typography.bodySmall) }
                info?.let { Text(it, color = Uphf.Bad, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(enabled = progress == null, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal), onClick = {
                if (!U.canInstall(context)) { info = "Autorisez « Installer des applications inconnues » pour Présence FST, puis revenez et touchez à nouveau « Mettre à jour »."; U.openInstallPermission(context); return@Button }
                scope.launch {
                    info = null; progress = 0f
                    try { val apk = U.download(context, r) { progress = it }; progress = null; U.install(context, apk) }
                    catch (e: Throwable) { progress = null; info = e.message ?: "Téléchargement impossible." }
                }
            }) { Text("Mettre à jour") }
        },
        dismissButton = { TextButton(enabled = progress == null, onClick = { dismissed = true }) { Text("Plus tard") } },
        containerColor = Uphf.Surface
    )
}

/* ------------------------------------------------------------------ */
/*  Statistiques                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun Donut(t: Tally, modifier: Modifier = Modifier) {
    val sweep by animateFloatAsState(targetValue = 1f, animationSpec = tween(1000), label = "donut")
    val parts = listOf(
        (t.present - t.makeup).coerceAtLeast(0) to Uphf.Good,
        t.makeup to Uphf.Ochre,
        t.late to Uphf.Late.copy(alpha = 0.6f),
        t.justified to Uphf.Justified,
        t.absent to Uphf.Bad
    ).filter { it.first > 0 }
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(150.dp)) {
            val stroke = 26.dp.toPx()
            val d = size.minDimension - stroke
            var start = -90f
            drawArc((if (Uphf.dark) Color(0xFF26313A) else Color(0xFFE4E8EB)), 0f, 360f, false, topLeft = Offset(stroke / 2, stroke / 2), size = Size(d, d), style = Stroke(stroke))
            parts.forEach { (n, c) ->
                val angle = 360f * n / t.total.coerceAtLeast(1) * sweep
                drawArc(c, start, angle, false, topLeft = Offset(stroke / 2, stroke / 2), size = Size(d, d), style = Stroke(stroke, cap = StrokeCap.Butt))
                start += angle
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${"%.1f".format(t.rate)} %", style = MaterialTheme.typography.titleLarge, color = Uphf.Title)
            Text("présence", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
        }
    }
}

@Composable
private fun StatsScreen(state: MainUiState) {
    val data = state.data ?: return EmptyState("Données indisponibles.")
    var sem by rememberSaveable { mutableStateOf(if (state.data?.s1Hidden == true) "S2" else currentSemester()) }
    if (state.data?.s1Hidden == true && sem == "S1") sem = "S2"
    var cls by rememberSaveable { mutableStateOf("all") }
    var teacher by rememberSaveable { mutableStateOf("") }
    var manip by rememberSaveable { mutableStateOf("") }
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    val sessionsById = data.sessionById
    val rows = remember(data, sem) { data.attendance.mapNotNull { rec -> sessionsById[rec.sessionId]?.let { s -> Triple(rec, s, data.className(s.classId)) } }
        .filter { semesterOf(it.second.sessionDate) == sem } }
    val filtered = remember(rows, cls, teacher, manip, from, to) { rows.filter { r ->
        (cls == "all" || classOf(r.third) == cls) && (teacher.isBlank() || r.second.teacherId == teacher) &&
            (manip.isBlank() || data.sessionManipulations[r.second.id] == manip) &&
            (from.length != 10 || r.second.sessionDate >= from) && (to.length != 10 || r.second.sessionDate <= to) } }
    val t = remember(filtered) { tally(filtered.map { it.first }) }
    val bars = remember(filtered, cls) { if (cls == "all") filtered.groupBy { classOf(it.third) } else filtered.groupBy { it.third } }
    val alwaysAbsent = remember(filtered) { filtered.groupBy { it.first.studentId }.filter { (_, l) -> l.size >= 2 && l.all { it.first.status == AttendanceStatus.ABSENT } } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!data.onlyLpc3() && !data.s1Hidden) Segmented(listOf("S1" to "Semestre 1", "S2" to "Semestre 2"), sem) { sem = it }
                ChipRow(listOf("all" to "Toutes") + data.classNames().map { it to it }, cls) { cls = it }
                ChipRow(listOf("" to "Tous les intervenants") + data.teacherNames.entries.sortedBy { it.value }.map { it.key to shortName(it.value) }, teacher) { teacher = it }
                ChipRow(listOf("" to "Toutes les manipulations") + data.manipCodes.map { it to it }, manip) { manip = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(from, { from = it.trim().take(10) }, label = { Text("Du (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(to, { to = it.trim().take(10) }, label = { Text("Au") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                val context = LocalContext.current
                OutlinedButton(onClick = {
                    val lines = filtered.map { (rec, ses, name) -> tn.utm.fst.gestionpresence.nativeapp.feature.admin.StatsPdf.Line(rec, data.teacherNames[ses.teacherId] ?: "—", name, data.sessionManipulations[ses.id].orEmpty()) }
                    val sub = listOfNotNull(if (sem == "S1") "semestre 1" else "semestre 2", cls.takeIf { it != "all" }, data.teacherNames[teacher]?.takeIf { teacher.isNotBlank() }, manip.ifBlank { null }).joinToString(" · ")
                    tn.utm.fst.gestionpresence.nativeapp.feature.admin.StatsPdf.build(context, lines, sub)?.let { tn.utm.fst.gestionpresence.nativeapp.feature.s2.PlanningPdf.share(context, it) }
                }, enabled = filtered.isNotEmpty(), shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("PDF statistiques") }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyState("Aucune présence enregistrée pour ce choix.", Icons.Default.BarChart) }
        } else {
            item {
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Donut(t)
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Legend(Uphf.Good, "Présents", t.present - t.makeup)
                            Legend(Uphf.Ochre, "Rattrapés", t.makeup)
                            Legend(Uphf.Late, "Retards", t.late)
                            Legend(Uphf.Justified, "Justifiés", t.justified)
                            Legend(Uphf.Bad, "Absents", t.absent)
                        }
                    }
                }
            }
            item { SectionHeader(if (cls == "all") "Par classe" else "Groupes de $cls") }
            items(bars.toSortedMap().entries.toList()) { (key, list) ->
                val bt = tally(list.map { it.first })
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(key, fontWeight = FontWeight.Bold, color = Uphf.Title, modifier = Modifier.weight(1f))
                        Text("${"%.1f".format(bt.rate)} %", fontWeight = FontWeight.ExtraBold, color = Uphf.rateColor(bt.rate))
                    }
                    AnimatedBar(bt.rate / 100f, Uphf.rateColor(bt.rate))
                    Text("${bt.present + bt.late}/${bt.total} · ${bt.absent} absence(s)${if (bt.makeup > 0) " · ${bt.makeup} rattrapage(s)" else ""}", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
                }
            }
            item { SectionHeader("Absents à toutes les séances", "${alwaysAbsent.size} étudiant(s)") }
            items(alwaysAbsent.entries.toList()) { (studentId, l) ->
                val st = data.students.firstOrNull { it.id == studentId }
                InfoCard(accent = Uphf.Bad) {
                    Text(st?.displayName ?: "Étudiant", fontWeight = FontWeight.SemiBold, color = Uphf.Title)
                    Text("${st?.let { data.className(it.classId) } ?: ""} · ${l.size} séance(s)", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
                }
            }
        }
        item { Text("Une case vide du cahier n’est jamais comptée comme absence. Une absence rattrapée compte comme présence.", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun Legend(color: Color, label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Uphf.Text, modifier = Modifier.width(84.dp))
        Text("$value", fontWeight = FontWeight.Bold, color = Uphf.Title)
    }
}

/* ------------------------------------------------------------------ */
/*  Plus                                                                */
/* ------------------------------------------------------------------ */

@Composable
private fun MoreScreen(state: MainUiState, viewModel: MainViewModel) {
    // Enseignant nommé administrateur d'un espace S2 : accès à la gestion du S2 de son espace.
    var spaceAdmin by remember { mutableStateOf(false) }
    LaunchedEffect(state.online, state.isAdmin) { spaceAdmin = !state.isAdmin && state.online && runCatching { viewModel.s2.isSpaceAdmin() }.getOrDefault(false) }
    // Permissions données par le super administrateur (Rôles et accès)
    var perms by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(state.online, state.isAdmin) { perms = if (state.isAdmin || !state.online) emptySet() else runCatching { viewModel.s2.myPermissions() }.getOrDefault(emptySet()) }
    val entries = buildList {
        if (state.isAdmin) add(Triple(AppScreen.S2_ADMIN, "Gestion du S2 (dates, créneaux, planning)", Icons.Default.CalendarMonth))
        else if (spaceAdmin) add(Triple(AppScreen.S2_ADMIN, "Gestion du S2 de mon espace", Icons.Default.CalendarMonth))
        add(Triple(AppScreen.MAKEUP, "À rattraper (absences)", Icons.Default.Replay))
        add(Triple(AppScreen.STATS, "Statistiques", Icons.Default.BarChart))
        add(Triple(AppScreen.REPORT_PDF, "Rapport de présence (PDF)", Icons.Default.Assessment))
        add(Triple(AppScreen.EXPORT, "Exports (Excel, sauvegardes)", Icons.Default.Assessment))
        if (state.isAdmin) add(Triple(AppScreen.ACCOUNTS, "Comptes enseignants", Icons.Default.AdminPanelSettings))
        add(Triple(AppScreen.S2_TEACHERS, "Intervenants S2 par jour", Icons.Default.Groups))
        // Le S1 n'apparaît que dans « Archives S1 ».
        if (state.isAdmin && state.data?.s1Hidden != true) add(Triple(AppScreen.S1_CONFIG, "Intervenants S1 par jour (archives)", Icons.Default.Groups))
        if (state.isAdmin || "notices.edit" in perms) add(Triple(AppScreen.NOTICES, "Avis officiels (modifier)", Icons.Default.Campaign))
        add(Triple(AppScreen.HELP, "Aide", Icons.Default.School))
        if (state.isAdmin && state.data?.s1Hidden != true) add(Triple(AppScreen.SWAP, "Permuter des enseignants", Icons.Default.Groups))
        add(Triple(AppScreen.CLASSES, "Classes et groupes", Icons.Default.Groups))
        add(Triple(AppScreen.TIMETABLE, "Emploi du temps", Icons.Default.EventAvailable))
        add(Triple(AppScreen.TEACHERS, "Enseignants", Icons.Default.School))
        add(Triple(AppScreen.REPORTS, "Rapports", Icons.Default.Assessment))
        if (state.isAdmin) add(Triple(AppScreen.ADMIN, "Administration", Icons.Default.AdminPanelSettings))
        add(Triple(AppScreen.ACCOUNT, "Sécurité du compte", Icons.Default.Security))
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            InfoCard(accent = Uphf.Teal) {
                Text(state.profile?.fullName ?: "Compte", style = MaterialTheme.typography.titleLarge, color = Uphf.Title)
                Text("${state.profile?.username ?: state.profile?.email.orEmpty()} · ${if (state.isAdmin) "Administrateur" else "Enseignant"}", color = Uphf.Muted)
            }
        }
        items(entries) { (screen, label, icon) ->
            Card(colors = CardDefaults.cardColors(containerColor = Uphf.Surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().bounceClick { viewModel.navigate(screen) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Uphf.TealSoft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Uphf.Teal) }
                    Spacer(Modifier.width(12.dp))
                    Text(label, fontWeight = FontWeight.SemiBold, color = Uphf.Title, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Uphf.Muted)
                }
            }
        }
        item { BiometricSetting(state, viewModel) }
        if (state.biometricEnabled) item {
            Button(onClick = viewModel::lock, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Uphf.Teal), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Icon(Icons.Default.Lock, null); Spacer(Modifier.width(8.dp)); Text("Verrouiller")
            }
        }
        item {
            OutlinedButton(onClick = viewModel::logout, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter")
            }
        }
        item { UpdateChecker(manual = true) }
        item { Text("Version ${BuildConfig.VERSION_NAME} · Faculté des Sciences de Tunis", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
    }
}

@Composable
private fun BiometricSetting(state: MainUiState, viewModel: MainViewModel) {
    val context = LocalContext.current
    val available = remember { biometricAvailable(context) }
    Card(colors = CardDefaults.cardColors(containerColor = Uphf.Surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(Uphf.TealSoft), contentAlignment = Alignment.Center) { Icon(Icons.Default.Fingerprint, null, tint = Uphf.Teal) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Connexion par empreinte", fontWeight = FontWeight.SemiBold, color = Uphf.Title)
                Text(if (available) "Ouvrir l’application sans mot de passe" else "Aucune empreinte ni code configuré sur ce téléphone", style = MaterialTheme.typography.bodySmall, color = Uphf.Muted)
            }
            Switch(
                checked = state.biometricEnabled,
                enabled = available,
                onCheckedChange = { on ->
                    if (on) showBiometricPrompt(context, "Activer l’empreinte", "Confirmez avec votre empreinte", onSuccess = { viewModel.setBiometric(true) }, onFailure = {})
                    else viewModel.setBiometric(false)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Uphf.Teal)
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Écrans de gestion (repris de la version précédente, restylés)       */
/* ------------------------------------------------------------------ */

@Composable
private fun ClassesScreen(state: MainUiState, viewModel: MainViewModel) {
    val classes = state.data?.classes.orEmpty()
    var module by rememberSaveable { mutableStateOf("") }
    var track by rememberSaveable { mutableStateOf("MPI") }
    var classNumber by rememberSaveable { mutableStateOf("1") }
    var groupNumber by rememberSaveable { mutableStateOf("1") }
    var day by rememberSaveable { mutableStateOf("") }
    var start by rememberSaveable { mutableStateOf("") }
    var end by rememberSaveable { mutableStateOf("") }
    var room by rememberSaveable { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Classes et groupes", "${classes.size} groupe(s)") }
        if (state.isAdmin) item {
            FormCard("Nouveau groupe") {
                OutlinedTextField(module, { module = it }, label = { Text("Module") }, modifier = Modifier.fillMaxWidth())
                Segmented(listOf("MPI" to "MPI", "PC" to "PC"), track) { track = it; if (it == "PC") classNumber = "1" }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(classNumber, { classNumber = it.filter(Char::isDigit) }, label = { Text("Classe") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(groupNumber, { groupNumber = it.filter(Char::isDigit) }, label = { Text("Groupe") }, modifier = Modifier.weight(1f))
                }
                // Au S2, le jour et l'horaire viennent des créneaux (Gestion du S2 → Créneaux).
                if (state.data?.s1Hidden == true) Text("Jour et horaire : ceux du S2 (Gestion du S2 → Créneaux).", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                else OutlinedTextField(day, { day = it }, label = { Text("Jour") }, modifier = Modifier.fillMaxWidth())
                if (state.data?.s1Hidden != true) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(start, { start = it }, label = { Text("Début HH:mm") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(end, { end = it }, label = { Text("Fin HH:mm") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(room, { room = it }, label = { Text("Salle") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val number = classNumber.toIntOrNull() ?: 0
                        val group = groupNumber.toIntOrNull() ?: 0
                        viewModel.addClass("$track$number-G$group", module, track, number, group, day.ifBlank { null }, start.ifBlank { null }, end.ifBlank { null }, room.ifBlank { null })
                    },
                    enabled = state.online, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()
                ) { Text("Ajouter le groupe") }
            }
        }
        items(classes) { item -> ClassCard(item, state.isAdmin, viewModel) }
        if (classes.isEmpty()) item { EmptyState("Aucune classe.") }
    }
}

@Composable
private fun ClassCard(item: AcademicClass, admin: Boolean, viewModel: MainViewModel) {
    InfoCard(accent = Uphf.Teal) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text(item.module, color = Uphf.Teal)
                val details = listOfNotNull(item.day, item.startTime?.let { s -> item.endTime?.let { "$s-$it" } }, item.room).joinToString(" · ")
                if (details.isNotBlank()) Text(details, color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (admin) IconButton(onClick = { viewModel.deleteClass(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Uphf.Bad) }
        }
    }
}

@Composable
private fun TimetableScreen(state: MainUiState) {
    val data = state.data
    if (data?.s1Hidden == true) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { SectionHeader("Emploi du temps du S2", "Un créneau par classe, avec les intervenants du jour") }
            items(data.s2.slots) { slot ->
                InfoCard(accent = Uphf.Teal) {
                    Text("${S2_DAYS[slot.weekday]} · ${slot.start}–${slot.end}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                    Text("${slot.className} · G1 à G${slot.groups}", color = Uphf.Teal, fontWeight = FontWeight.SemiBold)
                    val who = data.s2.teachers.filter { it.weekday == slot.weekday }.map { shortName(data.teacher(it.teacherId)) }.sorted()
                    Text(who.joinToString(" · ").ifBlank { "Intervenants à définir" }, color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (data.s2.slots.isEmpty()) item { EmptyState("Aucun créneau S2.") }
        }
        return
    }
    val rows = state.data?.classes.orEmpty().filter { it.day != null || it.startTime != null }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Emploi du temps", "Créneaux des groupes") }
        items(rows) { item ->
            InfoCard(accent = Uphf.Teal) {
                Text("${item.day ?: "Jour"} · ${item.startTime ?: "--:--"}–${item.endTime ?: "--:--"}", style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
                Text("${item.name} · ${item.module} · ${item.room ?: "Salle non définie"}", color = Uphf.Muted)
            }
        }
        if (rows.isEmpty()) item { EmptyState("Aucun créneau planifié.") }
    }
}

@Composable
private fun TeachersScreen(state: MainUiState) {
    val data = state.data
    val names = data?.teacherNames.orEmpty().entries.sortedBy { it.value }
    val s2 = data?.s1Hidden == true
    val byTeacher = data?.s2?.teachers.orEmpty().groupBy { it.teacherId }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader(if (s2) "Enseignants du S2" else "Enseignants", if (s2) "${byTeacher.size} intervenant(s) au S2" else "${names.size} enseignant(s)") }
        items(if (s2) names.sortedBy { if (it.key in byTeacher) 0 else 1 } else names, key = { it.key }) { (id, name) ->
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(Uphf.OchreSoft), contentAlignment = Alignment.Center) { Text(initials(shortName(name)), color = Uphf.Ochre, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(name, fontWeight = FontWeight.SemiBold, color = Uphf.Title)
                        if (s2) {
                            val l = byTeacher[id].orEmpty().sortedBy { it.weekday }
                            if (l.isEmpty()) Text("Aucun jour au S2", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
                            l.forEach { x -> Text("${S2_DAYS[x.weekday]} — ${if (x.codes.isEmpty()) "manipulation à définir" else x.codes.joinToString(" + ")}", color = if (x.codes.isEmpty()) Uphf.Ochre else Uphf.Teal, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }
        }
        if (names.isEmpty()) item { EmptyState("Aucun enseignant visible.") }
    }
}

@Composable
private fun ReportsScreen(state: MainUiState) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Rapports", "Synthèse par groupe") }
        items(state.reports.filter { it.totalRecords > 0 }) { report -> ReportCard(report) }
        if (state.reports.none { it.totalRecords > 0 }) item { EmptyState("Aucun rapport disponible.") }
    }
}

@Composable
private fun ReportCard(report: ReportSummary) {
    val rate = if (report.totalRecords == 0) 0f else 100f * (report.present + report.late) / report.totalRecords
    InfoCard(accent = Uphf.rateColor(rate)) {
        Text(report.title, fontWeight = FontWeight.Bold, color = Uphf.Title)
        AnimatedBar(rate / 100f, Uphf.rateColor(rate))
        Text("Présents ${report.present} · Absents ${report.absent} · Retards ${report.late} · Justifiés ${report.justified}", color = Uphf.Muted, style = MaterialTheme.typography.bodySmall)
        report.averageGrade?.let { Text("Moyenne : ${"%.2f".format(it)}/20", color = Uphf.Teal) }
    }
}

@Composable
private fun AdminScreen(state: MainUiState, viewModel: MainViewModel) {
    if (!state.isAdmin) return EmptyState("Droits administrateur requis.")
    var username by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var adminPin by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Administration", "Actions protégées et journalisées")
        FormCard("Créer un enseignant") {
            OutlinedTextField(username, { username = it }, label = { Text("Identifiant") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(fullName, { fullName = it }, label = { Text("Nom complet") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(password, { password = it }, label = { Text("Mot de passe initial") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Button(onClick = { viewModel.adminCreateTeacher(username, fullName, password) }, enabled = state.online, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("Créer le compte") }
        }
        FormCard("PIN administrateur") {
            OutlinedTextField(adminPin, { if (it.length <= 12) adminPin = it.filter(Char::isDigit) }, label = { Text("Nouveau PIN (6 à 12 chiffres)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Button(onClick = { viewModel.adminSetPin(adminPin) }, enabled = state.online && adminPin.length >= 6, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("Modifier le PIN") }
        }
        OutlinedButton(onClick = { viewModel.navigate(AppScreen.S2_ADMIN) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("Gestion du S2 : dates exclues, créneaux, planning") }
        // À partir du 12/12/2026, le S1 est masqué pour tous ; l'administrateur l'affiche ici (archives).
        if (viewModel.s1HiddenByDate()) FormCard("Archives S1") {
            val shown = viewModel.s1ArchiveShown()
            Text(if (shown) "Le S1 est affiché (archives) : séances, présences, planning S1 et Bilan S1." else "Le S1 est terminé : il est masqué partout. Affichez-le pour consulter ou corriger les séances du S1, ou générer le Bilan S1.", color = Uphf.Muted)
            Button(onClick = { viewModel.setS1Archive(!shown) }, enabled = state.online, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (shown) Uphf.Teal else Uphf.Ochre)) { Text(if (shown) "Masquer le S1" else "Afficher le S1 (archives)") }
        }
    }
}

@Composable
private fun AccountScreen(state: MainUiState, viewModel: MainViewModel) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            var cur by rememberSaveable { mutableStateOf("") }; var nw by rememberSaveable { mutableStateOf("") }; var cf by rememberSaveable { mutableStateOf("") }
            FormCard("Changer mon PIN") {
                val digits = { v: String -> v.filter(Char::isDigit).take(12) }
                OutlinedTextField(cur, { cur = digits(it) }, label = { Text("PIN actuel") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nw, { nw = digits(it) }, label = { Text(if (state.isAdmin) "Nouveau PIN (6 à 12 chiffres)" else "Nouveau PIN (6 chiffres)") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(cf, { cf = digits(it) }, label = { Text("Confirmer le nouveau PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { viewModel.changeOwnPin(cur, nw, cf); cur = ""; nw = ""; cf = "" }, enabled = state.online && cur.isNotBlank() && nw.isNotBlank() && cf.isNotBlank(),
                    shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) { Text("Changer mon PIN") }
            }
        }
        item { SectionHeader("Sécurité du compte", "Appareils de double authentification") }
        items(state.factors) { factor ->
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, null, tint = Uphf.Teal)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(factor.friendlyName, fontWeight = FontWeight.Bold, color = Uphf.Title)
                        Text(factor.status, color = Uphf.Muted)
                    }
                    OutlinedButton(onClick = { viewModel.removeMfa(factor.id) }, shape = RoundedCornerShape(50)) { Text("Retirer") }
                }
            }
        }
        item {
            Button(onClick = viewModel::beginMfaEnrollment, enabled = state.online, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Security, null); Spacer(Modifier.width(8.dp)); Text("Ajouter un appareil")
            }
        }
    }
}

@Composable
private fun FormCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Uphf.Surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Uphf.Title)
            HorizontalDivider(color = Uphf.Line)
            content()
        }
    }
}

private fun screenTitle(screen: AppScreen): String = when (screen) {
    AppScreen.HOME -> "Accueil"
    AppScreen.MAKEUP -> "À rattraper"
    AppScreen.SESSIONS -> "Séances"
    AppScreen.ATTENDANCE -> "Appel"
    AppScreen.PLANNING -> "Planning"
    AppScreen.STUDENTS -> "Étudiants"
    AppScreen.STUDENT_DETAIL -> "Fiche étudiant"
    AppScreen.LOCKED -> "Verrouillé"
    AppScreen.S2_ADMIN -> "Gestion du S2"
    AppScreen.SWAP -> "Permutation"
    AppScreen.EXPORT -> "Exports"
    AppScreen.ACCOUNTS -> "Comptes enseignants"
    AppScreen.REPORT_PDF -> "Rapport PDF"
    AppScreen.S1_CONFIG -> "Intervenants S1 (archives)"
    AppScreen.S2_TEACHERS -> "Intervenants S2"
    AppScreen.HELP -> "Aide"
    AppScreen.NOTICES -> "Avis officiels"
    AppScreen.STATS -> "Statistiques"
    AppScreen.MORE -> "Plus"
    AppScreen.CLASSES -> "Classes et groupes"
    AppScreen.TIMETABLE -> "Emploi du temps"
    AppScreen.TEACHERS -> "Enseignants"
    AppScreen.REPORTS -> "Rapports"
    AppScreen.ADMIN -> "Administration"
    AppScreen.ACCOUNT -> "Sécurité"
    else -> "Gestion Présence FST"
}
