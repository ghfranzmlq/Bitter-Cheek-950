package com.example.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var tvCurrentAlarm: TextView
    private val prefs by lazy { getSharedPreferences("alarm_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timePicker = findViewById(R.id.timePicker)
        tvCurrentAlarm = findViewById(R.id.tvCurrentAlarm)

        findViewById<Button>(R.id.btnSetAlarm).setOnClickListener { setAlarm() }
        findViewById<Button>(R.id.btnCancelAlarm).setOnClickListener { cancelAlarm() }

        updateCurrentAlarmText()
    }

    private fun setAlarm() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timePicker.hour)
            set(Calendar.MINUTE, timePicker.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If time is in the past, set for tomorrow
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmClockInfo = AlarmManager.AlarmClockInfo(calendar.timeInMillis, showIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)

        // Save alarm time
        prefs.edit()
            .putLong("alarm_time", calendar.timeInMillis)
            .apply()

        updateCurrentAlarmText()
    }

    private fun cancelAlarm() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)

        prefs.edit().remove("alarm_time").apply()
        updateCurrentAlarmText()
    }

    private fun updateCurrentAlarmText() {
        val alarmTime = prefs.getLong("alarm_time", 0)
        if (alarmTime > 0) {
            val sdf = java.text.SimpleDateFormat("HH:mm", Locale.getDefault())
            tvCurrentAlarm.text = "Alarm set for: ${sdf.format(Date(alarmTime))}"
        } else {
            tvCurrentAlarm.text = "No alarm set"
        }
    }
}
