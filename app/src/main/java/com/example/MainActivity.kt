package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.EarthcraftProject
import com.example.data.EarthcraftRepository
import com.example.data.RegistrationDraft
import com.example.ui.EarthcraftUiState
import com.example.ui.EarthcraftViewModel
import com.example.ui.components.RkMonogramLogo
import com.example.ui.screens.AboutRkScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlueprintEditorDialog
import com.example.ui.screens.BlueprintForgeScreen
import com.example.ui.screens.CommandStudioScreen
import com.example.ui.screens.DeveloperInfoScreen
import com.example.ui.screens.EditOperatorProfileDialog
import com.example.ui.screens.RkLoadingScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.screens.TelemetryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RkCoralAlert
import com.example.ui.theme.RkCrispWhite
import com.example.ui.theme.RkDeepNavy
import com.example.ui.theme.RkElectricTurquoise
import com.example.ui.theme.RkMonoTextStyle
import com.example.ui.theme.RkMutedIce
import com.example.ui.theme.RkNavyBorder
import com.example.ui.theme.RkNavyCard
import com.example.ui.theme.RkNavySurface
import com.example.ui.theme.RkTurquoiseContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class EarthcraftDestination(val labelRes: Int, val icon: ImageVector) {
  STUDIO(R.string.nav_studio, Icons.Outlined.Dashboard),
  FORGE(R.string.nav_forge, Icons.Outlined.Build),
  TELEMETRY(R.string.nav_telemetry, Icons.Outlined.AutoGraph),
  ABOUT_RK(R.string.nav_about_rk, Icons.Outlined.Info),
  DEVELOPER_INFO(R.string.nav_developer_info, Icons.Outlined.Code),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        AppContent()
      }
    }
  }
}

