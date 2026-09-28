package me.ivanosh.tabex.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import me.ivanosh.tabex.MainActivity
import me.ivanosh.tabex.R

object Notifications {
    private const val CHANNEL_ID = "doses"
    const val DOSE_NOTIFICATION_ID = 1
    private const val RETRY_NOTIFICATION_ID = 2

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_doses_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = context.getString(R.string.channel_doses_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    // До Android 13 разрешения POST_NOTIFICATIONS нет — ориентируемся на системный переключатель.
    private fun canNotify(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun showRetryReminder(context: Context) {
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle(context.getString(R.string.retry_notification_title))
            .setContentText(context.getString(R.string.retry_notification_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.retry_notification_text)))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openApp(context))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(RETRY_NOTIFICATION_ID, notification)
    }

    fun showDoseReminder(context: Context, courseDay: Int, index: Int, pillsInDay: Int) {
        if (!canNotify(context)) return
        val openApp = openApp(context)
        val take = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_TAKE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text, courseDay, index, pillsInDay))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.notification_action_taken), take)
            .build()
        NotificationManagerCompat.from(context).notify(DOSE_NOTIFICATION_ID, notification)
    }

    fun cancelDoseReminder(context: Context) {
        NotificationManagerCompat.from(context).cancel(DOSE_NOTIFICATION_ID)
    }
}
