package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EarthcraftProject
import com.example.data.ProjectStatus
import com.example.ui.EarthcraftUiState
import com.example.ui.components.RkBrandingFooter
import com.example.ui.components.RkMonogramLogo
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

@Composable
fun CommandStudioScreen(
  state: EarthcraftUiState.Ready,
  onCreateBlueprint: () -> Unit,
  onEditBlueprint: (EarthcraftProject) -> Unit,
  onCycleStatus: (EarthcraftProject) -> Unit,
  onDeleteBlueprint: (EarthcraftProject) -> Unit,
  onOpenAboutRk: () -> Unit,
  onEditProfile: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize().background(RkDeepNavy),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        HeroCommandCard(
          state = state,
          onCreateBlueprint = onCreateBlueprint,
          onOpenAboutRk = onOpenAboutRk,
        )

        OperatorIdentityStrip(
          callsign = state.profile?.callsign ?: "RK-Operator",
          divisionLabel = state.profile?.resolvedDivision()?.label ?: "Biome Architect",
          onEditProfile = onEditProfile,
        )

        TelemetryKpiRow(state = state)

        BiomeShowcaseBanner(onCreateBlueprint = onCreateBlueprint)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Active Biome Blueprints",
              style = MaterialTheme.typography.titleLarge,
              color = RkCrispWhite,
            )
            Text(
              text = "${state.projects.size} planetary sector deployments",
              style = MaterialTheme.typography.bodySmall,
              color = RkMutedIce,
            )
          }
          OutlinedButton(
            onClick = onCreateBlueprint,
            modifier = Modifier.heightIn(min = 48.dp).testTag("studio_add_blueprint_button"),
            border = BorderStroke(1.dp, RkElectricTurquoise),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RkElectricTurquoise),
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_new_blueprint))
          }
        }
      }
    }

    if (state.projects.isEmpty()) {
      item {
        EmptyBlueprintsCard(
          onCreateBlueprint = onCreateBlueprint,
          modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        )
      }
    } else {
      items(state.projects, key = { it.id }) { project ->
        BlueprintCard(
          project = project,
          onEdit = { onEditBlueprint(project) },
          onCycleStatus = { onCycleStatus(project) },
          onDelete = { onDeleteBlueprint(project) },
          modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        )
      }
    }

    item {
      RkBrandingFooter(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp))
    }
  }
}

@Composable
private fun HeroCommandCard(
  state: EarthcraftUiState.Ready,
  onCreateBlueprint: () -> Unit,
  onOpenAboutRk: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.extraLarge,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.4f)),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_earthcraft_hero_1797607015574),
        contentDescription = stringResource(R.string.cd_hero_globe),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(
                  RkDeepNavy.copy(alpha = 0.94f),
                  RkDeepNavy.copy(alpha = 0.78f),
                  RkDeepNavy.copy(alpha = 0.56f),
                )
              )
            )
      )

      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            RkMonogramLogo(size = 42.dp)
            Column {
              Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.headlineMedium,
                color = RkCrispWhite,
              )
              Text(
                text = stringResource(R.string.brand_developed_by),
                style = RkMonoTextStyle,
                color = RkElectricTurquoise,
              )
            }
          }

          CraftIndexGauge(score = state.planetaryCraftIndex)
        }

        Text(
          text = stringResource(R.string.brand_tech_project),
          style = MaterialTheme.typography.labelSmall,
          color = RkMutedIce,
        )

        Text(
          text = "Design, simulate, and monitor resilient planetary biomes, hydro-arrays, and carbon-sink ecosystems from your RK Command Studio.",
          style = MaterialTheme.typography.bodyMedium,
          color = RkCrispWhite.copy(alpha = 0.92f),
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Button(
            onClick = onCreateBlueprint,
            modifier = Modifier.heightIn(min = 48.dp).testTag("hero_craft_button"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = RkElectricTurquoise,
                contentColor = RkDeepNavy,
              ),
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_new_blueprint),
              fontWeight = FontWeight.Bold,
            )
          }

          OutlinedButton(
            onClick = onOpenAboutRk,
            modifier = Modifier.heightIn(min = 48.dp).testTag("hero_about_rk_button"),
            border = BorderStroke(1.dp, RkCrispWhite.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RkCrispWhite),
          ) {
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("About RK")
          }
        }
      }
    }
  }
}

@Composable
private fun CraftIndexGauge(score: Int) {
  Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val stroke = 6.dp.toPx()
      drawArc(
        color = RkNavyBorder,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = stroke),
      )
      drawArc(
        color = RkElectricTurquoise,
        startAngle = -90f,
        sweepAngle = (score.coerceIn(0, 100) / 100f) * 360f,
        useCenter = false,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$score",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = RkCrispWhite,
      )
      Text(
        text = "INDEX",
        style = MaterialTheme.typography.labelSmall,
        color = RkElectricTurquoise,
      )
    }
  }
}

