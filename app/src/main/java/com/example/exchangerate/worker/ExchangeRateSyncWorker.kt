package com.example.exchangerate.worker

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.exchangerate.data.ExchangeRateRepository
import com.example.exchangerate.widget.ExchangeRateWidget

class ExchangeRateSyncWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val repo = ExchangeRateRepository(context)
        val prefs = context.getSharedPreferences("exchange_prefs", Context.MODE_PRIVATE)
        val base = prefs.getString("base", "USD") ?: "USD"
        val target = prefs.getString("target", "COP") ?: "COP"
        
        val result = repo.getRate(base, target)
        return if (result.isSuccess) {
            val rate = result.getOrNull()
            if (rate != null) {
                val newRateString = "%.2f".format(java.util.Locale.getDefault(), rate.conversion_rate)
                // Update widget with new data
                val widgetId = null // This worker updates all widgets? Glance state needs GlanceId, so we can't easily grab it.
                // Wait, without glanceId we can't use updateAppWidgetState() easily... 
                // Let's use GlanceAppWidgetManager to get all GlanceIds!
                val manager = androidx.glance.appwidget.GlanceAppWidgetManager(context)
                val glanceIds = manager.getGlanceIds(ExchangeRateWidget::class.java)
                glanceIds.forEach { glanceId ->
                    updateAppWidgetState(context, glanceId) { prefs ->
                        prefs[stringPreferencesKey("rate_string")] = newRateString
                    }
                    ExchangeRateWidget().update(context, glanceId)
                }
            }
            Result.success()
        } else {
            Result.retry()
        }
    }
}
