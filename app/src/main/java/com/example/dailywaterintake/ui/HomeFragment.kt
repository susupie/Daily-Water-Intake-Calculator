package com.example.dailywaterintake.ui

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.dailywaterintake.R
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

/**
 * PERSON A - Task A2 (Home Hydration Dashboard) & Task A3 (Calculator -> Home Integration)
 *
 * Responsibilities:
 * - Track currentIntake and dailyGoal variables (synced via shared HydrationViewModel)
 * - Connect quick-add buttons (+250ml, +500ml)
 * - Calculate completion percentage accurately (e.g., 1,250 / 2,000 ml = 62.5%)
 * - Update ProgressBar smoothly and automatically whenever intake or daily goal changes
 * - Allow Undo Last & Reset Today for convenient testing
 */
class HomeFragment : Fragment() {

    private lateinit var sharedViewModel: HydrationViewModel

    private var currentIntake: Int = 0
    private var dailyGoal: Int = HydrationViewModel.DEFAULT_DAILY_GOAL_ML

    private lateinit var tvGreeting: TextView
    private lateinit var tvCurrentIntake: TextView
    private lateinit var tvDailyGoal: TextView
    private lateinit var tvProgressPercent: TextView
    private lateinit var progressBarHydration: ProgressBar
    private lateinit var tvStatusMessage: TextView
    private lateinit var btnAdd250: LinearLayout
    private lateinit var btnAdd500: LinearLayout
    private lateinit var btnUndo: Button
    private lateinit var btnResetToday: Button
    private lateinit var tvTodayEntries: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedViewModel = ViewModelProvider(requireActivity())[HydrationViewModel::class.java]

        bindViews(view)
        setupButtons()
        observeViewModel()
    }

    private fun bindViews(view: View) {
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
    }

    private fun setupButtons() {
        btnAdd250.setOnClickListener {
            addWater(QUICK_ADD_GLASS_ML)
        }

        btnAdd500.setOnClickListener {
            addWater(QUICK_ADD_BOTTLE_ML)
        }

        btnUndo.setOnClickListener {
            val removedAmount = sharedViewModel.undoLastIntake()
            if (removedAmount != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.toast_undo_done, removedAmount),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.toast_undo_empty),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnResetToday.setOnClickListener {
            sharedViewModel.resetTodayIntake()
            Toast.makeText(
                requireContext(),
                getString(R.string.toast_reset_done),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeViewModel() {
        sharedViewModel.dailyGoalMl.observe(viewLifecycleOwner) { goal ->
            dailyGoal = if (goal > 0) goal else HydrationViewModel.DEFAULT_DAILY_GOAL_ML
            updateDashboardUI()
        }

        sharedViewModel.currentIntakeMl.observe(viewLifecycleOwner) { intake ->
            currentIntake = intake.coerceAtLeast(0)
            updateDashboardUI()
        }

        sharedViewModel.todayLogs.observe(viewLifecycleOwner) { logs ->
            updateTodayLogsUI(logs)
        }

        sharedViewModel.userName.observe(viewLifecycleOwner) { name ->
            tvGreeting.text = if (name.isNullOrBlank()) {
                getString(R.string.home_greeting_default)
            } else {
                getString(R.string.home_greeting_named, name.trim())
            }
        }
    }

    private fun addWater(amountMl: Int) {
        val updatedTotal = sharedViewModel.addWaterIntake(amountMl)
        val percent = calculatePercentage(updatedTotal, dailyGoal)

        Toast.makeText(
            requireContext(),
            getString(
                R.string.toast_added_water,
                amountMl,
                formatMl(updatedTotal),
                formatPercentage(percent)
            ),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateDashboardUI() {
        val percentage = calculatePercentage(currentIntake, dailyGoal)
        val remainingMl = (dailyGoal - currentIntake).coerceAtLeast(0)

        tvCurrentIntake.text = formatMl(currentIntake)
        tvDailyGoal.text = formatMl(dailyGoal)
        tvProgressPercent.text = formatPercentage(percentage)

        val targetProgress = (percentage * 10.0).toInt().coerceIn(0, PROGRESS_BAR_MAX)
        ObjectAnimator.ofInt(progressBarHydration, "progress", progressBarHydration.progress, targetProgress).apply {
            duration = 350
            interpolator = DecelerateInterpolator()
            start()
        }

        if (currentIntake >= dailyGoal) {
            tvStatusMessage.text = getString(R.string.home_goal_reached)
            tvStatusMessage.setBackgroundResource(R.drawable.bg_status_success)
            tvStatusMessage.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.success_green)
            )
            tvProgressPercent.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.success_green)
            )
        } else {
            tvStatusMessage.text = getString(R.string.home_remaining_format, formatMl(remainingMl))
            tvStatusMessage.setBackgroundResource(R.drawable.bg_status_info)
            tvStatusMessage.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.water_blue_dark)
            )
            tvProgressPercent.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.water_blue_dark)
            )
        }
    }

    private fun updateTodayLogsUI(logs: List<WaterIntakeLog>) {
        if (logs.isEmpty()) {
            tvTodayEntries.text = getString(R.string.home_entries_empty)
            tvTodayEntries.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.text_secondary)
            )
            return
        }

        val recentText = logs
            .takeLast(MAX_VISIBLE_LOGS)
            .reversed()
            .joinToString(separator = "\n") { entry ->
                "•  ${entry.timeFormatted}   —   +${formatMl(entry.amountMl)}"
            }

        tvTodayEntries.text = recentText
        tvTodayEntries.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.text_primary)
        )
    }

    private fun calculatePercentage(intakeMl: Int, goalMl: Int): Double {
        if (goalMl <= 0) return 0.0
        return (intakeMl.toDouble() / goalMl.toDouble()) * 100.0
    }

    private fun formatPercentage(percentage: Double): String {
        return "${DecimalFormat("0.#").format(percentage)}%"
    }

    private fun formatMl(ml: Int): String {
        return "${NumberFormat.getNumberInstance(Locale.US).format(ml)} ml"
    }

    companion object {
        const val QUICK_ADD_GLASS_ML = 250
        const val QUICK_ADD_BOTTLE_ML = 500
        private const val PROGRESS_BAR_MAX = 1000
        private const val MAX_VISIBLE_LOGS = 5
    }
}
