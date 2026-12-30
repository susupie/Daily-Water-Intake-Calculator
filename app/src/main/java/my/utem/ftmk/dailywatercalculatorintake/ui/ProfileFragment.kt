package my.utem.ftmk.dailywatercalculatorintake.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import my.utem.ftmk.dailywatercalculatorintake.PersonalInfoActivity
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.utils.SharedPrefManager

class ProfileFragment : Fragment() {

    private lateinit var etName: TextInputEditText
    private lateinit var etAge: TextInputEditText
    private lateinit var etWeight: TextInputEditText
    private lateinit var etDailyGoal: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var btnLogout: AppCompatButton
    private lateinit var prefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        prefManager = SharedPrefManager.getInstance(requireContext())

        etName = view.findViewById(R.id.et_profile_name)
        etAge = view.findViewById(R.id.et_profile_age)
        etWeight = view.findViewById(R.id.et_profile_weight)
        etDailyGoal = view.findViewById(R.id.et_profile_daily_goal)
        btnSave = view.findViewById(R.id.btn_save_profile)
        btnLogout = view.findViewById(R.id.btn_logout)

        loadProfileData()

        btnSave.setOnClickListener {
            saveProfileData()
        }

        btnLogout.setOnClickListener {
            // Clear name & age session so app opens fresh next time
            prefManager.saveUserProfile("", prefManager.getUserWeight(), prefManager.getDailyGoal())
            prefManager.saveUserAge(0)

            val intent = Intent(requireContext(), PersonalInfoActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }

    private fun loadProfileData() {
        val name = prefManager.getUserName()
        val age = prefManager.getUserAge()
        val weight = prefManager.getUserWeight()
        val dailyGoal = prefManager.getDailyGoal()

        etName.setText(name)
        etAge.setText(if (age > 0) age.toString() else "")
        etWeight.setText(if (weight > 0) weight.toString() else "65.0")
        etDailyGoal.setText(dailyGoal.toString())
    }

    private fun saveProfileData() {
        val name = etName.text.toString().trim()
        val ageStr = etAge.text.toString().trim()
        val weightStr = etWeight.text.toString().trim()
        val goalStr = etDailyGoal.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Please enter your name"
            return
        }

        val age = ageStr.toIntOrNull()
        if (age == null || age <= 0 || age > 120) {
            etAge.error = "Please enter a valid age"
            return
        }

        val weight = weightStr.toDoubleOrNull() ?: 65.0
        val dailyGoal = goalStr.toIntOrNull() ?: 2275

        prefManager.saveUserProfile(name, weight, dailyGoal)
        prefManager.saveUserAge(age)

        Toast.makeText(requireContext(), "Profile saved successfully! 💧", Toast.LENGTH_SHORT).show()
    }
}