@Composable
fun AppContent() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var showSplashIntro by remember { mutableStateOf(true) }
  var isCheckingAutoAuth by remember { mutableStateOf(true) }
  var pendingDraft by remember { mutableStateOf(RegistrationDraft()) }

  val authStateUser by
    Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

  LaunchedEffect(authStateUser) {
    currentUser = authStateUser
  }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      scope = scope,
    ) {
      isCheckingAutoAuth = false
    }
  }

  when {
    showSplashIntro -> {
      SplashIntroScreen(onFinished = { showSplashIntro = false })
    }
    isCheckingAutoAuth && currentUser == null -> {
      RkLoadingScreen(statusMessage = stringResource(R.string.splash_initializing))
    }
    currentUser == null -> {
      AuthScreen(
        onAuthSuccess = { draft ->
          pendingDraft = draft
          currentUser = Firebase.auth.currentUser
        }
      )
    }
    else -> {
      val user = currentUser!!
      val uid = user.uid
      key(uid) {
        EarthcraftAuthenticatedShell(
          currentUserId = uid,
          displayName = user.displayName,
          email = user.email,
          registrationDraft = pendingDraft,
          onSignOut = {
            pendingDraft = RegistrationDraft()
            signOut(credentialManager = credentialManager, scope = scope) {
              currentUser = null
            }
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EarthcraftAuthenticatedShell(
  currentUserId: String,
  displayName: String?,
  email: String?,
  registrationDraft: RegistrationDraft,
  onSignOut: () -> Unit,
) {
  val viewModel: EarthcraftViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            EarthcraftViewModel(
              repository = EarthcraftRepository(db),
              currentUserId = currentUserId,
              registrationDraft = registrationDraft,
              fallbackDisplayName = displayName,
              userEmail = email,
            )
          }
        },
    )

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  var destination by remember { mutableStateOf(EarthcraftDestination.STUDIO) }
  var editingProject by remember { mutableStateOf<EarthcraftProject?>(null) }
  var showEditorDialog by remember { mutableStateOf(false) }
  var showProfileDialog by remember { mutableStateOf(false) }

  LaunchedEffect(actionMessage) {
    val msg = actionMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  val openEditorForNew = {
    editingProject = null
    showEditorDialog = true
  }

  val openEditorForEdit: (EarthcraftProject) -> Unit = { proj ->
    editingProject = proj
    showEditorDialog = true
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(RkDeepNavy)) {
    val isExpandedScreen = maxWidth >= 840.dp

    val drawerContent: @Composable () -> Unit = {
      RkSidebarContent(
        selected = destination,
        operatorName =
          (uiState as? EarthcraftUiState.Ready)?.profile?.callsign
            ?: displayName
            ?: "RK-Operator",
        onSelectDestination = { next ->
          destination = next
          if (!isExpandedScreen) {
            scope.launch { drawerState.close() }
          }
        },
        onSignOut = {
          if (!isExpandedScreen) {
            scope.launch { drawerState.close() }
          }
          onSignOut()
        },
      )
    }

    val scaffoldBody: @Composable () -> Unit = {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = RkDeepNavy,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = RkNavySurface,
                titleContentColor = RkCrispWhite,
                navigationIconContentColor = RkElectricTurquoise,
              ),
            navigationIcon = {
              if (!isExpandedScreen) {
                IconButton(
                  onClick = { scope.launch { drawerState.open() } },
                  modifier = Modifier.testTag("sidebar_menu_button"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = stringResource(R.string.cd_menu_open),
                  )
                }
              }
            },
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                RkMonogramLogo(size = 30.dp)
                Column {
                  Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = RkCrispWhite,
                  )
                  Text(
                    text = stringResource(R.string.brand_developed_by),
                    style = RkMonoTextStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                    color = RkElectricTurquoise,
                  )
                }
              }
            },
          )
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          when (val state = uiState) {
            EarthcraftUiState.Loading -> {
              RkLoadingScreen()
            }
            is EarthcraftUiState.Error -> {
              WorkspaceErrorPane(
                message = state.message,
                onSignOut = onSignOut,
              )
            }
            is EarthcraftUiState.Ready -> {
              when (destination) {
                EarthcraftDestination.STUDIO -> {
                  CommandStudioScreen(
                    state = state,
                    onCreateBlueprint = openEditorForNew,
                    onEditBlueprint = openEditorForEdit,
                    onCycleStatus = viewModel::cycleProjectStatus,
                    onDeleteBlueprint = viewModel::deleteProject,
                    onOpenAboutRk = { destination = EarthcraftDestination.ABOUT_RK },
                    onEditProfile = { showProfileDialog = true },
                  )
                }
                EarthcraftDestination.FORGE -> {
                  BlueprintForgeScreen(
                    state = state,
                    onCreateBlueprint = openEditorForNew,
                    onEditBlueprint = openEditorForEdit,
                    onCycleStatus = viewModel::cycleProjectStatus,
                    onDeleteBlueprint = viewModel::deleteProject,
                    onBackToStudio = { destination = EarthcraftDestination.STUDIO },
                  )
                }
                EarthcraftDestination.TELEMETRY -> {
                  TelemetryScreen(
                    state = state,
                    onBackToStudio = { destination = EarthcraftDestination.STUDIO },
                  )
                }
                EarthcraftDestination.ABOUT_RK -> {
                  AboutRkScreen(
                    onBackToStudio = { destination = EarthcraftDestination.STUDIO },
                  )
                }
                EarthcraftDestination.DEVELOPER_INFO -> {
                  DeveloperInfoScreen(
                    onBackToStudio = { destination = EarthcraftDestination.STUDIO },
                  )
                }
              }
            }
          }
        }
      }
    }

    if (isExpandedScreen) {
      PermanentNavigationDrawer(
        drawerContent = {
          PermanentDrawerSheet(
            modifier = Modifier.width(290.dp),
            drawerContainerColor = RkNavySurface,
            drawerContentColor = RkCrispWhite,
          ) {
            drawerContent()
          }
        },
        content = scaffoldBody,
      )
    } else {
      ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
          ModalDrawerSheet(
            modifier = Modifier.width(296.dp),
            drawerContainerColor = RkNavySurface,
            drawerContentColor = RkCrispWhite,
          ) {
            drawerContent()
          }
        },
        content = scaffoldBody,
      )
    }
  }

  if (showEditorDialog) {
    BlueprintEditorDialog(
      initialProject = editingProject,
      isSaving = isSaving,
      onDismiss = { showEditorDialog = false },
      onSave = { title, sector, biome, elev, hydro, carbon, status, notes ->
        viewModel.saveProject(
          projectId = editingProject?.id,
          title = title,
          sector = sector,
          biomeType = biome,
          elevationMeters = elev,
          hydrationPercent = hydro,
          carbonOffsetTons = carbon,
          status = status,
          notes = notes,
          onSaved = { showEditorDialog = false },
        )
      },
    )
  }

  if (showProfileDialog) {
    val currentProfile = (uiState as? EarthcraftUiState.Ready)?.profile
    EditOperatorProfileDialog(
      profile = currentProfile,
      isSaving = isSaving,
      onDismiss = { showProfileDialog = false },
      onSave = { callsign, division ->
        viewModel.updateOperatorProfile(callsign, division) {
          showProfileDialog = false
        }
      },
    )
  }
}

