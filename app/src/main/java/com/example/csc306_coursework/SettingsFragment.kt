package com.example.csc306_coursework

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Switch
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.*

class SettingsFragment : Fragment() {
    private lateinit var notificationSwitch: Switch
    private lateinit var timeTextView: TextView
    private lateinit var timeButton: Button
    private lateinit var appearanceSwitch: Switch
    private var selectedTime: Calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        // Initialize UI components
        notificationSwitch = view.findViewById(R.id.notifications_switch)
        timeTextView = view.findViewById(R.id.notification_time_text)
        timeButton = view.findViewById(R.id.notification_time_button)
        appearanceSwitch = view.findViewById(R.id.appearance_switch)

        // Load saved preferences
        loadPreferences()

        // Set up listeners
        timeButton.setOnClickListener { showTimePicker() }
        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) scheduleNotification() else cancelNotification()
            savePreferences()
        }
        appearanceSwitch.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            savePreferences()
        }

        return view
    }

    private fun showTimePicker() {
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedTime.set(Calendar.MINUTE, minute)
                timeTextView.text = String.format("%02d:%02d", hourOfDay, minute)
                savePreferences()
            },
            selectedTime.get(Calendar.HOUR_OF_DAY),
            selectedTime.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }

    private fun scheduleNotification() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), NotificationReceiver::class.java)

        // Check if the app can schedule exact alarms (for Android 12 and above)
        if (alarmManager.canScheduleExactAlarms()) {
            // Use FLAG_IMMUTABLE since we're not changing the PendingIntent later
            val pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE // This flag makes the PendingIntent immutable
            )

            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                selectedTime.timeInMillis,
                pendingIntent
            )

            Toast.makeText(context, "Notification Scheduled", Toast.LENGTH_SHORT).show()
        } else {
            // Handle the case where the app cannot schedule exact alarms
            Toast.makeText(context, "Permission to schedule exact alarms is required", Toast.LENGTH_LONG).show()

            // Optionally, redirect the user to the app settings to grant permission
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            val uri = Uri.fromParts("package", requireContext().packageName, null)
            intent.data = uri
            startActivity(intent)
        }
    }

    private fun cancelNotification() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), NotificationReceiver::class.java)

        // Use FLAG_IMMUTABLE here as well
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE // Ensure the PendingIntent is immutable when cancelling
        )
        alarmManager.cancel(pendingIntent)
        Toast.makeText(context, "Notification Cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun savePreferences() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val db = FirebaseFirestore.getInstance()
        val preferences = hashMapOf(
            "notificationsEnabled" to notificationSwitch.isChecked,
            "notificationTime" to selectedTime.timeInMillis,
            "darkMode" to appearanceSwitch.isChecked
        )
        userId?.let {
            db.collection("users").document(it).set(preferences, SetOptions.merge())
        }
    }

    private fun loadPreferences() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        userId?.let {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(it).get().addOnSuccessListener { document ->
                if (document != null) {
                    notificationSwitch.isChecked = document.getBoolean("notificationsEnabled") ?: false
                    val timeInMillis = document.getLong("notificationTime") ?: Calendar.getInstance().timeInMillis
                    selectedTime.timeInMillis = timeInMillis
                    timeTextView.text = String.format(
                        "%02d:%02d",
                        selectedTime.get(Calendar.HOUR_OF_DAY),
                        selectedTime.get(Calendar.MINUTE)
                    )
                    appearanceSwitch.isChecked = document.getBoolean("darkMode") ?: false
                }
            }
        }
    }
}

