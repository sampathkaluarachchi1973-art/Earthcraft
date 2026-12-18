package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiomeType
import com.example.data.EarthcraftProject
import com.example.data.OperatorDivision
import com.example.data.ProjectStatus
import com.example.data.UserProfile
import com.example.ui.EarthcraftUiState
import com.example.ui.components.RkBrandingFooter
import com.example.ui.theme.RkAmberTelemetry
import com.example.ui.theme.RkBioEmerald
import com.example.ui.theme.RkCrispWhite
import com.example.ui.theme.RkDeepNavy
import com.example.ui.theme.RkElectricTurquoise
import com.example.ui.theme.RkMonoTextStyle
import com.example.ui.theme.RkMutedIce
import com.example.ui.theme.RkNavyBorder
import com.example.ui.theme.RkNavyCard
import com.example.ui.theme.RkNavySurface
import com.example.ui.theme.RkTurquoiseContainer
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintForgeScreen(
  state: EarthcraftUiState.Ready,
  onCreateBlueprint: () -> Unit,
  onEditBlueprint: (EarthcraftProject) -> Unit,
  onCycleStatus: (EarthcraftProject) -> Unit,
  onDeleteBlueprint: (EarthcraftProject) -> Unit,
  onBackToStudio: () -> Unit,
) {
  BackHandler(onBack = onBackToStudio)
  var selectedBiomeFilter by remember { mutableStateOf<BiomeType?>(null) }

  val filteredProjects =
    remember(state.projects, selectedBiomeFilter) {
      if (selectedBiomeFilter == null) state.projects
      else state.projects.filter { it.resolvedBiome() == selectedBiomeFilter }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(RkDeepNavy),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Blueprint Forge",
              style = MaterialTheme.typography.headlineMedium,
              color = RkCrispWhite,
            )
            Text(
              text = "Craft & calibrate EARTHCRAFT planetary modules",
              style = MaterialTheme.typography.bodySmall,
              color = RkMutedIce,
            )
          }
          Button(
            onClick = onCreateBlueprint,
            modifier = Modifier.heightIn(min = 48.dp).testTag("forge_new_blueprint"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = RkElectricTurquoise,
                contentColor = RkDeepNavy,
              ),
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_new_blueprint))
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.FilterList,
            contentDescription = null,
            tint = RkElectricTurquoise,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Filter by Biome",
            style = MaterialTheme.typography.labelLarge,
            color = RkCrispWhite,
          )
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedBiomeFilter == null,
            onClick = { selectedBiomeFilter = null },
            label = { Text("All (${state.projects.size})") },
            modifier = Modifier.heightIn(min = 48.dp),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RkTurquoiseContainer,
                selectedLabelColor = RkElectricTurquoise,
                containerColor = RkNavyCard,
                labelColor = RkMutedIce,
              ),
          )
          BiomeType.entries.forEach { biome ->
            FilterChip(
              selected = selectedBiomeFilter == biome,
              onClick = {
                selectedBiomeFilter = if (selectedBiomeFilter == biome) null else biome
              },
              label = { Text(biome.label) },
              modifier = Modifier.heightIn(min = 48.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RkTurquoiseContainer,
                  selectedLabelColor = RkElectricTurquoise,
                  containerColor = RkNavyCard,
                  labelColor = RkMutedIce,
                ),
            )
          }
        }
      }
    }

    items(filteredProjects, key = { it.id }) { project ->
      BlueprintCard(
        project = project,
        onEdit = { onEditBlueprint(project) },
        onCycleStatus = { onCycleStatus(project) },
        onDelete = { onDeleteBlueprint(project) },
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
      )
    }

    item {
      RkBrandingFooter(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp))
    }
  }
}

@Composable
fun TelemetryScreen(
  state: EarthcraftUiState.Ready,
  onBackToStudio: () -> Unit,
) {
  BackHandler(onBack = onBackToStudio)

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(RkDeepNavy),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Planetary Telemetry & Yield",
          style = MaterialTheme.typography.headlineMedium,
          color = RkCrispWhite,
        )
        Text(
          text = "Live ecological simulation metrics computed from your RK Cloud blueprints.",
          style = MaterialTheme.typography.bodyMedium,
          color = RkMutedIce,
        )

        TerrainContourChartCard(projects = state.projects)

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = RkNavySurface,
          border = BorderStroke(1.dp, RkNavyBorder),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Insights,
                contentDescription = null,
                tint = RkElectricTurquoise,
              )
              Text(
                text = "Biome Resilience Breakdown",
                style = MaterialTheme.typography.titleLarge,
                color = RkCrispWhite,
              )
            }

            if (state.projects.isEmpty()) {
              Text(
                text = "Craft at least one blueprint in the Forge to populate live telemetry streams.",
                style = MaterialTheme.typography.bodyMedium,
                color = RkMutedIce,
              )
            } else {
              state.projects.forEach { proj ->
                val score = proj.craftFeasibilityScore()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = proj.title,
                      style = MaterialTheme.typography.labelLarge,
                      color = RkCrispWhite,
                    )
                    Text(
                      text = "$score%  •  ${proj.carbonOffsetTons}t CO₂/yr",
                      style = RkMonoTextStyle,
                      color = RkElectricTurquoise,
                    )
                  }
                  LinearProgressIndicator(
                    progress = { (score / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = if (score >= 85) RkBioEmerald else RkElectricTurquoise,
                    trackColor = RkNavyCard,
                  )
                }
              }
            }
          }
        }
      }
    }

    item {
      RkBrandingFooter(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp))
    }
  }
}

