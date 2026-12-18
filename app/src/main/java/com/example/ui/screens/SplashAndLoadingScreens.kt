package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.RkMonogramLogo
import com.example.ui.theme.RkCrispWhite
import com.example.ui.theme.RkDeepNavy
import com.example.ui.theme.RkElectricTurquoise
import com.example.ui.theme.RkMonoTextStyle
import com.example.ui.theme.RkMutedIce
import com.example.ui.theme.RkNavyBorder
import com.example.ui.theme.RkNavyCard
import com.example.ui.theme.RkNavySurface
import kotlinx.coroutines.delay

@Composable
fun SplashIntroScreen(
  onFinished: () -> Unit,
) {
  val logoDrawProgress = remember { Animatable(0f) }
  var showWordmark by remember { mutableStateOf(false) }
  var showSubBadges by remember { mutableStateOf(false) }

  val infinite = rememberInfiniteTransition(label = "splash_orbit")
  val ringSweep by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
      label = "ring_sweep",
    )
  val pulseAlpha by
    infinite.animateFloat(
      initialValue = 0.20f,
      targetValue = 0.45f,
      animationSpec = infiniteRepeatable(tween(1400), repeatMode = RepeatMode.Reverse),
      label = "pulse_alpha",
    )

  LaunchedEffect(Unit) {
    logoDrawProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
    )
    showWordmark = true
    delay(240)
    showSubBadges = true
    delay(1150)
    onFinished()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(RkDeepNavy, Color(0xFF0A1933), RkDeepNavy)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .clickable { onFinished() }
        .testTag("splash_intro_screen"),
    contentAlignment = Alignment.Center,
  ) {
    // Background tech grid & orbital ring
    Canvas(modifier = Modifier.fillMaxSize()) {
      val step = 56.dp.toPx()
      var x = 0f
      while (x < size.width) {
        drawLine(
          color = RkNavyBorder.copy(alpha = 0.22f),
          start = Offset(x, 0f),
          end = Offset(x, size.height),
          strokeWidth = 1f,
        )
        x += step
      }
      var y = 0f
      while (y < size.height) {
        drawLine(
          color = RkNavyBorder.copy(alpha = 0.22f),
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1f,
        )
        y += step
      }

      val radius = minOf(size.width, size.height) * 0.34f
      val center = Offset(size.width / 2f, size.height * 0.42f)
      drawCircle(
        color = RkElectricTurquoise.copy(alpha = 0.14f),
        radius = radius,
        center = center,
        style = Stroke(width = 2f),
      )
      drawArc(
        color = RkElectricTurquoise.copy(alpha = 0.65f),
        startAngle = ringSweep,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
        style = Stroke(width = 3.5f),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      RkMonogramLogo(
        size = 116.dp,
        drawProgress = logoDrawProgress.value,
        pulseAlpha = pulseAlpha,
      )

      Spacer(modifier = Modifier.height(28.dp))

      AnimatedVisibility(
        visible = showWordmark,
        enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 4 },
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.brand_title),
            style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 5.sp),
            color = RkCrispWhite,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = RkNavyCard,
            border = BorderStroke(1.dp, RkElectricTurquoise.copy(alpha = 0.5f)),
          ) {
            Text(
              text = stringResource(R.string.brand_developed_by),
              style = RkMonoTextStyle,
              color = RkElectricTurquoise,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      AnimatedVisibility(
        visible = showSubBadges,
        enter = fadeIn(tween(380)),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Text(
            text = stringResource(R.string.brand_tech_project),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
            color = RkMutedIce,
            textAlign = TextAlign.Center,
          )
          LinearProgressIndicator(
            modifier = Modifier.width(180.dp).height(3.dp),
            color = RkElectricTurquoise,
            trackColor = RkNavyCard,
          )
          Text(
            text = stringResource(R.string.splash_initializing),
            style = MaterialTheme.typography.labelSmall,
            color = RkMutedIce.copy(alpha = 0.85f),
          )
        }
      }
    }

    Text(
      text = "RK TECHNOLOGY STUDIO  •  TAP TO CONTINUE",
      style = MaterialTheme.typography.labelSmall,
      color = RkMutedIce.copy(alpha = 0.65f),
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
    )
  }
}

@Composable
fun RkLoadingScreen(
  statusMessage: String = stringResource(R.string.loading_workspace),
) {
  val infinite = rememberInfiniteTransition(label = "loading_pulse")
  val pulse by
    infinite.animateFloat(
      initialValue = 0.18f,
      targetValue = 0.45f,
      animationSpec = infiniteRepeatable(tween(950), repeatMode = RepeatMode.Reverse),
      label = "pulse",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(RkDeepNavy)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("rk_loading_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      RkMonogramLogo(size = 82.dp, pulseAlpha = pulse)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.brand_title),
        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 3.sp),
        color = RkCrispWhite,
      )
      Text(
        text = stringResource(R.string.brand_developed_by),
        style = RkMonoTextStyle,
        color = RkElectricTurquoise,
      )
      Text(
        text = stringResource(R.string.brand_tech_project),
        style = MaterialTheme.typography.labelSmall,
        color = RkMutedIce,
      )
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        modifier = Modifier.width(200.dp).height(4.dp),
        color = RkElectricTurquoise,
        trackColor = RkNavySurface,
      )
      Text(
        text = statusMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = RkMutedIce,
        textAlign = TextAlign.Center,
      )
    }
  }
}
