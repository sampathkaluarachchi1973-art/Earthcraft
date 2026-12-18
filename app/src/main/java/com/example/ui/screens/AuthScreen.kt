package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.OperatorDivision
import com.example.data.RegistrationDraft
import com.example.ui.components.RkBrandHeaderLockup
import com.example.ui.components.RkBrandingFooter
import com.example.ui.theme.RkCoralAlert
import com.example.ui.theme.RkCrispWhite
import com.example.ui.theme.RkDeepNavy
import com.example.ui.theme.RkElectricTurquoise
import com.example.ui.theme.RkMutedIce
import com.example.ui.theme.RkNavyBorder
import com.example.ui.theme.RkNavyCard
import com.example.ui.theme.RkNavySurface
import com.example.ui.theme.RkTurquoiseContainer

private enum class AuthMode {
  LOGIN,
  REGISTER,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
  onAuthSuccess: (RegistrationDraft) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var mode by remember { mutableStateOf(AuthMode.LOGIN) }
  var callsign by remember { mutableStateOf("") }
  var selectedDivision by remember { mutableStateOf(OperatorDivision.BIOME_ARCHITECT) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(RkDeepNavy)
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    // Subtle planetary backdrop image at top
    Image(
      painter = painterResource(id = R.drawable.img_earthcraft_hero_1797607015574),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxWidth().height(260.dp).alpha(0.24f),
    )
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(270.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(RkDeepNavy.copy(alpha = 0.25f), RkDeepNavy)
            )
          )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Prominent RK logo above EARTHCRAFT title with required welcome & creator copy
        RkBrandHeaderLockup(
          logoSize = 96.dp,
          showWelcomeLine = true,
          showCreatedByLine = true,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Auth Card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = RkNavySurface,
          border = BorderStroke(1.dp, RkNavyBorder),
          tonalElevation = 4.dp,
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            // Login / Register Mode Switcher
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = RkDeepNavy,
              border = BorderStroke(1.dp, RkNavyBorder),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                AuthTabButton(
                  label = stringResource(R.string.auth_tab_login),
                  selected = mode == AuthMode.LOGIN,
                  onClick = {
                    mode = AuthMode.LOGIN
                    errorMessage = null
                  },
                  modifier = Modifier.weight(1f).testTag("auth_tab_login"),
                )
                AuthTabButton(
                  label = stringResource(R.string.auth_tab_register),
                  selected = mode == AuthMode.REGISTER,
                  onClick = {
                    mode = AuthMode.REGISTER
                    errorMessage = null
                  },
                  modifier = Modifier.weight(1f).testTag("auth_tab_register"),
                )
              }
            }

            Text(
              text =
                if (mode == AuthMode.LOGIN) {
                  stringResource(R.string.auth_login_subtitle)
                } else {
                  stringResource(R.string.auth_register_subtitle)
                },
              style = MaterialTheme.typography.bodyMedium,
              color = RkMutedIce,
            )

            // Registration-specific fields
            AnimatedVisibility(visible = mode == AuthMode.REGISTER) {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                  value = callsign,
                  onValueChange = {
                    callsign = it.take(40)
                    errorMessage = null
                  },
                  label = { Text(stringResource(R.string.auth_callsign_label)) },
                  placeholder = { Text(stringResource(R.string.auth_callsign_placeholder)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Outlined.Badge,
                      contentDescription = null,
                      tint = RkElectricTurquoise,
                    )
                  },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("register_callsign_input"),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = RkElectricTurquoise,
                      unfocusedBorderColor = RkNavyBorder,
                      focusedLabelColor = RkElectricTurquoise,
                      unfocusedLabelColor = RkMutedIce,
                      focusedTextColor = RkCrispWhite,
                      unfocusedTextColor = RkCrispWhite,
                      cursorColor = RkElectricTurquoise,
                    ),
                )

                Text(
                  text = stringResource(R.string.auth_division_label),
                  style = MaterialTheme.typography.labelLarge,
                  color = RkCrispWhite,
                )

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OperatorDivision.entries.forEach { div ->
                    val selected = selectedDivision == div
                    FilterChip(
                      selected = selected,
                      onClick = { selectedDivision = div },
                      label = { Text("${div.code} • ${div.label}") },
                      modifier = Modifier.heightIn(min = 48.dp),
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = RkTurquoiseContainer,
                          selectedLabelColor = RkElectricTurquoise,
                          containerColor = RkNavyCard,
                          labelColor = RkMutedIce,
                        ),
                      border =
                        FilterChipDefaults.filterChipBorder(
                          enabled = true,
                          selected = selected,
                          borderColor = RkNavyBorder,
                          selectedBorderColor = RkElectricTurquoise,
                        ),
                    )
                  }
                }
              }
            }

            if (errorMessage != null) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = RkCoralAlert.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, RkCoralAlert.copy(alpha = 0.55f)),
              ) {
                Text(
                  text = errorMessage!!,
                  style = MaterialTheme.typography.bodyMedium,
                  color = RkCoralAlert,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Button(
              onClick = {
                if (mode == AuthMode.REGISTER && callsign.trim().length < 2) {
                  errorMessage = "Please enter an Operator Callsign (at least 2 characters)."
                  return@Button
                }
                errorMessage = null
                isLoading = true
                val draft =
                  RegistrationDraft(
                    callsign = callsign.trim(),
                    division = selectedDivision,
                    isRegistrationFlow = mode == AuthMode.REGISTER,
                  )
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = scope,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess(draft)
                  },
                  onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                  },
                  onAuthCancelled = {
                    isLoading = false
                    errorMessage = "Sign-in was cancelled. Select an account to continue."
                  },
                )
              },
              enabled = !isLoading,
              modifier =
                Modifier.fillMaxWidth()
                  .height(54.dp)
                  .testTag(
                    if (mode == AuthMode.LOGIN) "login_google_button"
                    else "register_google_button"
                  ),
              shape = MaterialTheme.shapes.medium,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = RkElectricTurquoise,
                  contentColor = RkDeepNavy,
                ),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = RkDeepNavy,
                  strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = stringResource(R.string.auth_connecting),
                  style = MaterialTheme.typography.labelLarge,
                )
              } else {
                Icon(
                  imageVector =
                    if (mode == AuthMode.LOGIN) Icons.Outlined.Lock else Icons.Outlined.PersonAdd,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text =
                    if (mode == AuthMode.LOGIN) {
                      stringResource(R.string.auth_continue_google)
                    } else {
                      stringResource(R.string.auth_register_google)
                    },
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = RkElectricTurquoise,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Secured by RK Cloud Gateway • User-isolated Firestore telemetry",
                style = MaterialTheme.typography.labelSmall,
                color = RkMutedIce,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Independence & Developer disclosure card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = RkNavyCard.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, RkNavyBorder),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = RkElectricTurquoise,
              modifier = Modifier.size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.brand_developer_full),
                style = MaterialTheme.typography.labelLarge,
                color = RkCrispWhite,
              )
              Text(
                text = stringResource(R.string.brand_independence_note),
                style = MaterialTheme.typography.bodySmall,
                color = RkMutedIce,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        RkBrandingFooter()
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun AuthTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.heightIn(min = 48.dp).clip(MaterialTheme.shapes.small).clickable(onClick = onClick),
    shape = MaterialTheme.shapes.small,
    color = if (selected) RkTurquoiseContainer else RkDeepNavy,
    border =
      if (selected) BorderStroke(1.dp, RkElectricTurquoise) else null,
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) RkElectricTurquoise else RkMutedIce,
        textAlign = TextAlign.Center,
      )
    }
  }
}
