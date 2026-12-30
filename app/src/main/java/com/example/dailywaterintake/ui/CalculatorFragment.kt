package com.example.dailywaterintake.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.dailywaterintake.R
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * PERSON A - Task A1 (Water Intake Calculator) & Task A3 (Calculator -> Home Integration)
 *
 * Responsibilities:
 * - Accept body weight input (kg)
 * - Allow activity level selection (Low, Moderate, High)
 * - Validate empty / invalid / non-positive weight input using Toast & inline error
 * - Calculate daily water intake using formula: Weight (kg) × 35
 * - Display result clearly in both ml and litres with hydration recommendation
 * - Pass calculated daily goal to HomeFragment via shared HydrationViewModel
 */
class CalculatorFragment : Fragment() {

    private lateinit var sharedViewModel: HydrationViewModel

    private lateinit var etWeight: EditText
    private lateinit var cardActivityLow: LinearLayout
    private lateinit var cardActivityModerate: LinearLayout
    private lateinit var cardActivityHigh: LinearLayout
    private lateinit var rbActivityLow: RadioButton
    private lateinit var rbActivityModerate: RadioButton
    private lateinit var rbActivityHigh: RadioButton
    private lateinit var btnCalculate: Button
    private lateinit var btnClear: Button

    private lateinit var cardResult: LinearLayout
    private lateinit var tvResultMl: TextView
    private lateinit var tvResultLitres: TextView
    private lateinit var tvResultSummary: TextView
    private lateinit var tvRecommendation: TextView
    private lateinit var btnApplyGoal: Button

    private var selectedActivityLevel: String = ACTIVITY_MODERATE
    private var latestCalculatedGoalMl: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calculator, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedViewModel = ViewModelProvider(requireActivity())[HydrationViewModel::class.java]

