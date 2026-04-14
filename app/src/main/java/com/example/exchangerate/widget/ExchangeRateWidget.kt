package com.example.exchangerate.widget

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.currentState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.cornerRadius
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.exchangerate.worker.ExchangeRateSyncWorker
import com.example.exchangerate.data.ExchangeRateRepository
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.glance.action.clickable

class ExchangeRateWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialRateString = "Toca para actualizar"

        provideContent {
            val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
            val rateString = prefs[stringPreferencesKey("rate_string")] ?: initialRateString

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0x66FFFFFF)) // Glassmorphism base
                    .cornerRadius(28.dp) // HyperOS Corner Radius
                    .clickable(onClick = actionRunCallback<RefreshAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rateString,
                    style = TextStyle(fontSize = if (rateString == "Toca para actualizar") 18.sp else 32.sp, color = androidx.glance.color.ColorProvider(day = Color.Black, night = Color.White))
                )
            }
        }
    }
}

class ExchangeRateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ExchangeRateWidget()
}

class RefreshAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        // Trigger Light Haptic
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            vibrator.vibrate(effect)
        }

        // Direct sync instead of workmanager for instant feedback
        val prefs = context.getSharedPreferences("exchange_prefs", Context.MODE_PRIVATE)
        val base = prefs.getString("base", "USD") ?: "USD"
        val target = prefs.getString("target", "COP") ?: "COP"

        val repo = ExchangeRateRepository(context)
        val result = repo.getRate(base, target)

        val newRateString = if (result.isSuccess) {
            val rate = result.getOrNull()
            if (rate != null) {
                "%.2f".format(java.util.Locale.getDefault(), rate.conversion_rate)
            } else {
                "Error"
            }
        } else {
            "Error API"
        }

        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[stringPreferencesKey("rate_string")] = newRateString
        }
        ExchangeRateWidget().update(context, glanceId)
    }
}
