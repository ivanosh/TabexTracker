package me.ivanosh.tabex.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import me.ivanosh.tabex.MainActivity
import me.ivanosh.tabex.R

object Notifications {
    private const val CHANNEL_ID = "doses"
    const val DOSE_NOTIFICATION_ID = 1

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Приём таблеток",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = "Напоминания о приёме Табекса" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun showDoseReminder(context: Context, courseDay: Int, index: Int, pillsInDay: Int) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val take = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_TAKE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle("Время принять Табекс")
            .setContentText("День $courseDay · таблетка $index из $pillsInDay")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .addAction(0, "Принял", take)
            .build()
        NotificationManagerCompat.from(context).notify(DOSE_NOTIFICATION_ID, notification)
    }

    fun cancelDoseReminder(context: Context) {
        NotificationManagerCompat.from(context).cancel(DOSE_NOTIFICATION_ID)
    }
}