        bindViews(view)
        setupActivitySelection()
        setupButtons()
        restorePreviousCalculation()
    }

    private fun bindViews(view: View) {
        etWeight = view.findViewById(R.id.etWeight)
        cardActivityLow = view.findViewById(R.id.cardActivityLow)
        cardActivityModerate = view.findViewById(R.id.cardActivityModerate)
        cardActivityHigh = view.findViewById(R.id.cardActivityHigh)
        rbActivityLow = view.findViewById(R.id.rbActivityLow)
        rbActivityModerate = view.findViewById(R.id.rbActivityModerate)
        rbActivityHigh = view.findViewById(R.id.rbActivityHigh)
        btnCalculate = view.findViewById(R.id.btnCalculate)
        btnClear = view.findViewById(R.id.btnClear)

        cardResult = view.findViewById(R.id.cardResult)
        tvResultMl = view.findViewById(R.id.tvResultMl)
        tvResultLitres = view.findViewById(R.id.tvResultLitres)
        tvResultSummary = view.findViewById(R.id.tvResultSummary)
        tvRecommendation = view.findViewById(R.id.tvRecommendation)
        btnApplyGoal = view.findViewById(R.id.btnApplyGoal)
    }

    private fun setupActivitySelection() {
        cardActivityLow.setOnClickListener { selectActivityLevel(ACTIVITY_LOW) }
        cardActivityModerate.setOnClickListener { selectActivityLevel(ACTIVITY_MODERATE) }
        cardActivityHigh.setOnClickListener { selectActivityLevel(ACTIVITY_HIGH) }
    }

    private fun selectActivityLevel(level: String) {
        selectedActivityLevel = level

        val isLow = level == ACTIVITY_LOW
        val isModerate = level == ACTIVITY_MODERATE
        val isHigh = level == ACTIVITY_HIGH

        rbActivityLow.isChecked = isLow
        rbActivityModerate.isChecked = isModerate
        rbActivityHigh.isChecked = isHigh

        cardActivityLow.setBackgroundResource(
            if (isLow) R.drawable.bg_card_selected else R.drawable.bg_card_unselected
        )
        cardActivityModerate.setBackgroundResource(
            if (isModerate) R.drawable.bg_card_selected else R.drawable.bg_card_unselected
        )
        cardActivityHigh.setBackgroundResource(
            if (isHigh) R.drawable.bg_card_selected else R.drawable.bg_card_unselected
        )
    }

    private fun setupButtons() {
        btnCalculate.setOnClickListener {
            hideKeyboard(it)
            calculateWaterIntake()
        }

        btnClear.setOnClickListener {
            clearForm()
        }

        btnApplyGoal.setOnClickListener {
            val goalToApply = latestCalculatedGoalMl
            if (goalToApply != null && goalToApply > 0) {
                sharedViewModel.setDailyGoal(goalToApply)

                val formattedMl = formatMl(goalToApply)
                Toast.makeText(
                    requireContext(),
                    getString(R.string.toast_goal_applied, formattedMl),
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().navigate(R.id.nav_home)
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.error_empty_weight),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun restorePreviousCalculation() {
        val prevWeight = sharedViewModel.lastWeightKg.value
        val prevActivity = sharedViewModel.lastActivityLevel.value ?: ACTIVITY_MODERATE
        val prevResult = sharedViewModel.lastCalculatedGoalMl.value

        selectActivityLevel(prevActivity)

        if (prevWeight != null && prevResult != null) {
            etWeight.setText(formatDecimal(prevWeight))
            latestCalculatedGoalMl = prevResult
            displayResult(prevWeight, prevActivity, prevResult)
        }
    }

    private fun calculateWaterIntake() {
        val weightInput = etWeight.text.toString().trim()

        if (weightInput.isEmpty()) {
            val msg = getString(R.string.error_empty_weight)
            etWeight.error = msg
            etWeight.requestFocus()
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            return
        }

        val weightKg = weightInput.toDoubleOrNull()
        if (weightKg == null || weightKg <= 0.0) {
            val msg = getString(R.string.error_invalid_weight)
            etWeight.error = msg
            etWeight.requestFocus()
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            return
        }

        if (weightKg < 1.0 || weightKg > 500.0) {
            val msg = getString(R.string.error_weight_range)
            etWeight.error = msg
            etWeight.requestFocus()
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            return
        }

        etWeight.error = null

        val calculatedMl = (weightKg * WATER_MULTIPLIER_PER_KG).roundToInt()
        latestCalculatedGoalMl = calculatedMl

        sharedViewModel.saveCalculation(
            weightKg = weightKg,
            activityLevel = selectedActivityLevel,
            calculatedGoalMl = calculatedMl
        )

        displayResult(weightKg, selectedActivityLevel, calculatedMl)

        Toast.makeText(
            requireContext(),
            getString(R.string.toast_calc_success, formatMl(calculatedMl)),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun displayResult(weightKg: Double, activityLevel: String, calculatedMl: Int) {
        val litres = calculatedMl / 1000.0
        val litresText = formatDecimal(litres)

        tvResultMl.text = formatMl(calculatedMl)
        tvResultLitres.text = "(= $litresText litres) per day"
        tvResultSummary.text = "Weight: ${formatDecimal(weightKg)} kg  •  Activity: $activityLevel"
        tvRecommendation.text = buildRecommendationText(litresText, activityLevel)

        cardResult.visibility = View.VISIBLE
    }

    private fun buildRecommendationText(litresText: String, activityLevel: String): String {
        val activityAdvice = when (activityLevel) {
            ACTIVITY_LOW -> "Keep a glass of water nearby while studying or working at a desk."
            ACTIVITY_HIGH -> "Drink extra water before, during, and after intense sports or training."
            else -> "Drink an extra glass after walking, cycling, or regular physical activity."
        }

        return buildString {
            append("• Drink about $litresText litres of water daily.\n")
            append("• Spread your intake evenly throughout the day.\n")
            append("• $activityAdvice\n")
            append("• Increase intake during hot weather or heavy sweating.")
        }
    }

    private fun clearForm() {
        etWeight.text?.clear()
        etWeight.error = null
        selectActivityLevel(ACTIVITY_MODERATE)
        latestCalculatedGoalMl = null
        cardResult.visibility = View.GONE
        sharedViewModel.clearCalculation()
    }

    private fun formatMl(ml: Int): String {
        return "${NumberFormat.getNumberInstance(Locale.US).format(ml)} ml"
    }

    private fun formatDecimal(value: Double): String {
        return DecimalFormat("0.##").format(value)
    }

    private fun hideKeyboard(view: View) {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    companion object {
        const val WATER_MULTIPLIER_PER_KG = 35.0
        const val ACTIVITY_LOW = "Low"
        const val ACTIVITY_MODERATE = "Moderate"
        const val ACTIVITY_HIGH = "High"
    }
}