@Composable
private fun OperatorIdentityStrip(
  callsign: String,
  divisionLabel: String,
  onEditProfile: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = RkNavyCard,
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier =
            Modifier.size(10.dp)
              .clip(CircleShape)
              .background(RkBioEmerald)
        )
        Column {
          Text(
            text = "OPERATOR: $callsign",
            style = MaterialTheme.typography.labelLarge,
            color = RkCrispWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "$divisionLabel • RK Cloud Sync Active",
            style = MaterialTheme.typography.bodySmall,
            color = RkMutedIce,
          )
        }
      }
      IconButton(
        onClick = onEditProfile,
        modifier = Modifier.testTag("edit_operator_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Edit,
          contentDescription = "Edit Operator Profile",
          tint = RkElectricTurquoise,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun TelemetryKpiRow(state: EarthcraftUiState.Ready) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    KpiTile(
      icon = Icons.Outlined.Public,
      label = "Deployed",
      value = "${state.deployedCount}/${state.projects.size}",
      accent = RkElectricTurquoise,
      modifier = Modifier.weight(1f),
    )
    KpiTile(
      icon = Icons.Outlined.WaterDrop,
      label = "Avg Hydration",
      value = "${state.averageHydration}%",
      accent = RkBioEmerald,
      modifier = Modifier.weight(1f),
    )
    KpiTile(
      icon = Icons.Outlined.Forest,
      label = "CO₂ Sink",
      value = "${state.totalCarbonOffsetTons / 1000}k t",
      accent = RkAmberTelemetry,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun KpiTile(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = RkCrispWhite,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = RkMutedIce,
      )
    }
  }
}

@Composable
private fun BiomeShowcaseBanner(onCreateBlueprint: () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_biome_horizon_1797607014660),
        contentDescription = stringResource(R.string.cd_biome_horizon),
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(96.dp).clip(MaterialTheme.shapes.medium),
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "EARTHCRAFT Biome Forge",
          style = MaterialTheme.typography.titleMedium,
          color = RkCrispWhite,
        )
        Text(
          text = "Model elevation contours, hydro balance, and carbon offsets in real time.",
          style = MaterialTheme.typography.bodySmall,
          color = RkMutedIce,
        )
        Surface(
          onClick = onCreateBlueprint,
          shape = RoundedCornerShape(999.dp),
          color = RkTurquoiseContainer,
          border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.6f)),
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.AutoGraph,
              contentDescription = null,
              tint = RkElectricTurquoise,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Launch Simulation",
              style = MaterialTheme.typography.labelLarge,
              color = RkElectricTurquoise,
            )
          }
        }
      }
    }
  }
}

@Composable
fun BlueprintCard(
  project: EarthcraftProject,
  onEdit: () -> Unit,
  onCycleStatus: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = project.resolvedStatus()
  val statusColor =
    when (status) {
      ProjectStatus.DEPLOYED -> RkBioEmerald
      ProjectStatus.ACTIVE -> RkElectricTurquoise
      ProjectStatus.SIMULATING -> RkAmberTelemetry
    }

  Surface(
    modifier = modifier.testTag("blueprint_card_${project.id}"),
    shape = MaterialTheme.shapes.large,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = project.sector,
            style = MaterialTheme.typography.labelSmall,
            color = RkElectricTurquoise,
          )
          Text(
            text = project.title,
            style = MaterialTheme.typography.titleLarge,
            color = RkCrispWhite,
          )
          Text(
            text = project.resolvedBiome().label,
            style = MaterialTheme.typography.bodySmall,
            color = RkMutedIce,
          )
        }

        Surface(
          onClick = onCycleStatus,
          shape = RoundedCornerShape(999.dp),
          color = statusColor.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.65f)),
          modifier = Modifier.heightIn(min = 48.dp).testTag("cycle_status_${project.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Sync,
              contentDescription = "Cycle status",
              tint = statusColor,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = status.label.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetricChip("ELEV", "${project.elevationMeters}m", Modifier.weight(1f))
        MetricChip("HYDRO", "${project.hydrationPercent}%", Modifier.weight(1f))
        MetricChip("CO₂", "${project.carbonOffsetTons}t", Modifier.weight(1f))
        MetricChip("SCORE", "${project.craftFeasibilityScore()}%", Modifier.weight(1f))
      }

      if (!project.notes.isNullOrBlank()) {
        Text(
          text = project.notes,
          style = MaterialTheme.typography.bodyMedium,
          color = RkMutedIce,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onEdit) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.action_edit),
            tint = RkElectricTurquoise,
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.action_delete),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = RkNavyCard,
    border = BorderStroke(1.dp, RkNavyBorder.copy(alpha = 0.8f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = RkMutedIce)
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = RkCrispWhite,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun EmptyBlueprintsCard(
  onCreateBlueprint: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Column(
      modifier = Modifier.padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Layers,
        contentDescription = null,
        tint = RkElectricTurquoise,
        modifier = Modifier.size(44.dp),
      )
      Text(
        text = "No Biome Blueprints Crafted Yet",
        style = MaterialTheme.typography.titleLarge,
        color = RkCrispWhite,
      )
      Text(
        text = "Create your first EARTHCRAFT planetary biome to track hydration, terrain elevation, and carbon offset telemetry.",
        style = MaterialTheme.typography.bodyMedium,
        color = RkMutedIce,
      )
      Button(
        onClick = onCreateBlueprint,
        modifier = Modifier.heightIn(min = 48.dp),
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
  }
}