@Composable
private fun TerrainContourChartCard(projects: List<EarthcraftProject>) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Elevation & Hydration Waveform",
          style = MaterialTheme.typography.titleMedium,
          color = RkCrispWhite,
        )
        Text(
          text = "RK TELEMETRY CORE",
          style = RkMonoTextStyle,
          color = RkElectricTurquoise,
        )
      }

      Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width
        val h = size.height
        val gridRows = 4
        for (i in 0..gridRows) {
          val y = h * (i.toFloat() / gridRows)
          drawLine(
            color = RkNavyBorder.copy(alpha = 0.45f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        val points =
          if (projects.size >= 2) {
            projects.map { (it.hydrationPercent.coerceIn(10L, 100L) / 100f) }
          } else {
            listOf(0.58f, 0.72f, 0.66f, 0.88f, 0.81f, 0.94f)
          }

        val elevPoints =
          if (projects.size >= 2) {
            projects.map { (it.elevationMeters.coerceIn(50L, 9000L) / 9000f) }
          } else {
            listOf(0.24f, 0.45f, 0.38f, 0.62f, 0.51f, 0.74f)
          }

        val hydroPath = Path()
        val elevPath = Path()
        val count = points.size
        points.forEachIndexed { index, v ->
          val x = if (count == 1) w / 2f else w * (index.toFloat() / (count - 1))
          val y = h - (v * (h * 0.78f)) - h * 0.1f
          if (index == 0) hydroPath.moveTo(x, y) else hydroPath.lineTo(x, y)

          val ev = elevPoints.getOrElse(index) { 0.4f }
          val ey = h - (ev * (h * 0.78f)) - h * 0.1f
          if (index == 0) elevPath.moveTo(x, ey) else elevPath.lineTo(x, ey)
        }

        drawPath(
          path = elevPath,
          color = RkAmberTelemetry.copy(alpha = 0.85f),
          style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
          path = hydroPath,
          brush = Brush.horizontalGradient(listOf(RkElectricTurquoise, RkBioEmerald)),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("— Hydration Stability", style = MaterialTheme.typography.labelSmall, color = RkElectricTurquoise)
        Text("— Terrain Elevation", style = MaterialTheme.typography.labelSmall, color = RkAmberTelemetry)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintEditorDialog(
  initialProject: EarthcraftProject?,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    sector: String,
    biomeType: BiomeType,
    elevationMeters: Int,
    hydrationPercent: Int,
    carbonOffsetTons: Int,
    status: ProjectStatus,
    notes: String,
  ) -> Unit,
) {
  var title by remember { mutableStateOf(initialProject?.title ?: "") }
  var sector by remember { mutableStateOf(initialProject?.sector ?: "SECTOR-4K • 12.80°N") }
  var biomeType by remember {
    mutableStateOf(initialProject?.resolvedBiome() ?: BiomeType.TERRARIUM)
  }
  var elevation by remember {
    mutableFloatStateOf((initialProject?.elevationMeters ?: 450L).toFloat())
  }
  var hydration by remember {
    mutableFloatStateOf((initialProject?.hydrationPercent ?: 78L).toFloat())
  }
  var carbon by remember {
    mutableFloatStateOf((initialProject?.carbonOffsetTons ?: 12000L).toFloat())
  }
  var status by remember {
    mutableStateOf(initialProject?.resolvedStatus() ?: ProjectStatus.SIMULATING)
  }
  var notes by remember { mutableStateOf(initialProject?.notes ?: "") }
  var validationError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = RkNavySurface,
    titleContentColor = RkCrispWhite,
    textContentColor = RkCrispWhite,
    title = {
      Text(
        text = if (initialProject == null) "Craft EARTHCRAFT Blueprint" else "Edit Blueprint",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it.take(60)
            validationError = null
          },
          label = { Text("Blueprint Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
          colors = editorFieldColors(),
        )

        OutlinedTextField(
          value = sector,
          onValueChange = {
            sector = it.take(40)
            validationError = null
          },
          label = { Text("Sector Coordinates") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("editor_sector_input"),
          colors = editorFieldColors(),
        )

        Text("Biome Classification", style = MaterialTheme.typography.labelLarge, color = RkCrispWhite)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          BiomeType.entries.forEach { b ->
            FilterChip(
              selected = biomeType == b,
              onClick = { biomeType = b },
              label = { Text(b.label) },
              modifier = Modifier.heightIn(min = 48.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RkTurquoiseContainer,
                  selectedLabelColor = RkElectricTurquoise,
                  containerColor = RkNavyCard,
                  labelColor = RkMutedIce,
                ),
            )
          }
        }

        Text("Elevation: ${elevation.roundToInt()} m", style = MaterialTheme.typography.labelMedium, color = RkElectricTurquoise)
        Slider(
          value = elevation,
          onValueChange = { elevation = it },
          valueRange = 0f..9000f,
          colors = SliderDefaults.colors(thumbColor = RkElectricTurquoise, activeTrackColor = RkElectricTurquoise),
        )

        Text("Hydration Level: ${hydration.roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = RkBioEmerald)
        Slider(
          value = hydration,
          onValueChange = { hydration = it },
          valueRange = 0f..100f,
          colors = SliderDefaults.colors(thumbColor = RkBioEmerald, activeTrackColor = RkBioEmerald),
        )

        Text("Annual Carbon Offset: ${carbon.roundToInt()} tons", style = MaterialTheme.typography.labelMedium, color = RkAmberTelemetry)
        Slider(
          value = carbon,
          onValueChange = { carbon = it },
          valueRange = 0f..50000f,
          colors = SliderDefaults.colors(thumbColor = RkAmberTelemetry, activeTrackColor = RkAmberTelemetry),
        )

        Text("Lifecycle Status", style = MaterialTheme.typography.labelLarge, color = RkCrispWhite)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ProjectStatus.entries.forEach { s ->
            FilterChip(
              selected = status == s,
              onClick = { status = s },
              label = { Text(s.label) },
              modifier = Modifier.heightIn(min = 48.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RkTurquoiseContainer,
                  selectedLabelColor = RkElectricTurquoise,
                  containerColor = RkNavyCard,
                  labelColor = RkMutedIce,
                ),
            )
          }
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(300) },
          label = { Text("Engineering Notes (optional)") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
          colors = editorFieldColors(),
        )

        if (validationError != null) {
          Text(
            text = validationError!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.trim().length < 2) {
            validationError = "Blueprint name must be at least 2 characters."
            return@Button
          }
          if (sector.trim().length < 2) {
            validationError = "Sector coordinates must be at least 2 characters."
            return@Button
          }
          onSave(
            title.trim(),
            sector.trim(),
            biomeType,
            elevation.roundToInt(),
            hydration.roundToInt(),
            carbon.roundToInt(),
            status,
            notes.trim(),
          )
        },
        enabled = !isSaving,
        modifier = Modifier.heightIn(min = 48.dp).testTag("editor_save_button"),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = RkElectricTurquoise,
            contentColor = RkDeepNavy,
          ),
      ) {
        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.action_save_blueprint), fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(stringResource(R.string.action_cancel), color = RkMutedIce)
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditOperatorProfileDialog(
  profile: UserProfile?,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (callsign: String, division: OperatorDivision) -> Unit,
) {
  var callsign by remember { mutableStateOf(profile?.callsign ?: "") }
  var division by remember {
    mutableStateOf(profile?.resolvedDivision() ?: OperatorDivision.BIOME_ARCHITECT)
  }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = RkNavySurface,
    titleContentColor = RkCrispWhite,
    textContentColor = RkCrispWhite,
    title = { Text("Update RK Operator Profile") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = callsign,
          onValueChange = {
            callsign = it.take(40)
            error = null
          },
          label = { Text(stringResource(R.string.auth_callsign_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = editorFieldColors(),
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OperatorDivision.entries.forEach { div ->
            FilterChip(
              selected = division == div,
              onClick = { division = div },
              label = { Text(div.label) },
              modifier = Modifier.heightIn(min = 48.dp),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RkTurquoiseContainer,
                  selectedLabelColor = RkElectricTurquoise,
                  containerColor = RkNavyCard,
                  labelColor = RkMutedIce,
                ),
            )
          }
        }
        if (error != null) {
          Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (callsign.trim().length < 2) {
            error = "Callsign must be at least 2 characters."
            return@Button
          }
          onSave(callsign.trim(), division)
        },
        enabled = !isSaving,
        modifier = Modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RkElectricTurquoise, contentColor = RkDeepNavy),
      ) {
        Text("Save Profile", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(stringResource(R.string.action_cancel), color = RkMutedIce)
      }
    },
  )
}

@Composable
private fun editorFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RkElectricTurquoise,
    unfocusedBorderColor = RkNavyBorder,
    focusedLabelColor = RkElectricTurquoise,
    unfocusedLabelColor = RkMutedIce,
    focusedTextColor = RkCrispWhite,
    unfocusedTextColor = RkCrispWhite,
    cursorColor = RkElectricTurquoise,
  )
