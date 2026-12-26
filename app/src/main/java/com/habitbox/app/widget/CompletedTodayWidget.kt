package com.habitbox.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.habitbox.app.MainActivity
import com.habitbox.app.data.HabitDatabase
import com.habitbox.app.data.HabitWithLogs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CompletedTodayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val habits = withContext(Dispatchers.IO) {
            HabitDatabase.getInstance(context).habitDao().getHabitsWithLogsOnce()
        }
        provideContent {
            CompletedTodayWidgetContent(habits)
        }
    }
}

@Composable
private fun CompletedTodayWidgetContent(habits: List<HabitWithLogs>) {
    val completed = habits.filter { it.isCompletedToday() }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF14141B))
            .cornerRadius(22.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Completed today",
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF4CAF50)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = completed.size.toString(),
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        if (completed.isEmpty()) {
            Text(
                text = "No habits completed yet today.",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFB8B8C7)),
                    fontSize = 12.sp
                )
            )
        } else {
            completed.take(3).forEach { item ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(item.color)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.habit.title,
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${item.currentStreak()} 🔥",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
        }
    }
}

class CompletedTodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompletedTodayWidget()
}
