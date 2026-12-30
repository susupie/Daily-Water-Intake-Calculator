package my.utem.ftmk.dailywatercalculatorintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager

class CalculatorFragment : Fragment() {

    private lateinit var etWeight: EditText
    private lateinit var cardLow: LinearLayout
    private lateinit var cardModerate: LinearLayout
    private lateinit var cardHigh: LinearLayout
    private lateinit var rbLow: RadioButton
    private lateinit var rbModerate: RadioButton
    private lateinit var rbHigh: RadioButton
    private lateinit var btnClear: AppCompatButton
    private lateinit var btnCalculate: AppCompatButton
    private lateinit var cardResult: LinearLayout
    private lateinit var tvResultMl: TextView
    private lateinit var tvResultLitres: TextView
    private lateinit var tvResultSummary: TextView
    private lateinit var tvRecommendation: TextView
    private lateinit var btnApplyGoal: AppCompatButton

    private var selectedActivityLevel = "Moderate"
    private var calculatedGoalMl = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_calculator, container, false)

        etWeight = view.findViewById(R.id.etWeight)
        cardLow = view.findViewById(R.id.cardActivityLow)
        cardModerate = view.findViewById(R.id.cardActivityModerate)
        cardHigh = view.findViewById(R.id.cardActivityHigh)
        rbLow = view.findViewById(R.id.rbActivityLow)
        rbModerate = view.findViewById(R.id.rbActivityModerate)
        rbHigh = view.findViewById(R.id.rbActivityHigh)
        btnClear = view.findViewById(R.id.btnClear)
        btnCalculate = view.findViewById(R.id.btnCalculate)
        cardResult = view.findViewById(R.id.cardResult)
        tvResultMl = view.findViewById(R.id.tvResultMl)
        tvResultLitres = view.findViewById(R.id.tvResultLitres)
        tvResultSummary = view.findViewById(R.id.tvResultSummary)
        tvRecommendation = view.findViewById(R.id.tvRecommendation)
        btnApplyGoal = view.findViewById(R.id.btnApplyGoal)

        setupActivitySelection()

        btnCalculate.setOnClickListener {
            calculateWaterGoal()
        }

        btnClear.setOnClickListener {
            clearInputs()
        }

        btnApplyGoal.setOnClickListener {
            applyGoalToHome()
        }

        return view
    }

    private fun setupActivitySelection() {
        cardLow.setOnClickListener { selectActivity("Low") }
        cardModerate.setOnClickListener { selectActivity("Moderate") }
        cardHigh.setOnClickListener { selectActivity("High") }
    }

    private fun selectActivity(level: String) {
        selectedActivityLevel = level
        rbLow.isChecked = (level == "Low")
        rbModerate.isChecked = (level == "Moderate")
        rbHigh.isChecked = (level == "High")

        cardLow.setBackgroundResource(if (level == "Low") R.drawable.bg_card_selected else R.drawable.bg_card_unselected)
        cardModerate.setBackgroundResource(if (level == "Moderate") R.drawable.bg_card_selected else R.drawable.bg_card_unselected)
        cardHigh.setBackgroundResource(if (level == "High") R.drawable.bg_card_selected else R.drawable.bg_card_unselected)
    }

    private fun calculateWaterGoal() {
        val weightStr = etWeight.text.toString().trim()
        if (weightStr.isEmpty()) {
            etWeight.error = "Please enter your weight"
            return
        }

        val weight = weightStr.toDoubleOrNull() ?: 0.0
        if (weight <= 0) {
            etWeight.error = "Enter a valid weight"
            return
        }

        // Calculation formula: Weight (kg) * Multiplier based on activity
        val multiplier = when (selectedActivityLevel) {
            "Low" -> 30.0
            "High" -> 40.0
            else -> 35.0 // Moderate
        }

        calculatedGoalMl = (weight * multiplier).toInt()
        val litres = calculatedGoalMl / 1000.0

        tvResultMl.text = String.format("%,d ml", calculatedGoalMl)
        tvResultLitres.text = String.format("(= %.2f litres) per day", litres)
        tvResultSummary.text = "Weight: ${weight.toInt()} kg  •  Activity: $selectedActivityLevel"
        tvRecommendation.text = "• Drink about %.2f litres of water daily.\n• Spread your intake throughout the day.\n• Drink extra water before and after regular exercise.".format(litres)

        cardResult.visibility = View.VISIBLE
    }

    private fun clearInputs() {
        etWeight.setText("")
        selectActivity("Moderate")
        cardResult.visibility = View.GONE
        calculatedGoalMl = 0
    }

    private fun applyGoalToHome() {
        if (calculatedGoalMl > 0) {
            val prefManager = SharedPrefManager.getInstance(requireContext())
            prefManager.saveUserProfile(
                name = prefManager.getUserName(),
                weight = prefManager.getUserWeight(),
                dailyGoal = calculatedGoalMl
            )
            Toast.makeText(requireContext(), "Goal of ${String.format("%,d", calculatedGoalMl)} ml applied to Home! 💧", Toast.LENGTH_SHORT).show()
        }
    }
}
