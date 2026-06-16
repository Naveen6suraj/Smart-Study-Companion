package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity

class NotificationService(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val STUDY_CHANNEL_ID = "study_reminders_channel"
        const val VIVA_CHANNEL_ID = "viva_reminders_channel"
        const val STREAK_CHANNEL_ID = "streak_recovery_channel"
        
        const val NOTIFICATION_ID_STUDY = 1001
        const val NOTIFICATION_ID_FLASHCARD = 1002
        const val NOTIFICATION_ID_EXAM = 1003
        const val NOTIFICATION_ID_VIVA = 1004
        const val NOTIFICATION_ID_STREAK = 1005
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val studyChannel = NotificationChannel(
                STUDY_CHANNEL_ID,
                "Study & Flashcard Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Dispatches scheduled alerts reminding you to review notes or finish quizzes."
            }

            val vivaChannel = NotificationChannel(
                VIVA_CHANNEL_ID,
                "Viva oral practice alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-priority alarms reminding students of upcoming viva exams."
            }

            val streakChannel = NotificationChannel(
                STREAK_CHANNEL_ID,
                "Streak & Engagement Alerts",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications to motivate academic streaks and daily goals recovery."
            }

            notificationManager.createNotificationChannel(studyChannel)
            notificationManager.createNotificationChannel(vivaChannel)
            notificationManager.createNotificationChannel(streakChannel)
        }
    }

    private fun buildPendingIntent(notificationId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_trigger_id", notificationId)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, notificationId, intent, flags)
    }

    fun dispatchStudyReminder(subject: String, durationMin: Int) {
        val pIntent = buildPendingIntent(NOTIFICATION_ID_STUDY)
        val builder = NotificationCompat.Builder(context, STUDY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("🎓 Study Plan Alert: $subject")
            .setContentText("You scheduled a $durationMin-minute session. Dive back in to hit your goal!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIFICATION_ID_STUDY, builder.build())
        } catch (e: SecurityException) {
            // Log security permissions limitations gracefully
        }
    }

    fun dispatchFlashcardReviewReminder(deckName: String, cardsCount: Int) {
        val pIntent = buildPendingIntent(NOTIFICATION_ID_FLASHCARD)
        val builder = NotificationCompat.Builder(context, STUDY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⚡ Spaced Repetition Due: $deckName")
            .setContentText("$cardsCount flashcards are ready for review based on SM-2 scheduling.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIFICATION_ID_FLASHCARD, builder.build())
        } catch (e: SecurityException) {
        }
    }

    fun dispatchUpcomingExamReminder(examTitle: String, daysLeft: Int) {
        val pIntent = buildPendingIntent(NOTIFICATION_ID_EXAM)
        val builder = NotificationCompat.Builder(context, VIVA_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 Critical Deadline: $examTitle")
            .setContentText("Only $daysLeft days left before your exam benchmark. Check your personalized study planner revision blocks.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIFICATION_ID_EXAM, builder.build())
        } catch (e: SecurityException) {
        }
    }

    fun dispatchVivaPracticeReminder() {
        val pIntent = buildPendingIntent(NOTIFICATION_ID_VIVA)
        val builder = NotificationCompat.Builder(context, VIVA_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("🎙️ Oral Viva Coach Active")
            .setContentText("Practice your academic syllabus speaking skills now. Start an AI Voice session.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIFICATION_ID_VIVA, builder.build())
        } catch (e: SecurityException) {
        }
    }

    fun dispatchStreakRecoveryReminder(currentStreak: Int) {
        val pIntent = buildPendingIntent(NOTIFICATION_ID_STREAK)
        val builder = NotificationCompat.Builder(context, STREAK_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.btn_star_big_on)
            .setContentTitle("🔥 Day Streak at Risk!")
            .setContentText("Review one concept node now to keep your consecutive $currentStreak-day knowledge streak active.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIFICATION_ID_STREAK, builder.build())
        } catch (e: SecurityException) {
        }
    }
}
