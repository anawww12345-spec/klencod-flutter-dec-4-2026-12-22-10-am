package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.ThemeMode

@Immutable
data class BadgeTone(val container: Color, val content: Color)

@Immutable
data class YawmiSemanticColors(
  val isDark: Boolean,
  val highPriority: BadgeTone,
  val mediumPriority: BadgeTone,
  val lowPriority: BadgeTone,
  val workCategory: BadgeTone,
  val studyCategory: BadgeTone,
  val healthCategory: BadgeTone,
  val personalCategory: BadgeTone,
  val routineAccent: BadgeTone,
  val successTint: BadgeTone,
) {
  fun priorityTone(priority: TaskPriority): BadgeTone =
    when (priority) {
      TaskPriority.HIGH -> highPriority
      TaskPriority.MEDIUM -> mediumPriority
      TaskPriority.LOW -> lowPriority
    }

  fun categoryTone(category: TaskCategory): BadgeTone =
    when (category) {
      TaskCategory.WORK -> workCategory
      TaskCategory.STUDY -> studyCategory
      TaskCategory.HEALTH -> healthCategory
      TaskCategory.PERSONAL -> personalCategory
    }
}

private val LightSemanticColors =
  YawmiSemanticColors(
    isDark = false,
    highPriority = BadgeTone(HighPriorityBgLight, HighPriorityFgLight),
    mediumPriority = BadgeTone(MediumPriorityBgLight, MediumPriorityFgLight),
    lowPriority = BadgeTone(LowPriorityBgLight, LowPriorityFgLight),
    workCategory = BadgeTone(WorkBgLight, WorkFgLight),
    studyCategory = BadgeTone(StudyBgLight, StudyFgLight),
    healthCategory = BadgeTone(HealthBgLight, HealthFgLight),
    personalCategory = BadgeTone(PersonalBgLight, PersonalFgLight),
    routineAccent = BadgeTone(LightPrimaryContainer, LightPrimary),
    successTint = BadgeTone(LowPriorityBgLight, LowPriorityFgLight),
  )

private val DarkSemanticColors =
  YawmiSemanticColors(
    isDark = true,
    highPriority = BadgeTone(HighPriorityBgDark, HighPriorityFgDark),
    mediumPriority = BadgeTone(MediumPriorityBgDark, MediumPriorityFgDark),
    lowPriority = BadgeTone(LowPriorityBgDark, LowPriorityFgDark),
    workCategory = BadgeTone(WorkBgDark, WorkFgDark),
    studyCategory = BadgeTone(StudyBgDark, StudyFgDark),
    healthCategory = BadgeTone(HealthBgDark, HealthFgDark),
    personalCategory = BadgeTone(PersonalBgDark, PersonalFgDark),
    routineAccent = BadgeTone(DarkPrimaryContainer, DarkPrimary),
    successTint = BadgeTone(LowPriorityBgDark, LowPriorityFgDark),
  )

val LocalYawmiColors = staticCompositionLocalOf { LightSemanticColors }

private val YawmiLightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
  )

private val YawmiDarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
  )

val YawmiShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun YawmiTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (useDark) YawmiDarkColorScheme else YawmiLightColorScheme
  val semanticColors = if (useDark) DarkSemanticColors else LightSemanticColors

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !useDark
          isAppearanceLightNavigationBars = !useDark
        }
      }
    }
  }

  CompositionLocalProvider(
    LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalYawmiColors provides semanticColors,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = YawmiTypography,
      shapes = YawmiShapes,
      content = content,
    )
  }
}
