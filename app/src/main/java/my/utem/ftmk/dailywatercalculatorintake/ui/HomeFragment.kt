package my.utem.ftmk.dailywatercalculatorintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.data.local.AppDatabase
import my.utem.ftmk.dailywatercalculatorintake.data.local.WaterHistoryEntity
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvCurrentIntake: TextView
    private lateinit var tvDailyGoal: TextView
    private lateinit var tvProgressPercent: TextView
    private lateinit var progressBarHydration: ProgressBar
    private lateinit var tvStatusMessage: TextView
    private lateinit var btnAdd250: View
    private lateinit var btnAdd500: View
    private lateinit var btnUndo: AppCompatButton
    private lateinit var btnResetToday: AppCompatButton
    private lateinit var tvTodayEntries: TextView
    private lateinit var cardGoToCalculator: View

    private lateinit var prefManager: SharedPrefManager
    private var currentIntakeMl = 0
    private var dailyGoalMl = 2275
    private val todayLogs = mutableListOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        prefManager = SharedPrefManager.getInstance(requireContext())

        tvGreeting = view.findViewById(R.id.tvGreeting)
        tvCurrentIntake = view.findViewById(R.id.tvCurrentIntake)
        tvDailyGoal = view.findViewById(R.id.tvDailyGoal)
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent)
        progressBarHydration = view.findViewById(R.id.progressBarHydration)
        tvStatusMessage = view.findViewById(R.id.tvStatusMessage)
        btnAdd250 = view.findViewById(R.id.btnAdd250)
        btnAdd500 = view.findViewById(R.id.btnAdd500)
        btnUndo = view.findViewById(R.id.btnUndo)
        btnResetToday = view.findViewById(R.id.btnResetToday)
        tvTodayEntries = view.findViewById(R.id.tvTodayEntries)
        cardGoToCalculator = view.findViewById(R.id.cardGoToCalculator)

        setupListeners()
        loadTodayIntakeFromRoom()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadTodayIntakeFromRoom()
    }

    private fun setupListeners() {
        btnAdd250.setOnClickListener {
            addWater(250)
        }

        btnAdd500.setOnClickListener {
            addWater(500)
        }

        btnUndo.setOnClickListener {
            undoWater()
        }

        btnResetToday.setOnClickListener {
            resetWater()
        }

        cardGoToCalculator.setOnClickListener {
            findNavController().navigate(R.id.nav_calculator)
        }
    }

    private fun loadTodayIntakeFromRoom() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dateStr = SimpleDateFormat("MMM dd, yyyy (EEEE)", Locale.getDefault()).format(Date())
            val dao = AppDatabase.getDatabase(requireContext()).waterHistoryDao()
            val existing = dao.getHistoryByDate(dateStr)
            if (existing != null) {
                currentIntakeMl = existing.amountMl
            } else {
                currentIntakeMl = 0
            }
            withContext(Dispatchers.Main) {
                updateUI()
            }
        }
    }

    private fun addWater(amount: Int) {
        currentIntakeMigrate(amount)
    }

    private fun currentIntakeMigrate(amount: Int) {
        currentIntakeMl += amount
        todayLogs.add(amount)
        updateUI()
        saveTodayToRoomDatabase()
        Toast.makeText(requireContext(), "+$amount ml added! 💧", Toast.LENGTH_SHORT).show()
    }

    private fun undoWater() {
        if (todayLogs.isNotEmpty()) {
            val removed = todayLogs.removeAt(todayLogs.size - 1)
            currentIntakeMl = (currentIntakeMl - removed).coerceAtLeast(0)
            updateUI()
            saveTodayToRoomDatabase()
            Toast.makeText(requireContext(), "Undid -$removed ml", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "No entries to undo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetWater() {
        currentIntakeMl = 0
        todayLogs.clear()
        updateUI()
        saveTodayToRoomDatabase()
        Toast.makeText(requireContext(), "Today's intake reset", Toast.LENGTH_SHORT).show()
    }

    private fun updateUI() {
        val name = prefManager.getUserName()
        dailyGoalMl = prefManager.getDailyGoal()

        tvGreeting.text = "Hello, $name! 💧"
        tvCurrentIntake.text = String.format("%,d ml", currentIntakeMl)
        tvDailyGoal.text = String.format("%,d ml", dailyGoalMl)

        val percentage = if (dailyGoalIsValid(dailyGoalMl)) ((currentIntakeMl.toDouble() / dailyGoalMl.toDouble()) * 100.0) else 0.0
        tvProgressPercent.text = String.format("%.1f%%", percentage)

        val progressVal = ((percentage / 100.0) * 1000).toInt().coerceIn(0, 1000)
        progressBarHydration.progress = progressVal

        if (currentIntakeMl >= dailyGoalMl) {
            tvStatusMessage.text = "Goal Achieved! Great job! 🎉"
            tvStatusMessage.setBackgroundResource(R.drawable.bg_rounded_badge)
        } else {
            val remaining = dailyGoalMl - currentIntakeMl
            tvStatusMessage.text = "${String.format("%,d", remaining)} ml remaining to reach your goal"
            tvStatusMessage.setBackgroundResource(R.drawable.bg_status_info)
        }

        if (todayLogs.isEmpty()) {
            tvTodayEntries.text = "No intake recorded today. Tap quick-add buttons above!"
        } else {
            val summary = todayLogs.joinToString("  •  ") { "+$it ml" }
            tvTodayEntries.text = summary
        }
    }

    private fun dailyGoalIsValid(goal: Int): Boolean = goal > 0

    private fun saveTodayToRoomDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dateStr = SimpleDateFormat("MMM dd, yyyy (EEEE)", Locale.getDefault()).format(Date())
            val dao = AppDatabase.getDatabase(requireContext()).waterHistoryDao()
            val existing = dao.getHistoryByDate(dateStr)

            if (existing != null) {
                val updated = existing.copy(
                    amountMl = currentIntakeMl,
                    goalMl = dailyGoalMl
                )
                dao.insertHistory(updated)
            } else {
                dao.insertHistory(
                    WaterHistoryEntity(
                        date = dateStr,
                        amountMl = currentIntakeMl,
                        goalMl = dailyGoalMl
                    )
                )
            }
        }
    }
}