@Composable
private fun RkSidebarContent(
  selected: EarthcraftDestination,
  operatorName: String,
  onSelectDestination: (EarthcraftDestination) -> Unit,
  onSignOut: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxHeight()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      // Small RK company logo + EARTHCRAFT header in Sidebar
      Surface(
        shape = MaterialTheme.shapes.large,
        color = RkDeepNavy,
        border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          RkMonogramLogo(size = 40.dp)
          Column {
            Text(
              text = stringResource(R.string.brand_title),
              style = MaterialTheme.typography.titleMedium,
              color = RkCrispWhite,
            )
            Text(
              text = stringResource(R.string.brand_developed_by),
              style = RkMonoTextStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
              color = RkElectricTurquoise,
            )
            Text(
              text = "Operator: $operatorName",
              style = MaterialTheme.typography.bodySmall,
              color = RkMutedIce,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      EarthcraftDestination.entries.forEach { dest ->
        val isSelected = selected == dest
        NavigationDrawerItem(
          label = { Text(stringResource(dest.labelRes)) },
          icon = { Icon(dest.icon, contentDescription = null) },
          selected = isSelected,
          onClick = { onSelectDestination(dest) },
          modifier = Modifier.testTag("sidebar_nav_${dest.name.lowercase()}"),
          colors =
            NavigationDrawerItemDefaults.colors(
              selectedContainerColor = RkTurquoiseContainer,
              selectedIconColor = RkElectricTurquoise,
              selectedTextColor = RkElectricTurquoise,
              unselectedContainerColor = Color.Transparent,
              unselectedIconColor = RkMutedIce,
              unselectedTextColor = RkCrispWhite,
            ),
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      HorizontalDivider(color = RkNavyBorder)
      NavigationDrawerItem(
        label = { Text(stringResource(R.string.nav_sign_out)) },
        icon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
        selected = false,
        onClick = onSignOut,
        modifier = Modifier.testTag("sidebar_sign_out"),
        colors =
          NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = RkCoralAlert.copy(alpha = 0.1f),
            unselectedIconColor = RkCoralAlert,
            unselectedTextColor = RkCoralAlert,
          ),
      )

      // Small RK footer badge inside sidebar
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = RkNavyCard,
        border = BorderStroke(1.dp, RkNavyBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          RkMonogramLogo(size = 24.dp)
          Column {
            Text(
              text = stringResource(R.string.brand_tech_project),
              style = MaterialTheme.typography.labelSmall,
              color = RkElectricTurquoise,
            )
            Text(
              text = "Created by RK",
              style = MaterialTheme.typography.bodySmall,
              color = RkMutedIce,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WorkspaceErrorPane(
  message: String,
  onSignOut: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = RkNavySurface,
      border = BorderStroke(1.dp, RkCoralAlert.copy(alpha = 0.6f)),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        RkMonogramLogo(size = 56.dp)
        Text(
          text = "RK Telemetry Sync Error",
          style = MaterialTheme.typography.titleLarge,
          color = RkCrispWhite,
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = RkMutedIce,
        )
        Button(
          onClick = onSignOut,
          modifier = Modifier.heightIn(min = 48.dp),
          colors = ButtonDefaults.buttonColors(containerColor = RkElectricTurquoise, contentColor = RkDeepNavy),
        ) {
          Text("Return to Sign In")
        }
      }
    }
  }
}
