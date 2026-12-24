package com.example.dailywaterintake.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.dailywaterintake.R
import com.google.android.material.textfield.TextInputEditText

class CalculatorFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_calculator, container, false)

        val etWeight = view.findViewById<TextInputEditText>(R.id.et_weight)
        val tvResult = view.findViewById<TextView>(R.id.tv_result)
        val btnCalculate = view.findViewById<Button>(R.id.btn_calculate)

        btnCalculate.setOnClickListener {
            val weightStr = etWeight.text.toString()
            if (weightStr.isNotEmpty()) {
                val weight = weightStr.toDoubleOrNull() ?: 60.0
                val goal = (weight * 35).toInt()
                tvResult.text = "$goal ml"
            }
        }

        return view
    }
}
