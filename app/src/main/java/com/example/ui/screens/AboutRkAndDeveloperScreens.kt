package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.RkBrandHeaderLockup
import com.example.ui.components.RkBrandingFooter
import com.example.ui.components.RkMonogramLogo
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
fun AboutRkScreen(
  onBackToStudio: () -> Unit,
) {
  BackHandler(onBack = onBackToStudio)

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(RkDeepNavy).testTag("about_rk_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Banner featuring RK Tech Lab & Logo
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.extraLarge,
          color = RkNavySurface,
          border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.45f)),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_rk_studio_banner_1797607017039),
                contentDescription = stringResource(R.string.cd_rk_lab_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(RkDeepNavy.copy(alpha = 0.25f), RkNavySurface)
                      )
                    )
              )
              Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                RkMonogramLogo(size = 56.dp)
                Column {
                  Text(
                    text = "About RK",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RkCrispWhite,
                  )
                  Text(
                    text = stringResource(R.string.brand_tech_project),
                    style = RkMonoTextStyle,
                    color = RkElectricTurquoise,
                  )
                }
              }
            }

            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "RK is the independent technology company behind EARTHCRAFT.",
                style = MaterialTheme.typography.titleMedium,
                color = RkCrispWhite,
              )
              Text(
                text = "Founded to pioneer precision ecological modeling and planetary engineering software, RK builds self-contained platforms that empower architects, scientists, and operators to design sustainable terrains, hydro-arrays, and carbon-resilient ecosystems.",
                style = MaterialTheme.typography.bodyMedium,
                color = RkMutedIce,
              )
              Surface(
                shape = MaterialTheme.shapes.small,
                color = RkNavyCard,
                border = BorderStroke(1.dp, RkNavyBorder),
              ) {
                Text(
                  text = stringResource(R.string.brand_independence_note),
                  style = MaterialTheme.typography.bodySmall,
                  color = RkCrispWhite.copy(alpha = 0.9f),
                  modifier = Modifier.padding(12.dp),
                )
              }
            }
          }
        }

        // Core Technology Pillars
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = RkNavySurface,
          border = BorderStroke(1.dp, RkNavyBorder),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "RK Engineering Principles",
              style = MaterialTheme.typography.titleLarge,
              color = RkCrispWhite,
            )
            PillarRow(
              icon = Icons.Outlined.Architecture,
              title = "Precision Planetary Modeling",
              subtitle = "Real-time biome feasibility scoring across elevation, hydration, and carbon offset vectors.",
            )
            PillarRow(
              icon = Icons.Outlined.Memory,
              title = "Zero-Clutter Futuristic UI",
              subtitle = "Crafted on a deep navy and electric turquoise telemetry design language by RK.",
            )
            PillarRow(
              icon = Icons.Outlined.Shield,
              title = "Zero-Trust Cloud Isolation",
              subtitle = "Every operator workspace is strictly isolated per authenticated identity in cloud storage.",
            )
          }
        }

        // Embedded Developer Information Section
        DeveloperInformationCard()

        RkBrandingFooter()
      }
    }
  }
}

@Composable
fun DeveloperInfoScreen(
  onBackToStudio: () -> Unit,
) {
  BackHandler(onBack = onBackToStudio)

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(RkDeepNavy).testTag("developer_info_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.extraLarge,
          color = RkNavySurface,
          border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            RkBrandHeaderLockup(
              logoSize = 84.dp,
              showWelcomeLine = false,
              showCreatedByLine = true,
            )
          }
        }

        DeveloperInformationCard()

        RkBrandingFooter()
      }
    }
  }
}

@Composable
fun DeveloperInformationCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("developer_info_card"),
    shape = MaterialTheme.shapes.large,
    color = RkNavySurface,
    border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        RkMonogramLogo(size = 44.dp)
        Column {
          Text(
            text = "Developer Information",
            style = MaterialTheme.typography.titleLarge,
            color = RkCrispWhite,
          )
          Text(
            text = "OFFICIAL PLATFORM CREATOR & OWNERSHIP",
            style = RkMonoTextStyle,
            color = RkElectricTurquoise,
          )
        }
      }

      HorizontalDivider(color = RkNavyBorder)

      InfoSpecRow(
        icon = Icons.Outlined.Person,
        label = "Founder, Creator & Lead Developer",
        value = stringResource(R.string.brand_developer_full),
      )
      InfoSpecRow(
        icon = Icons.Outlined.Verified,
        label = "Company Identity",
        value = "RK (Independent Technology Company)",
      )
      InfoSpecRow(
        icon = Icons.Outlined.Code,
        label = "Platform Classification",
        value = "${stringResource(R.string.brand_title)} • ${stringResource(R.string.brand_developed_by)} • ${stringResource(R.string.brand_tech_project)}",
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = RkTurquoiseContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.45f)),
      ) {
        Text(
          text = "All architecture, visual identity, RK monogram branding, and EARTHCRAFT platform engineering are authored and led by RK as an independent technology initiative.",
          style = MaterialTheme.typography.bodySmall,
          color = RkCrispWhite,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
  }
}

@Composable
private fun PillarRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Surface(
      shape = MaterialTheme.shapes.small,
      color = RkTurquoiseContainer,
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = RkElectricTurquoise,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = RkCrispWhite,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = RkMutedIce,
      )
    }
  }
}

@Composable
private fun InfoSpecRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = RkBioEmerald,
      modifier = Modifier.size(20.dp).padding(top = 2.dp),
    )
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = RkMutedIce,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = RkCrispWhite,
      )
    }
  }
}
