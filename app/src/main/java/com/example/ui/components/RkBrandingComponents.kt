package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.RkCrispWhite
import com.example.ui.theme.RkDeepNavy
import com.example.ui.theme.RkElectricTurquoise
import com.example.ui.theme.RkMonoTextStyle
import com.example.ui.theme.RkMutedIce
import com.example.ui.theme.RkNavyBorder
import com.example.ui.theme.RkNavyCard
import com.example.ui.theme.RkNavySurface
import com.example.ui.theme.RkTurquoiseDim

@Composable
fun RkMonogramLogo(
  modifier: Modifier = Modifier,
  size: Dp = 72.dp,
  drawProgress: Float = 1f,
  pulseAlpha: Float = 0.28f,
  showFrame: Boolean = true,
) {
  val cd = stringResource(R.string.cd_rk_logo)
  val p = drawProgress.coerceIn(0f, 1f)

  Canvas(
    modifier = modifier.size(size).semantics { contentDescription = cd }
  ) {
    val w = this.size.width
    val h = this.size.height
    val strokeBase = w * 0.068f

    if (showFrame) {
      drawRoundRect(
        brush =
          Brush.linearGradient(
            colors = listOf(RkNavyCard, RkDeepNavy),
            start = Offset.Zero,
            end = Offset(w, h),
          ),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
      )

      drawRoundRect(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                RkElectricTurquoise.copy(alpha = 0.7f * p),
                RkCrispWhite.copy(alpha = 0.25f * p),
                RkElectricTurquoise.copy(alpha = 0.45f * p),
              )
          ),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
        style = Stroke(width = (w * 0.024f).coerceAtLeast(1.5f)),
      )
    }

    // Subtle futuristic orbital telemetry glow
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(RkElectricTurquoise.copy(alpha = pulseAlpha * p), Color.Transparent),
          center = Offset(w * 0.56f, h * 0.5f),
          radius = w * 0.52f,
        ),
      radius = w * 0.46f,
      center = Offset(w * 0.5f, h * 0.5f),
    )

    // Precision 'R' in crisp white
    val leftX = w * 0.24f
    val topY = h * 0.25f
    val midY = h * 0.51f
    val botY = h * 0.75f
    val rLoopRight = w * 0.49f

    val rVerticalProgress = (p / 0.45f).coerceIn(0f, 1f)
    if (rVerticalProgress > 0f) {
      drawLine(
        color = RkCrispWhite,
        start = Offset(leftX, topY),
        end = Offset(leftX, topY + (botY - topY) * rVerticalProgress),
        strokeWidth = strokeBase,
        cap = StrokeCap.Square,
      )
    }

    val rBowlProgress = ((p - 0.15f) / 0.5f).coerceIn(0f, 1f)
    if (rBowlProgress > 0f) {
      val bowlPath =
        Path().apply {
          moveTo(leftX, topY)
          lineTo(w * 0.39f, topY)
          cubicTo(
            rLoopRight,
            topY,
            rLoopRight,
            midY,
            w * 0.39f,
            midY,
          )
          lineTo(leftX + w * 0.04f, midY)
        }
      drawPath(
        path = bowlPath,
        color = RkCrispWhite.copy(alpha = rBowlProgress),
        style = Stroke(width = strokeBase, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }

    val rLegProgress = ((p - 0.42f) / 0.45f).coerceIn(0f, 1f)
    if (rLegProgress > 0f) {
      val legStart = Offset(w * 0.36f, midY)
      val legEnd = Offset(w * 0.52f, botY)
      drawLine(
        color = RkCrispWhite,
        start = legStart,
        end =
          Offset(
            legStart.x + (legEnd.x - legStart.x) * rLegProgress,
            legStart.y + (legEnd.y - legStart.y) * rLegProgress,
          ),
        strokeWidth = strokeBase,
        cap = StrokeCap.Round,
      )
    }

    // Interlocking 'K' in glowing electric turquoise
    val kSpineX = w * 0.57f
    val kRightX = w * 0.77f

    val kSpineProgress = ((p - 0.2f) / 0.45f).coerceIn(0f, 1f)
    if (kSpineProgress > 0f) {
      drawLine(
        color = RkElectricTurquoise,
        start = Offset(kSpineX, topY),
        end = Offset(kSpineX, topY + (botY - topY) * kSpineProgress),
        strokeWidth = strokeBase,
        cap = StrokeCap.Square,
      )
    }

    val kArmsProgress = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
    if (kArmsProgress > 0f) {
      val kPivot = Offset(kSpineX + strokeBase * 0.22f, midY)
      val kUpperEnd = Offset(kRightX, topY)
      val kLowerEnd = Offset(kRightX, botY)

      // Outer subtle turquoise bloom
      drawLine(
        color = RkElectricTurquoise.copy(alpha = 0.28f),
        start = kPivot,
        end =
          Offset(
            kPivot.x + (kUpperEnd.x - kPivot.x) * kArmsProgress,
            kPivot.y + (kUpperEnd.y - kPivot.y) * kArmsProgress,
          ),
        strokeWidth = strokeBase * 1.75f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = RkElectricTurquoise,
        start = kPivot,
        end =
          Offset(
            kPivot.x + (kUpperEnd.x - kPivot.x) * kArmsProgress,
            kPivot.y + (kUpperEnd.y - kPivot.y) * kArmsProgress,
          ),
        strokeWidth = strokeBase,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = RkElectricTurquoise.copy(alpha = 0.28f),
        start = kPivot,
        end =
          Offset(
            kPivot.x + (kLowerEnd.x - kPivot.x) * kArmsProgress,
            kPivot.y + (kLowerEnd.y - kPivot.y) * kArmsProgress,
          ),
        strokeWidth = strokeBase * 1.75f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = RkElectricTurquoise,
        start = kPivot,
        end =
          Offset(
            kPivot.x + (kLowerEnd.x - kPivot.x) * kArmsProgress,
            kPivot.y + (kLowerEnd.y - kPivot.y) * kArmsProgress,
          ),
        strokeWidth = strokeBase,
        cap = StrokeCap.Round,
      )
    }

    // Minimalist corner telemetry accent dot
    if (p > 0.7f) {
      val dotAlpha = ((p - 0.7f) / 0.3f).coerceIn(0f, 1f)
      drawRect(
        color = RkElectricTurquoise.copy(alpha = dotAlpha),
        topLeft = Offset(w * 0.78f, h * 0.16f),
        size = Size(w * 0.055f, w * 0.055f),
      )
    }
  }
}

