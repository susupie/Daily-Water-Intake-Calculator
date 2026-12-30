package my.utem.ftmk.dailywatercalculatorintake.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsFragment : Fragment() {

    private lateinit var switchReminders: SwitchMaterial
    private lateinit var switchSoundVibration: SwitchMaterial
    private lateinit var actvInterval: AutoCompleteTextView
    private lateinit var btnTestNotification: AppCompatButton
    private lateinit var prefManager: SharedPrefManager

    private val intervalOptions = arrayOf("Every 1 hour", "Every 2 hours", "Every 3 hours", "Every 4 hours")
    private val CHANNEL_ID = "water_reminder_channel"

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scheduleTestNotification()
        } else {
            Toast.makeText(requireContext(), "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        prefManager = SharedPrefManager.getInstance(requireContext())

        switchReminders = view.findViewById(R.id.switch_reminders)
        switchSoundVibration = view.findViewById(R.id.switch_sound_vibration)
        actvInterval = view.findViewById(R.id.actv_reminder_interval)
        btnTestNotification = view.findViewById(R.id.btnTestNotification)

        createNotificationChannel()
        setupDropdown()
        loadSettings()
        setupListeners()

        return view
    }

    private fun setupDropdown() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, intervalOptions)
        actvInterval.setAdapter(adapter)
    }

    private fun loadSettings() {
        switchReminders.isChecked = prefManager.isReminderEnabled()
        switchSoundVibration.isChecked = prefManager.isSoundVibrationEnabled()
        actvInterval.setText(prefManager.getReminderInterval(), false)
    }

    private fun setupListeners() {
        switchReminders.setOnCheckedChangeListener { _, isChecked ->
            saveSettings()
            val stateText = if (isChecked) "ON 🔔" else "OFF 🔕"
            Toast.makeText(requireContext(), "Water Reminders set to $stateText", Toast.LENGTH_SHORT).show()
        }

        switchSoundVibration.setOnCheckedChangeListener { _, isChecked ->
            saveSettings()
            val stateText = if (isChecked) "Enabled 🔊" else "Disabled 🔇"
            Toast.makeText(requireContext(), "Sound & Vibration $stateText", Toast.LENGTH_SHORT).show()
        }

        actvInterval.setOnItemClickListener { parent, _, position, _ ->
            val selectedInterval = parent.getItemAtPosition(position).toString()
            saveSettings()
            Toast.makeText(requireContext(), "Reminder interval set to: $selectedInterval", Toast.LENGTH_SHORT).show()
        }

        btnTestNotification.setOnClickListener {
            checkAndRequestNotificationPermission()
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                scheduleTestNotification()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleTestNotification()
        }
    }

    private fun scheduleTestNotification() {
        Toast.makeText(requireContext(), "⏰ Reminder scheduled! Please wait 10 seconds...", Toast.LENGTH_LONG).show()

        Handler(Looper.getMainLooper()).postDelayed({
            showWaterNotification()
        }, 10000)
    }

    @SuppressLint("MissingPermission")
    private fun showWaterNotification() {
        val builder = NotificationCompat.Builder(requireContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Water Reminder 💧")
            .setContentText("Time to drink a glass of water! Stay hydrated.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        NotificationManagerCompat.from(requireContext()).notify(1001, builder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Water Reminder Channel"
            val descriptionText = "Channel for daily water intake reminders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                requireActivity().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun saveSettings() {
        prefManager.saveSettings(
            reminderEnabled = switchReminders.isChecked,
            soundVibrationEnabled = switchSoundVibration.isChecked,
            interval = actvInterval.text.toString()
        )
    }
}
