package dev.ntanda.pesabudget.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ntanda.pesabudget.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The brand moment after the system splash: logo, name and slogan, then [onDone]. */
@Composable
fun Intro(onDone: () -> Unit) {
    val logo = remember { Animatable(1f) }
    val words = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { logo.animateTo(0.92f, tween(600)) }
        words.animateTo(1f, tween(450))
        delay(700)
        onDone()
    }
    // Light status-bar icons on orange while the intro shows; the app's own setting comes back after.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as Activity).window
        val bars = WindowCompat.getInsetsController(window, view)
        val before = bars.isAppearanceLightStatusBars to bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = false
        bars.isAppearanceLightNavigationBars = false
        onDispose {
            bars.isAppearanceLightStatusBars = before.first
            bars.isAppearanceLightNavigationBars = before.second
        }
    }
    // Same flat orange and the same 288dp logo, centred, as the system splash, so the hand-over doesn't jump.
    Box(Modifier.fillMaxSize().background(Color(0xFFE8590C)), contentAlignment = Alignment.Center) {
        Image(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(288.dp).graphicsLayer { scaleX = logo.value; scaleY = logo.value },
        )
        Column(
            Modifier
                .offset(y = 128.dp)
                .graphicsLayer { alpha = words.value; translationY = (1 - words.value) * 24f },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.app_name),
                color = Color.White,
                fontFamily = Jakarta,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                letterSpacing = (-0.5).sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.slogan),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