@Composable
fun RkBrandHeaderLockup(
  modifier: Modifier = Modifier,
  logoSize: Dp = 84.dp,
  showWelcomeLine: Boolean = false,
  showCreatedByLine: Boolean = false,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    RkMonogramLogo(size = logoSize)
    Spacer(modifier = Modifier.height(16.dp))
    if (showWelcomeLine) {
      Text(
        text = stringResource(R.string.brand_welcome),
        style = MaterialTheme.typography.labelLarge,
        color = RkElectricTurquoise,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
    }
    Text(
      text = stringResource(R.string.brand_title),
      style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 3.5.sp),
      color = RkCrispWhite,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = RkNavyCard,
      border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.45f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier.size(6.dp)
              .clip(CircleShape)
              .background(RkElectricTurquoise)
        )
        Text(
          text = stringResource(R.string.brand_developed_by),
          style = RkMonoTextStyle.copy(fontSize = 11.sp),
          color = RkElectricTurquoise,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.brand_tech_project),
      style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
      color = RkMutedIce,
      textAlign = TextAlign.Center,
    )
    if (showCreatedByLine) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.brand_created_by),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = RkCrispWhite.copy(alpha = 0.9f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun RkBrandingFooter(
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = RkNavySurface.copy(alpha = 0.92f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, RkNavyBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        RkMonogramLogo(size = 34.dp)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${stringResource(R.string.brand_title)}  •  ${stringResource(R.string.brand_developed_by)}",
            style = MaterialTheme.typography.labelMedium,
            color = RkCrispWhite,
          )
          Text(
            text = stringResource(R.string.brand_tech_project),
            style = MaterialTheme.typography.labelSmall,
            color = RkElectricTurquoise,
          )
        }
      }
      HorizontalDivider(color = RkNavyBorder.copy(alpha = 0.7f))
      Text(
        text = "RK – Founder, Creator & Lead Developer of EARTHCRAFT. Independent platform engineered by RK.",
        style = MaterialTheme.typography.bodySmall,
        color = RkMutedIce,
      )
    }
  }
}
