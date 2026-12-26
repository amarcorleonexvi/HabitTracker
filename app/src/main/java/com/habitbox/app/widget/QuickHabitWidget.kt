package com.habitbox.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.habitbox.app.HabitBoxApplication
import com.habitbox.app.MainActivity
import com.habitbox.app.data.HabitDatabase
import com.habitbox.app.data.HabitWithLogs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val HabitIdParam = ActionParameters.Key<Long>("habit_id")

class QuickHabitWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val habits = withContext(Dispatchers.IO) {
            HabitDatabase.getInstance(context).habitDao().getHabitsWithLogsOnce()
        }
        provideContent {
            QuickHabitWidgetContent(habits.take(2))
        }
    }
}

@Composable
private fun QuickHabitWidgetContent(habits: List<HabitWithLogs>) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF14141B))
            .cornerRadius(22.dp)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (habits.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Open HabitBox to add habits",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp)
                )
            }
        } else {
            habits.forEachIndexed { index, habit ->
                val completed = habit.isCompletedToday()
                val streak = habit.currentStreak()
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .background(habit.color)
                        .cornerRadius(18.dp)
                        .padding(12.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(28.dp)
                                .background(
                                    if (completed) Color.White else Color.White.copy(alpha = 0.28f)
                                )
                                .cornerRadius(14.dp)
                                .clickable(
                                    actionRunCallback<ToggleHabitAction>(
                                        actionParametersOf(HabitIdParam to habit.habit.id)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (completed) "✓" else "+",
                                style = TextStyle(
                                    color = ColorProvider(if (completed) habit.color else Color.White),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.defaultWeight())

                    Column {
                        Text(
                            text = "$streak 🔥",
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = habit.habit.title,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                if (index == 0 && habits.size > 1) {
                    Spacer(modifier = GlanceModifier.width(8.dp))
                }
            }
        }
    }
}

class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val habitId = parameters[HabitIdParam] ?: return
        val app = context.applicationContext as HabitBoxApplication
        val habits = withContext(Dispatchers.IO) {
            app.database.habitDao().getHabitsWithLogsOnce()
        }
        val target = habits.firstOrNull { it.habit.id == habitId } ?: return
        app.repository.toggleBooleanHabit(target)
    }
}

class QuickHabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickHabitWidget()
}
