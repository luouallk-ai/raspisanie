package ru.school.raspisanie8k2

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }
    companion object {
        val days = listOf("Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье")
        val starts = listOf("08:00","08:55","09:50","10:55","12:00","12:55","13:50","14:45")
        val ends = listOf("08:45","09:40","10:35","11:40","12:45","13:40","14:35","15:30")
        fun refresh(context: Context) {
            val mgr=AppWidgetManager.getInstance(context)
            val ids=mgr.getAppWidgetIds(ComponentName(context,ScheduleWidget::class.java))
            ids.forEach { update(context,mgr,it) }
        }
        fun update(context: Context, mgr: AppWidgetManager, id: Int) {
            val v=RemoteViews(context.packageName,R.layout.widget_schedule)
            val today=days[LocalDate.now().dayOfWeek.value-1]
            val prefs=context.getSharedPreferences("schedule",Context.MODE_PRIVATE)
            val lessons=(0..7).map { prefs.getString("$today-sub-$it","") to prefs.getString("$today-room-$it","") }
            val now=LocalTime.now()
            val next=(0..7).firstOrNull { i -> lessons[i].first!!.isNotBlank() && now.isBefore(LocalTime.parse(ends[i])) }
            v.setTextViewText(R.id.w_date,LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM",java.util.Locale("ru"))).replaceFirstChar { it.uppercase() })
            if(next==null) {
                v.setTextViewText(R.id.w_next,"Уроков больше нет")
                v.setTextViewText(R.id.w_meta,"На сегодня всё")
                v.setTextViewText(R.id.w_upcoming,"Хорошего дня!")
            } else {
                v.setTextViewText(R.id.w_next,lessons[next].first)
                v.setTextViewText(R.id.w_meta,"${starts[next]} · ${lessons[next].second?.ifBlank { "кабинет не указан" }}")
                val rest=(next+1..7).filter { lessons[it].first!!.isNotBlank() }.take(3)
                v.setTextViewText(R.id.w_upcoming,rest.joinToString("\n") { "${starts[it]}  ${lessons[it].first}  ${lessons[it].second}".trim() }.ifBlank { "Больше уроков нет" })
            }
            val intent=PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            v.setOnClickPendingIntent(R.id.w_title,intent); v.setOnClickPendingIntent(R.id.w_footer,intent)
            mgr.updateAppWidget(id,v)
        }
    }
}
